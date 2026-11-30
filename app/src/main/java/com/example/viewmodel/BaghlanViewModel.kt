package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AutoOrderEntity
import com.example.data.AutoOrderSubmitResult
import com.example.data.BaghlanRepository
import com.example.data.DepositSlipEntity
import com.example.data.ProductEntity
import com.example.data.PromoBannerEntity
import com.example.data.SavedContactEntity
import com.example.data.SubAgentEntity
import com.example.data.TransactionEntity
import com.example.data.TransferReceiptResult
import com.example.data.UserPreferences
import com.example.localization.AppLanguage
import com.example.localization.stringsFor
import com.example.model.AccountTier
import com.example.model.AutoPaymentMethod
import com.example.model.CompanyBankAccount
import com.example.model.Country
import com.example.model.CurrencyCode
import com.example.model.DepositSlipPurpose
import com.example.model.DigitalProduct
import com.example.model.DigitalServiceCategory
import com.example.model.PaymentMethod
import com.example.model.SupportMessage
import com.example.model.TransactionType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.UUID

data class LiveOrderBanner(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val message: String,
    val isSuccess: Boolean = true
)

data class BaghlanUiState(
    val prefs: UserPreferences = UserPreferences(),
    val wallets: Map<CurrencyCode, Double> = CurrencyCode.entries.associateWith { 0.0 },
    val transactions: List<TransactionEntity> = emptyList(),
    val subAgents: List<SubAgentEntity> = emptyList(),
    val savedContacts: List<SavedContactEntity> = emptyList(),
    val depositSlips: List<DepositSlipEntity> = emptyList(),
    val registeredUsernames: Set<String> = emptySet(),
    val products: List<ProductEntity> = emptyList(),
    val autoOrders: List<AutoOrderEntity> = emptyList(),
    val banners: List<PromoBannerEntity> = emptyList(),
    val selectedServiceCategory: DigitalServiceCategory = DigitalServiceCategory.ALL,
    val selectedOperatorFilter: String? = null,
    val liveBanner: LiveOrderBanner? = null,
    val isPinUnlocked: Boolean = true,
    val supportMessages: List<SupportMessage> = emptyList()
) {
    fun totalBalanceIn(currency: CurrencyCode): Double {
        return wallets.entries.sumOf { (code, amount) ->
            code.convertTo(amount, currency)
        }
    }

    val todayCommissionAfn: Double
        get() = transactions
            .filter { it.type == TransactionType.COMMISSION.name }
            .sumOf { CurrencyCode.fromCode(it.currencyCode).convertTo(it.amount, CurrencyCode.AFN) }

    val monthlyAgentIncomeAfn: Double
        get() = todayCommissionAfn + subAgents.sumOf { it.commissionEarnedAfn * 0.25 }
}

class BaghlanViewModel(private val repo: BaghlanRepository) : ViewModel() {

    private val _selectedCategory = MutableStateFlow(DigitalServiceCategory.ALL)
    private val _selectedOperator = MutableStateFlow<String?>(null)
    private val _liveBanner = MutableStateFlow<LiveOrderBanner?>(null)
    private val _isPinUnlocked = MutableStateFlow(false)
    private val _pinGateChecked = MutableStateFlow(false)
    private val _supportMessages = MutableStateFlow(
        listOf(
            SupportMessage(
                id = "m0",
                text = "سلام! پشتیبانی ۲۴ ساعته بغلان پی در خدمت شماست. چطور می‌توانیم کمکتان کنیم؟",
                isFromUser = false,
                timeLabel = "اکنون"
            )
        )
    )

    private val walletMapFlow = repo.wallets.combine(repo.prefsRepo.preferences) { walletList, prefs ->
        val map = walletList.associate { CurrencyCode.fromCode(it.currencyCode) to it.balance }
        if (!_pinGateChecked.value) {
            _pinGateChecked.value = true
            _isPinUnlocked.value = !prefs.pinEnabled
        }
        map to prefs
    }

    private val slipsAndUsersFlow = combine(
        repo.depositSlips,
        repo.registeredUsernames,
        repo.products,
        repo.autoOrders,
        repo.banners
    ) { slips, usernames, products, autoOrders, banners ->
        ExtraDbSnapshot(
            slips = slips,
            registeredUsernames = usernames.map { it.lowercase() }.toSet(),
            products = products,
            autoOrders = autoOrders,
            banners = banners
        )
    }

