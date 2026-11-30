package com.example.data

import com.example.localization.AppLanguage
import com.example.model.AccountTier
import com.example.model.AutoOrderStatus
import com.example.model.AutoPaymentMethod
import com.example.model.CurrencyCode
import com.example.model.DigitalProduct
import com.example.model.DigitalServiceCategory
import com.example.model.RecipientValidationResult
import com.example.model.RecipientValidator
import com.example.model.SupplierApiMode
import com.example.model.SupplierChannel
import com.example.model.TrackingCodeGenerator
import com.example.model.TransactionStatus
import com.example.model.TransactionType
import com.example.model.supplierChannelFor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

/**
 * Shared supplier connectivity mode observable by both consumer checkout
 * and the Admin Panel Operations console.
 */
object SupplierApiRegistry {
    private val _mode = MutableStateFlow(SupplierApiMode.ONLINE)
    val mode: StateFlow<SupplierApiMode> = _mode.asStateFlow()

    fun setMode(newMode: SupplierApiMode) {
        _mode.value = newMode
    }
}

sealed interface SupplierActivationResult {
    data class Activated(val supplierReference: String, val messageFa: String) : SupplierActivationResult
    data class TransientFailure(val reasonFa: String) : SupplierActivationResult
}

interface SupplierApiGateway {
    suspend fun activate(
        channel: SupplierChannel,
        productId: String,
        recipient: String,
        trackingCode: String,
        attempt: Int
    ): SupplierActivationResult
}

class DefaultSupplierApiGateway(
    private val modeProvider: () -> SupplierApiMode = { SupplierApiRegistry.mode.value },
    private val simulatedNetworkDelayMs: Long = 350L
) : SupplierApiGateway {
    override suspend fun activate(
        channel: SupplierChannel,
        productId: String,
        recipient: String,
        trackingCode: String,
        attempt: Int
    ): SupplierActivationResult {
        if (simulatedNetworkDelayMs > 0) delay(simulatedNetworkDelayMs)
        return when (modeProvider()) {
            SupplierApiMode.ONLINE -> {
                val prefix = when (channel) {
                    SupplierChannel.AFGHANISTAN_OPERATOR_API -> "AFG"
                    SupplierChannel.DIRECT_TOPUP_API -> "TOP"
                    SupplierChannel.DIGITAL_VAULT_API -> "DIG"
                    SupplierChannel.TURKEY_CREDIT_API -> "TRY"
                    SupplierChannel.INTERNAL_WALLET_SWITCH -> "INT"
                }
                SupplierActivationResult.Activated(
                    supplierReference = "$prefix-${Random.nextInt(100000, 999999)}",
                    messageFa = "سرویس توسط ${channel.titleFa} با موفقیت فعال شد"
                )
            }
            SupplierApiMode.RETRY_THEN_SUCCESS -> {
                if (attempt < 2) {
                    SupplierActivationResult.TransientFailure("تأخیر موقت پاسخ از ${channel.titleFa} (تلاش $attempt)")
                } else {
                    SupplierActivationResult.Activated(
                        supplierReference = "RTY-${Random.nextInt(100000, 999999)}",
                        messageFa = "سرویس در تلاش مجدد شماره $attempt با موفقیت فعال شد"
                    )
                }
            }
            SupplierApiMode.OFFLINE -> {
                SupplierActivationResult.TransientFailure("عدم دسترسی موقت به ${channel.titleFa}")
            }
        }
    }
}

sealed interface AutoOrderSubmitResult {
    data class Queued(val orderId: Long, val trackingCode: String) : AutoOrderSubmitResult
    data class ValidationError(val messageFa: String) : AutoOrderSubmitResult
    data class OutOfStock(val messageFa: String) : AutoOrderSubmitResult
    data class InsufficientBalance(val messageFa: String) : AutoOrderSubmitResult
}

data class OrderEventNotification(
    val orderId: Long,
    val trackingCode: String,
    val title: String,
    val message: String,
    val isSuccess: Boolean,
    val agentCommissionAfn: Double = 0.0
)

