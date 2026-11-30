package com.example.data

import com.example.localization.AppLanguage
import com.example.model.AccountTier
import com.example.model.AutoPaymentMethod
import com.example.model.Country
import com.example.model.CurrencyCode
import com.example.model.DepositSlipPurpose
import com.example.model.DepositSlipStatus
import com.example.model.DigitalProduct
import com.example.model.DigitalServiceCategory
import com.example.model.PaymentMethod
import com.example.model.RegistrationValidator
import com.example.model.TransactionStatus
import com.example.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.math.BigDecimal
import kotlin.random.Random

data class TransferReceiptResult(
    val referenceCode: String,
    val senderName: String,
    val senderPhone: String,
    val receiverName: String,
    val receiverPhone: String,
    val origin: Country,
    val destination: Country,
    val destinationCity: String,
    val deliveryAgent: String,
    val sendCurrency: CurrencyCode,
    val receiveCurrency: CurrencyCode,
    val sendAmount: Double,
    val feeAmount: Double,
    val netReceivableAmount: Double,
    val paymentMethod: PaymentMethod,
    val timestampMillis: Long
)

class BaghlanRepository(
    private val dao: BaghlanDao,
    val prefsRepo: UserPreferencesRepository
) {
    val wallets: Flow<List<WalletEntity>> = dao.observeWallets()
    val transactions: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val subAgents: Flow<List<SubAgentEntity>> = dao.observeSubAgents()
    val savedContacts: Flow<List<SavedContactEntity>> = dao.observeSavedContacts()
    val depositSlips: Flow<List<DepositSlipEntity>> = dao.observeDepositSlips()
    val registeredUsernames: Flow<List<String>> = dao.observeRegisteredUsernames()
    val products: Flow<List<ProductEntity>> = dao.observeActiveProducts()
    val autoOrders: Flow<List<AutoOrderEntity>> = dao.observeAutoOrders()
    val banners: Flow<List<PromoBannerEntity>> = dao.observeAllBanners()

    private val _orderNotifications = MutableSharedFlow<OrderEventNotification>(extraBufferCapacity = 16)
    val orderNotifications: SharedFlow<OrderEventNotification> = _orderNotifications.asSharedFlow()

    private val autoProcessor = AutoOrderProcessor(
        dao = dao,
        onOrderFinished = { event -> _orderNotifications.tryEmit(event) }
    )

    suspend fun ensureSeeded() {
        if (dao.walletCount() == 0) {
            dao.upsertWallets(SeedData.initialWallets())
            dao.insertTransactions(SeedData.initialTransactions())
            dao.insertSubAgents(SeedData.initialSubAgents())
        }
        if (dao.slipCount() == 0) {
            dao.insertDepositSlips(SeedData.initialDepositSlips())
        }
        if (dao.productCount() == 0) {
            dao.upsertProducts(SeedData.initialProducts())
        }
        if (dao.bannerCount() == 0) {
            dao.insertBanners(SeedData.initialPromoBanners())
        }
    }

    suspend fun deposit(currency: CurrencyCode, amount: Double, note: String): Boolean {
        val ref = "DEP-${Random.nextInt(10000, 99999)}"
        val tx = TransactionEntity(
            title = "افزایش موجودی ${currency.code}",
            subtitle = note.ifBlank { "واریز مستقیم به کیف پول" },
            type = TransactionType.DEPOSIT.name,
            currencyCode = currency.code,
            amount = amount,
            isCredit = true,
            status = TransactionStatus.COMPLETED.name,
            timestampMillis = System.currentTimeMillis(),
            referenceCode = ref,
            counterparty = "بغلان پی"
        )
        return dao.adjustWalletAndRecord(currency.code, amount, tx)
    }

    suspend fun withdraw(currency: CurrencyCode, amount: Double, destination: String): Boolean {
        val ref = "WDR-${Random.nextInt(10000, 99999)}"
        val tx = TransactionEntity(
            title = "برداشت ${currency.code}",
            subtitle = destination.ifBlank { "برداشت از کیف پول" },
            type = TransactionType.WITHDRAW.name,
            currencyCode = currency.code,
            amount = amount,
            isCredit = false,
            status = TransactionStatus.COMPLETED.name,
            timestampMillis = System.currentTimeMillis(),
            referenceCode = ref,
            counterparty = destination.ifBlank { "حساب بانکی / صرافی" }
        )
        return dao.adjustWalletAndRecord(currency.code, -amount, tx)
    }

    suspend fun convertCurrency(
        from: CurrencyCode,
        to: CurrencyCode,
        fromAmount: Double
    ): Boolean {
        if (from == to || fromAmount <= 0.0) return false
        val toAmount = from.convertTo(fromAmount, to)
        val now = System.currentTimeMillis()
        val ref = "FX-${Random.nextInt(10000, 99999)}"
        val txOut = TransactionEntity(
            title = "تبدیل ${from.code} به ${to.code}",
            subtitle = "${from.formatAmount(fromAmount)} → ${to.formatAmount(toAmount)}",
            type = TransactionType.EXCHANGE.name,
            currencyCode = from.code,
            amount = fromAmount,
            isCredit = false,
            status = TransactionStatus.COMPLETED.name,
            timestampMillis = now,
            referenceCode = ref,
            counterparty = "تبدیل ارز بغلان پی"
        )
        val txIn = TransactionEntity(
            title = "دریافت از تبدیل ${from.code}",
            subtitle = "${from.formatAmount(fromAmount)} → ${to.formatAmount(toAmount)}",
            type = TransactionType.EXCHANGE.name,
            currencyCode = to.code,
            amount = toAmount,
            isCredit = true,
            status = TransactionStatus.COMPLETED.name,
            timestampMillis = now + 1,
            referenceCode = ref,
            counterparty = "تبدیل ارز بغلان پی"
        )
        return dao.convertCurrencyAndRecord(from.code, fromAmount, to.code, toAmount, txOut, txIn)
    }

    suspend fun sendTransfer(
        senderName: String,
        senderPhone: String,
        receiverName: String,
        receiverPhone: String,
        origin: Country,
        destination: Country,
        destinationCity: String,
        deliveryAgent: String,
        sendCurrency: CurrencyCode,
        receiveCurrency: CurrencyCode,
        amount: Double,
        paymentMethod: PaymentMethod,
        saveContact: Boolean,
        tier: AccountTier,
        language: AppLanguage
    ): TransferReceiptResult? {
        val fee = amount * tier.feeRate
        val totalDebit = amount + fee
        val netReceivable = sendCurrency.convertTo(amount, receiveCurrency)
        val ref = "TRF-${Random.nextInt(100000, 999999)}"
        val now = System.currentTimeMillis()
        val cityNote = if (destinationCity.isNotBlank()) " • $destinationCity" else ""
        val tx = TransactionEntity(
            title = "حواله به $receiverName",
            subtitle = "${origin.flag} → ${destination.flag}$cityNote • $receiverPhone",
            type = TransactionType.TRANSFER.name,
            currencyCode = sendCurrency.code,
            amount = totalDebit,
            isCredit = false,
            status = TransactionStatus.COMPLETED.name,
            timestampMillis = now,
            referenceCode = ref,
            counterparty = receiverName,
            feeAmount = fee
        )

        val ok = if (paymentMethod == PaymentMethod.WALLET) {
            dao.adjustWalletAndRecord(sendCurrency.code, -totalDebit, tx)
        } else {
            dao.insertTransaction(tx)
            true
        }
        if (!ok) return null

        if (saveContact) {
            dao.insertSavedContact(
                SavedContactEntity(
                    name = receiverName.trim(),
                    phone = receiverPhone.trim(),
                    city = destinationCity.ifBlank { destination.cities.first() },
                    countryName = destination.name
                )
            )
        }

        if (tier == AccountTier.AGENT) {
            val commissionAfn = sendCurrency.convertTo(amount * 0.03, CurrencyCode.AFN)
            val comTx = TransactionEntity(
                title = "کمیسیون ۳٪ حواله مشتری",
                subtitle = "گیرنده: $receiverName • کد: $ref",
                type = TransactionType.COMMISSION.name,
                currencyCode = CurrencyCode.AFN.code,
                amount = commissionAfn,
                isCredit = true,
                status = TransactionStatus.COMPLETED.name,
                timestampMillis = now + 5,
                referenceCode = "COM-${Random.nextInt(1000, 9999)}",
                counterparty = receiverName
            )
            dao.adjustWalletAndRecord(CurrencyCode.AFN.code, commissionAfn, comTx)
        }

        return TransferReceiptResult(
            referenceCode = ref,
            senderName = senderName,
            senderPhone = senderPhone,
            receiverName = receiverName,
            receiverPhone = receiverPhone,
            origin = origin,
            destination = destination,
            destinationCity = destinationCity,
            deliveryAgent = deliveryAgent,
            sendCurrency = sendCurrency,
            receiveCurrency = receiveCurrency,
            sendAmount = amount,
            feeAmount = fee,
            netReceivableAmount = netReceivable,
            paymentMethod = paymentMethod,
            timestampMillis = now
        )
    }

    suspend fun enqueueAutoPurchase(
        product: DigitalProduct,
        targetId: String,
        paymentMethod: AutoPaymentMethod,
        payCurrency: CurrencyCode,
        tier: AccountTier,
        language: AppLanguage
    ): AutoOrderSubmitResult {
        return autoProcessor.enqueueAutoPurchase(
            product = product,
            rawRecipient = targetId,
            paymentMethod = paymentMethod,
            payCurrency = payCurrency,
            tier = tier,
            language = language
        )
    }

    suspend fun retryAutoOrder(orderId: Long) {
        autoProcessor.retryOrderNow(orderId)
    }

    suspend fun recordBannerClick(bannerId: Long) {
        dao.incrementBannerClick(bannerId)
    }

    suspend fun purchaseDigitalProduct(
        product: DigitalProduct,
        targetId: String,
        payCurrency: CurrencyCode,
        tier: AccountTier,
        language: AppLanguage
    ): Boolean {
        val result = enqueueAutoPurchase(
            product = product,
            targetId = targetId,
            paymentMethod = AutoPaymentMethod.WALLET,
            payCurrency = payCurrency,
            tier = tier,
            language = language
        )
        return result is AutoOrderSubmitResult.Queued
    }

    suspend fun addSubAgent(name: String, city: String, phone: String) {
        dao.insertSubAgents(
            listOf(
                SubAgentEntity(
                    name = name,
                    city = city,
                    phone = phone,
                    volumeUsd = 0.0,
                    commissionEarnedAfn = 0.0,
                    active = true
                )
            )
        )
    }

    suspend fun submitDepositSlip(
        submitterName: String,
        submitterPhone: String,
        currency: CurrencyCode,
        destinationAccountId: String,
        destinationAccountLabel: String,
        amountDecimal: BigDecimal,
        purpose: DepositSlipPurpose,
        orderOrRemittanceCode: String,
        imagePaths: List<String>,
        description: String
    ): DepositSlipEntity {
        val tracking = "SLP-${Random.nextInt(100000, 999999)}"
        val now = System.currentTimeMillis()
        val entity = DepositSlipEntity(
            trackingCode = tracking,
            submitterName = submitterName.ifBlank { "کاربر بغلان پی" },
            submitterPhone = submitterPhone,
            currencyCode = currency.code,
            destinationAccountId = destinationAccountId,
            destinationAccountLabel = destinationAccountLabel,
            amountDecimal = amountDecimal,
            amount = amountDecimal.toDouble(),
            purpose = purpose.name,
            orderOrRemittanceCode = orderOrRemittanceCode.trim(),
            imageUrisSerialized = imagePaths.joinToString("\n"),
            description = description.trim(),
            status = DepositSlipStatus.PENDING.name,
            createdAt = now
        )
        val insertedId = dao.insertDepositSlip(entity)
        return entity.copy(id = insertedId)
    }

    suspend fun registerUser(
        fullName: String,
        phone: String,
        username: String,
        password: String,
        purchasePin: String,
        country: Country,
        tier: AccountTier,
        language: AppLanguage,
        referralCode: String,
        profilePhotoPath: String
    ) {
        val now = System.currentTimeMillis()
        dao.upsertUser(
            UserEntity(
                phone = phone.trim(),
                fullName = fullName.trim(),
                username = username.trim().lowercase(),
                passwordHash = RegistrationValidator.sha256Hex(password),
                countryCode = country.isoCode,
                accountTier = tier.name,
                referralCode = referralCode.trim(),
                profilePhotoPath = profilePhotoPath.trim(),
                status = "active",
                kycLevel = 1,
                createdAt = now,
                updatedAt = now
            )
        )
        prefsRepo.register(
            fullName = fullName,
            phone = phone,
            username = username,
            purchasePin = purchasePin,
            country = country,
            tier = tier,
            language = language,
            referralCode = referralCode,
            profilePhotoPath = profilePhotoPath
        )
    }
}