    private val baseDataFlow = combine(
        walletMapFlow,
        repo.transactions,
        repo.subAgents,
        repo.savedContacts,
        slipsAndUsersFlow
    ) { walletAndPrefs, txs, agents, contacts, extra ->
        BaseDbSnapshot(
            wallets = walletAndPrefs.first,
            prefs = walletAndPrefs.second,
            txs = txs,
            agents = agents,
            contacts = contacts,
            slips = extra.slips,
            registeredUsernames = extra.registeredUsernames,
            products = extra.products,
            autoOrders = extra.autoOrders,
            banners = extra.banners
        )
    }

    val uiState: StateFlow<BaghlanUiState> = combine(
        baseDataFlow,
        _selectedCategory,
        _selectedOperator,
        _liveBanner,
        _isPinUnlocked,
        _supportMessages
    ) { values ->
        val db = values[0] as BaseDbSnapshot
        val category = values[1] as DigitalServiceCategory
        val operator = values[2] as String?
        val banner = values[3] as LiveOrderBanner?
        val pinUnlocked = values[4] as Boolean
        @Suppress("UNCHECKED_CAST")
        val chat = values[5] as List<SupportMessage>

        BaghlanUiState(
            prefs = db.prefs,
            wallets = CurrencyCode.entries.associateWith { db.wallets[it] ?: 0.0 },
            transactions = db.txs,
            subAgents = db.agents,
            savedContacts = db.contacts,
            depositSlips = db.slips,
            registeredUsernames = db.registeredUsernames,
            products = db.products,
            autoOrders = db.autoOrders,
            banners = db.banners,
            selectedServiceCategory = category,
            selectedOperatorFilter = operator,
            liveBanner = banner,
            isPinUnlocked = pinUnlocked,
            supportMessages = chat
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BaghlanUiState()
    )

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
        viewModelScope.launch {
            repo.orderNotifications.collect { event ->
                val commissionSuffix = if (event.isSuccess && event.agentCommissionAfn > 0.0) {
                    " • +${CurrencyCode.AFN.formatAmount(event.agentCommissionAfn)} کمیسیون نماینده"
                } else ""
                showBanner(
                    title = event.title,
                    message = event.message + commissionSuffix,
                    isSuccess = event.isSuccess
                )
            }
        }
    }

    fun login(name: String?, phone: String, tier: AccountTier?) {
        viewModelScope.launch {
            repo.prefsRepo.login(name, phone, tier)
            _isPinUnlocked.value = true
        }
    }