class AutoOrderProcessor(
    private val dao: BaghlanDao,
    private val gateway: SupplierApiGateway = DefaultSupplierApiGateway(),
    private val retryBackoffMs: Long = 450L,
    private val autoStartWorker: Boolean = true,
    private val onOrderFinished: (OrderEventNotification) -> Unit = {}
) {
    private val workerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val fifoQueue = Channel<Long>(Channel.UNLIMITED)
    private val processMutex = Mutex()

    init {
        if (autoStartWorker) {
            workerScope.launch {
                for (orderId in fifoQueue) {
                    processOrderInternal(orderId)
                }
            }
        }
    }

    suspend fun enqueueAutoPurchase(
        product: DigitalProduct,
        rawRecipient: String,
        paymentMethod: AutoPaymentMethod,
        payCurrency: CurrencyCode,
        tier: AccountTier,
        language: AppLanguage
    ): AutoOrderSubmitResult {
        // 1. Pre-payment recipient validation
        val validation = RecipientValidator.validate(product, rawRecipient)
        val normalizedRecipient = when (validation) {
            is RecipientValidationResult.Invalid -> {
                return AutoOrderSubmitResult.ValidationError(validation.errorFa)
            }
            is RecipientValidationResult.Valid -> validation.normalizedRecipient
        }

        // 2. Check active product & stock availability BEFORE payment
        val dbProduct = dao.getProductById(product.id)
        if (dbProduct != null && (!dbProduct.isActive || dbProduct.availableStock <= 0)) {
            return AutoOrderSubmitResult.OutOfStock("موجودی محصول «${product.localizedTitle(language)}» کافی نیست")
        }

        val priceUsd = dbProduct?.priceUsd?.toDouble() ?: product.priceUsd
        val priceInPayCurrency = CurrencyCode.USD.convertTo(priceUsd, payCurrency)
        val trackingCode = TrackingCodeGenerator.generate()
        val now = System.currentTimeMillis()
        val channel = supplierChannelFor(product)

        // 3. Process payment (Wallet debit or Gateway confirmation)
        val txType = when (product.category) {
            DigitalServiceCategory.AF_INTERNET -> TransactionType.SERVICE_INTERNET
            DigitalServiceCategory.SIM_TOPUP -> TransactionType.SERVICE_TOPUP
            DigitalServiceCategory.DIAMONDS -> TransactionType.SERVICE_DIAMOND
            DigitalServiceCategory.PUBG_UC -> TransactionType.SERVICE_UC
            DigitalServiceCategory.TURKEY_CREDIT -> TransactionType.SERVICE_TURKEY_CARD
            DigitalServiceCategory.ALL -> TransactionType.SERVICE_TOPUP
        }

        val paymentTx = TransactionEntity(
            title = product.localizedTitle(language),
            subtitle = "${product.operatorName} • $normalizedRecipient • ${paymentMethod.titleFa}",
            type = txType.name,
            currencyCode = payCurrency.code,
            amount = priceInPayCurrency,
            isCredit = false,
            status = TransactionStatus.COMPLETED.name,
            timestampMillis = now,
            referenceCode = trackingCode,
            counterparty = normalizedRecipient
        )

        if (paymentMethod == AutoPaymentMethod.WALLET) {
            val debited = dao.adjustWalletAndRecord(payCurrency.code, -priceInPayCurrency, paymentTx)
            if (!debited) {
                return AutoOrderSubmitResult.InsufficientBalance(
                    "موجودی کیف پول ${payCurrency.code} برای خرید کافی نیست"
                )
            }
        } else {
            dao.insertTransaction(paymentTx)
        }

        // 4. Reserve 1 unit of stock temporarily (final deduction happens ONLY after activation succeeds)
        if (dbProduct != null) {
            val reserved = dao.reserveProductStock(product.id)
            if (!reserved) {
                if (paymentMethod == AutoPaymentMethod.WALLET) {
                    dao.adjustWalletAndRecord(
                        payCurrency.code,
                        priceInPayCurrency,
                        paymentTx.copy(
                            title = "بازگشت خودکار وجه $trackingCode",
                            isCredit = true,
                            referenceCode = "RFD-${trackingCode.takeLast(4)}",
                            timestampMillis = now + 2
                        )
                    )
                }
                return AutoOrderSubmitResult.OutOfStock("موجودی محصول هم‌اکنون به پایان رسید")
            }
        }

        val commissionAfn = if (tier == AccountTier.AGENT) {
            CurrencyCode.USD.convertTo(priceUsd * 0.03, CurrencyCode.AFN)
        } else 0.0

        val order = AutoOrderEntity(
            trackingCode = trackingCode,
            productId = product.id,
            productTitle = product.localizedTitle(language),
            category = product.category.name,
            operatorName = product.operatorName,
            supplierChannel = channel.titleFa,
            targetRecipient = normalizedRecipient,
            paymentMethod = paymentMethod.name,
            payCurrencyCode = payCurrency.code,
            paidAmount = priceInPayCurrency,
            status = AutoOrderStatus.QUEUED.name,
            attemptCount = 0,
            maxAttempts = 3,
            stockDeducted = false,
            statusMessage = "پرداخت موفق • در صف پردازش خودکار",
            agentCommissionAfn = commissionAfn,
            createdAt = now
        )

        val orderId = dao.insertAutoOrder(order)
        fifoQueue.trySend(orderId)
        return AutoOrderSubmitResult.Queued(orderId, trackingCode)
    }

    suspend fun retryOrderNow(orderId: Long) {
        val existing = dao.getAutoOrderById(orderId) ?: return
        if (existing.status == AutoOrderStatus.ACTIVATED.name) return
        // Re-reserve stock if previous failure released it
        dao.reserveProductStock(existing.productId)
        dao.updateAutoOrder(
            existing.copy(
                status = AutoOrderStatus.QUEUED.name,
                statusMessage = "در صف تلاش مجدد فوری..."
            )
        )
        fifoQueue.trySend(orderId)
    }

    suspend fun retryAllQueuedOrders(): Int {
        val pending = dao.getAutoOrdersByStatus(AutoOrderStatus.QUEUED_RETRY.name)
        pending.forEach { order ->
            dao.reserveProductStock(order.productId)
            dao.updateAutoOrder(
                order.copy(
                    status = AutoOrderStatus.QUEUED.name,
                    statusMessage = "اتصال برقرار شد • در صف فعال‌سازی خودکار"
                )
            )
            fifoQueue.trySend(order.id)
        }
        return pending.size
    }

    suspend fun processOrderSynchronously(orderId: Long) {
        processOrderInternal(orderId)
    }

    private suspend fun processOrderInternal(orderId: Long) = processMutex.withLock {
        val initial = dao.getAutoOrderById(orderId) ?: return@withLock
        if (initial.status == AutoOrderStatus.ACTIVATED.name) return@withLock

        val category = DigitalServiceCategory.entries.firstOrNull { it.name == initial.category }
            ?: DigitalServiceCategory.AF_INTERNET
        val channel = when (category) {
            DigitalServiceCategory.AF_INTERNET -> SupplierChannel.AFGHANISTAN_OPERATOR_API
            DigitalServiceCategory.SIM_TOPUP -> SupplierChannel.DIRECT_TOPUP_API
            DigitalServiceCategory.DIAMONDS,
            DigitalServiceCategory.PUBG_UC -> SupplierChannel.DIGITAL_VAULT_API
            DigitalServiceCategory.TURKEY_CREDIT -> SupplierChannel.TURKEY_CREDIT_API
            DigitalServiceCategory.ALL -> SupplierChannel.INTERNAL_WALLET_SWITCH
        }

        var working = initial.copy(
            status = AutoOrderStatus.CONNECTING_API.name,
            statusMessage = "در حال ارتباط با ${channel.titleFa}..."
        )
        dao.updateAutoOrder(working)

        val maxAttempts = working.maxAttempts.coerceAtLeast(1)
        var activatedRef: String? = null
        var finalMsg = ""

        for (attempt in 1..maxAttempts) {
            if (attempt > 1) {
                working = working.copy(
                    status = AutoOrderStatus.RETRYING.name,
                    attemptCount = attempt,
                    statusMessage = "تلاش مجدد خودکار ($attempt از $maxAttempts)..."
                )
                dao.updateAutoOrder(working)
                if (retryBackoffMs > 0) delay(retryBackoffMs)
            } else {
                working = working.copy(attemptCount = attempt)
                dao.updateAutoOrder(working)
            }

            when (val res = gateway.activate(
                channel = channel,
                productId = working.productId,
                recipient = working.targetRecipient,
                trackingCode = working.trackingCode,
                attempt = attempt
            )) {
                is SupplierActivationResult.Activated -> {
                    activatedRef = res.supplierReference
                    finalMsg = res.messageFa
                    break
                }
                is SupplierActivationResult.TransientFailure -> {
                    finalMsg = res.reasonFa
                }
            }
        }

        val now = System.currentTimeMillis()
        if (activatedRef != null) {
            // Smart inventory deduction: permanently deduct stock ONLY after activation succeeds
            dao.commitReservedStockAndSale(working.productId)

            // Agent 3% commission credit if applicable
            if (working.agentCommissionAfn > 0.0) {
                val comTx = TransactionEntity(
                    title = "کمیسیون ۳٪ سفارش خودکار ${working.trackingCode}",
                    subtitle = "${working.operatorName} • ${working.targetRecipient}",
                    type = TransactionType.COMMISSION.name,
                    currencyCode = CurrencyCode.AFN.code,
                    amount = working.agentCommissionAfn,
                    isCredit = true,
                    status = TransactionStatus.COMPLETED.name,
                    timestampMillis = now + 5,
                    referenceCode = "COM-${working.trackingCode.takeLast(4)}",
                    counterparty = working.targetRecipient
                )
                dao.adjustWalletAndRecord(CurrencyCode.AFN.code, working.agentCommissionAfn, comTx)
            }

            dao.updateAutoOrder(
                working.copy(
                    status = AutoOrderStatus.ACTIVATED.name,
                    stockDeducted = true,
                    supplierRefCode = activatedRef,
                    statusMessage = finalMsg,
                    activatedAt = now
                )
            )

            onOrderFinished(
                OrderEventNotification(
                    orderId = working.id,
                    trackingCode = working.trackingCode,
                    title = "خرید موفق • ${working.trackingCode}",
                    message = "${working.productTitle} برای ${working.targetRecipient} به صورت خودکار فعال شد",
                    isSuccess = true,
                    agentCommissionAfn = working.agentCommissionAfn
                )
            )
        } else {
            // Final retry failure: release temporary reservation so inventory is NOT falsely deducted
            dao.releaseReservedStock(working.productId)

            dao.updateAutoOrder(
                working.copy(
                    status = AutoOrderStatus.QUEUED_RETRY.name,
                    stockDeducted = false,
                    statusMessage = "در حال پیگیری • تأمین‌کننده موقتاً در دسترس نیست ($finalMsg)"
                )
            )

            dao.insertAdminAlert(
                AdminAlertEntity(
                    title = "اختلال در API تأمین‌کننده (${working.operatorName})",
                    description = "سفارش ${working.trackingCode} پس از $maxAttempts تلاش در صف انتظار قرار گرفت.",
                    severityHigh = true,
                    isRead = false,
                    createdAt = now
                )
            )

            dao.insertAdminLog(
                AdminLogEntity(
                    actorName = "سیستم خودکار",
                    roleName = "OPERATOR",
                    actionTitle = "انتقال سفارش به صف انتظار API",
                    detail = "${working.trackingCode} • ${working.productTitle} (${working.targetRecipient})"
                )
            )

            onOrderFinished(
                OrderEventNotification(
                    orderId = working.id,
                    trackingCode = working.trackingCode,
                    title = "در حال پیگیری • ${working.trackingCode}",
                    message = "سفارش در صف انتظار قرار گرفت و پس از اتصال تأمین‌کننده خودکار فعال می‌شود",
                    isSuccess = false
                )
            )
        }
    }
}