    fun register(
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
        viewModelScope.launch {
            repo.registerUser(
                fullName = fullName,
                phone = phone,
                username = username,
                password = password,
                purchasePin = purchasePin,
                country = country,
                tier = tier,
                language = language,
                referralCode = referralCode,
                profilePhotoPath = profilePhotoPath
            )
            _isPinUnlocked.value = true
            val s = stringsFor(language)
            showBanner(
                title = s.appName,
                message = "خوش آمدید $fullName! حساب شما فعال شد."
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.prefsRepo.logout()
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repo.prefsRepo.setLanguage(language) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { repo.prefsRepo.setDarkMode(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.prefsRepo.setNotificationsEnabled(enabled) }
    }

    fun setAccountTier(tier: AccountTier) {
        viewModelScope.launch { repo.prefsRepo.setAccountTier(tier) }
    }

    fun setPinEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.prefsRepo.setPinEnabled(enabled)
            _isPinUnlocked.value = true
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.prefsRepo.setBiometricEnabled(enabled) }
    }

    fun setDisplayCurrency(currency: CurrencyCode) {
        viewModelScope.launch { repo.prefsRepo.setDisplayCurrency(currency) }
    }

    fun toggleHideBalances() {
        viewModelScope.launch {
            repo.prefsRepo.setHideBalances(!uiState.value.prefs.hideBalances)
        }
    }

    fun unlockPin(code: String): Boolean {
        val valid = code == uiState.value.prefs.pinCode
        if (valid) _isPinUnlocked.value = true
        return valid
    }

    fun selectServiceCategory(category: DigitalServiceCategory, operator: String? = null) {
        _selectedCategory.value = category
        _selectedOperator.value = operator
    }

    fun selectOperatorFilter(operator: String?) {
        _selectedOperator.value = operator
    }

    fun dismissBanner() {
        _liveBanner.value = null
    }

    private fun showBanner(title: String, message: String, isSuccess: Boolean = true) {
        if (uiState.value.prefs.notificationsEnabled || !isSuccess) {
            _liveBanner.value = LiveOrderBanner(title = title, message = message, isSuccess = isSuccess)
        }
    }

    fun deposit(currency: CurrencyCode, amount: Double, note: String) {
        viewModelScope.launch {
            val s = stringsFor(uiState.value.prefs.language)
            if (amount <= 0.0) {
                showBanner(s.walletTitle, s.enterValidAmount, isSuccess = false)
                return@launch
            }
            val ok = repo.deposit(currency, amount, note)
            if (ok) {
                showBanner(s.walletTitle, "${s.walletUpdatedNotice} (+${currency.formatAmount(amount)})")
            }
        }
    }

    fun withdraw(currency: CurrencyCode, amount: Double, destination: String) {
        viewModelScope.launch {
            val s = stringsFor(uiState.value.prefs.language)
            if (amount <= 0.0) {
                showBanner(s.walletTitle, s.enterValidAmount, isSuccess = false)
                return@launch
            }
            val ok = repo.withdraw(currency, amount, destination)
            if (ok) {
                showBanner(s.walletTitle, "${s.walletUpdatedNotice} (-${currency.formatAmount(amount)})")
            } else {
                showBanner(s.walletTitle, s.insufficientBalance, isSuccess = false)
            }
        }
    }

    fun convertCurrency(from: CurrencyCode, to: CurrencyCode, amount: Double) {
        viewModelScope.launch {
            val s = stringsFor(uiState.value.prefs.language)
            if (amount <= 0.0 || from == to) {
                showBanner(s.quickConvert, s.enterValidAmount, isSuccess = false)
                return@launch
            }
            val ok = repo.convertCurrency(from, to, amount)
            if (ok) {
                val received = from.convertTo(amount, to)
                showBanner(
                    s.quickConvert,
                    "${from.formatAmount(amount)} → ${to.formatAmount(received)}"
                )
            } else {
                showBanner(s.quickConvert, s.insufficientBalance, isSuccess = false)
            }
        }
    }

    fun sendTransfer(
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
        onComplete: (TransferReceiptResult?) -> Unit
    ) {
        viewModelScope.launch {
            val prefs = uiState.value.prefs
            val s = stringsFor(prefs.language)
            if (senderName.isBlank() || senderPhone.isBlank() || receiverName.isBlank() || receiverPhone.isBlank()) {
                showBanner(s.transferHeaderShort, s.enterReceiverDetails, isSuccess = false)
                onComplete(null)
                return@launch
            }
            if (amount <= 0.0) {
                showBanner(s.transferHeaderShort, s.enterValidAmount, isSuccess = false)
                onComplete(null)
                return@launch
            }
            delay(450)
            val result = repo.sendTransfer(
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
                amount = amount,
                paymentMethod = paymentMethod,
                saveContact = saveContact,
                tier = prefs.accountTier,
                language = prefs.language
            )
            if (result != null) {
                showBanner(
                    s.transferHeaderShort,
                    "${s.transferSuccessNotice} • ${result.referenceCode}"
                )
            } else {
                showBanner(s.transferHeaderShort, s.insufficientBalance, isSuccess = false)
            }
            onComplete(result)
        }
    }

    fun purchaseAutoProduct(
        product: DigitalProduct,
        targetId: String,
        paymentMethod: AutoPaymentMethod,
        payCurrency: CurrencyCode,
        onQueued: (orderId: Long) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val prefs = uiState.value.prefs
            when (val res = repo.enqueueAutoPurchase(
                product = product,
                targetId = targetId,
                paymentMethod = paymentMethod,
                payCurrency = payCurrency,
                tier = prefs.accountTier,
                language = prefs.language
            )) {
                is AutoOrderSubmitResult.Queued -> {
                    onQueued(res.orderId)
                }
                is AutoOrderSubmitResult.ValidationError -> {
                    showBanner(stringsFor(prefs.language).servicesTitle, res.messageFa, isSuccess = false)
                    onError(res.messageFa)
                }
                is AutoOrderSubmitResult.OutOfStock -> {
                    showBanner(stringsFor(prefs.language).servicesTitle, res.messageFa, isSuccess = false)
                    onError(res.messageFa)
                }
                is AutoOrderSubmitResult.InsufficientBalance -> {
                    showBanner(stringsFor(prefs.language).servicesTitle, res.messageFa, isSuccess = false)
                    onError(res.messageFa)
                }
            }
        }
    }

    fun retryAutoOrder(orderId: Long) {
        viewModelScope.launch {
            repo.retryAutoOrder(orderId)
        }
    }

    fun recordBannerClick(bannerId: Long) {
        viewModelScope.launch {
            repo.recordBannerClick(bannerId)
        }
    }

    fun purchaseDigitalProduct(
        product: DigitalProduct,
        targetId: String,
        payCurrency: CurrencyCode,
        onSuccess: () -> Unit
    ) {
        purchaseAutoProduct(
            product = product,
            targetId = targetId,
            paymentMethod = AutoPaymentMethod.WALLET,
            payCurrency = payCurrency,
            onQueued = { onSuccess() },
            onError = {}
        )
    }

    fun addSubAgent(name: String, city: String, phone: String) {
        viewModelScope.launch {
            if (name.isNotBlank() && phone.isNotBlank()) {
                repo.addSubAgent(name, city, phone)
                showBanner(
                    stringsFor(uiState.value.prefs.language).agentPanelTitle,
                    "$name ($city)"
                )
            }
        }
    }

    fun sendSupportMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = SupportMessage(
            id = UUID.randomUUID().toString(),
            text = text.trim(),
            isFromUser = true,
            timeLabel = "اکنون"
        )
        val autoReply = SupportMessage(
            id = UUID.randomUUID().toString(),
            text = "پیام شما دریافت شد. کارشناس پشتیبانی بغلان پی تا چند لحظه دیگر پاسخگوی شماست.",
            isFromUser = false,
            timeLabel = "اکنون"
        )
        _supportMessages.value = _supportMessages.value + userMsg + autoReply
    }

    fun submitDepositSlip(
        currency: CurrencyCode,
        destinationAccount: CompanyBankAccount,
        amountDecimal: BigDecimal,
        purpose: DepositSlipPurpose,
        orderOrRemittanceCode: String,
        imagePaths: List<String>,
        description: String,
        onSubmitted: (DepositSlipEntity) -> Unit
    ) {
        viewModelScope.launch {
            val prefs = uiState.value.prefs
            val slip = repo.submitDepositSlip(
                submitterName = prefs.userName,
                submitterPhone = prefs.userPhone,
                currency = currency,
                destinationAccountId = destinationAccount.id,
                destinationAccountLabel = destinationAccount.dropdownLabel,
                amountDecimal = amountDecimal,
                purpose = purpose,
                orderOrRemittanceCode = orderOrRemittanceCode,
                imagePaths = imagePaths,
                description = description
            )
            showBanner(
                title = "فیش واریزی ثبت شد",
                message = "کد پیگیری ${slip.trackingCode} • در انتظار بررسی مدیر"
            )
            onSubmitted(slip)
        }
    }

    private data class ExtraDbSnapshot(
        val slips: List<DepositSlipEntity>,
        val registeredUsernames: Set<String>,
        val products: List<ProductEntity>,
        val autoOrders: List<AutoOrderEntity>,
        val banners: List<PromoBannerEntity>
    )

    private data class BaseDbSnapshot(
        val wallets: Map<CurrencyCode, Double>,
        val prefs: UserPreferences,
        val txs: List<TransactionEntity>,
        val agents: List<SubAgentEntity>,
        val contacts: List<SavedContactEntity>,
        val slips: List<DepositSlipEntity>,
        val registeredUsernames: Set<String>,
        val products: List<ProductEntity>,
        val autoOrders: List<AutoOrderEntity>,
        val banners: List<PromoBannerEntity>
    )

    class Factory(private val repo: BaghlanRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BaghlanViewModel(repo) as T
        }
    }
}
