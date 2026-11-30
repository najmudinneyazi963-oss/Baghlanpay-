package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AdminLogEntity
import com.example.data.AutoOrderEntity
import com.example.data.AutoOrderProcessor
import com.example.data.BaghlanDao
import com.example.data.DepositSlipEntity
import com.example.data.ExchangeRateEntity
import com.example.data.ProductEntity
import com.example.data.PromoBannerEntity
import com.example.data.SeedData
import com.example.data.SupplierApiRegistry
import com.example.data.WalletTransactionEntity
import com.example.model.AdminAgentRecord
import com.example.model.AdminAlertItem
import com.example.model.AdminAuditLog
import com.example.model.AdminExchangeRate
import com.example.model.AdminProductRecord
import com.example.model.AdminRole
import com.example.model.AdminSection
import com.example.model.AdminSeedData
import com.example.model.AdminStaffMember
import com.example.model.AdminSystemSettings
import com.example.model.AdminTicket
import com.example.model.AdminTicketMessage
import com.example.model.AdminTransactionRecord
import com.example.model.AdminTxLog
import com.example.model.AdminTxStatus
import com.example.model.AdminUserRecord
import com.example.model.AgentApprovalStatus
import com.example.model.CurrencyCode
import com.example.model.DepositSlipStatus
import com.example.model.DigitalServiceCategory
import com.example.model.RateHistoryEntry
import com.example.model.SupplierApiMode
import com.example.model.TicketStatus
import com.example.model.UserAccountStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class AdminUiState(
    val currentSection: AdminSection = AdminSection.DASHBOARD,
    val activeRole: AdminRole = AdminRole.SUPER_ADMIN,
    val activeAdminName: String = "نصرت مقیمی",
    val searchQuery: String = "",
    val alerts: List<AdminAlertItem> = AdminSeedData.initialAlerts(),
    val users: List<AdminUserRecord> = AdminSeedData.initialUsers(),
    val agents: List<AdminAgentRecord> = AdminSeedData.initialAgents(),
    val transactions: List<AdminTransactionRecord> = AdminSeedData.initialTransactions(),
    val platformReserves: Map<CurrencyCode, Double> = mapOf(
        CurrencyCode.AFN to 4_250_000.0,
        CurrencyCode.IRT to 1_850_000_000.0,
        CurrencyCode.TRY to 680_000.0,
        CurrencyCode.USD to 84_500.0,
        CurrencyCode.USDT to 52_000.0
    ),
    val products: List<AdminProductRecord> = AdminSeedData.initialProducts(),
    val exchangeRates: List<AdminExchangeRate> = AdminSeedData.initialRates(),
    val rateHistory: List<RateHistoryEntry> = AdminSeedData.initialRateHistory(),
    val tickets: List<AdminTicket> = AdminSeedData.initialTickets(),
    val staff: List<AdminStaffMember> = AdminSeedData.initialStaff(),
    val auditLogs: List<AdminAuditLog> = AdminSeedData.initialAuditLogs(),
    val depositSlips: List<DepositSlipEntity> = SeedData.initialDepositSlips(),
    val autoOrders: List<AutoOrderEntity> = emptyList(),
    val banners: List<PromoBannerEntity> = SeedData.initialPromoBanners(),
    val supplierApiMode: SupplierApiMode = SupplierApiMode.ONLINE,
    val walletLedgerCount: Int = 0,
    val settings: AdminSystemSettings = AdminSystemSettings(),
    val toastMessage: String? = null
) {
    val unreadAlertCount: Int get() = alerts.count { !it.isRead }
    val activeUsersTodayCount: Int get() = users.count { it.status == UserAccountStatus.ACTIVE } * 64 + 18
    val pendingTransfersCount: Int get() = transactions.count {
        it.status == AdminTxStatus.PENDING || it.status == AdminTxStatus.UNDER_REVIEW
    }
    val pendingSlipsCount: Int get() = depositSlips.count { it.status == DepositSlipStatus.PENDING.name }
    val queuedAutoOrdersCount: Int get() = autoOrders.count {
        it.status == com.example.model.AutoOrderStatus.QUEUED_RETRY.name ||
            it.status == com.example.model.AutoOrderStatus.QUEUED.name
    }
    val activeAgentsCount: Int get() = agents.count { it.approvalStatus == AgentApprovalStatus.APPROVED }
}

class AdminViewModel(private val dao: BaghlanDao? = null) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            SupplierApiRegistry.mode.collect { mode ->
                _uiState.update { it.copy(supplierApiMode = mode) }
            }
        }
        if (dao != null) {
            viewModelScope.launch {
                dao.observeWalletLedger().collect { ledger ->
                    _uiState.update { it.copy(walletLedgerCount = ledger.size) }
                }
            }
            viewModelScope.launch {
                dao.observeDepositSlips().collect { slips ->
                    _uiState.update { it.copy(depositSlips = slips) }
                }
            }
            viewModelScope.launch {
                dao.observeAutoOrders().collect { orders ->
                    _uiState.update { it.copy(autoOrders = orders) }
                }
            }
            viewModelScope.launch {
                dao.observeAllBanners().collect { dbBanners ->
                    _uiState.update { it.copy(banners = dbBanners) }
                }
            }
            viewModelScope.launch {
                dao.observeActiveProducts().collect { dbProducts ->
                    if (dbProducts.isNotEmpty()) {
                        val mapped = dbProducts.map { ep ->
                            val cat = DigitalServiceCategory.entries.firstOrNull { it.name == ep.category }
                                ?: DigitalServiceCategory.AF_INTERNET
                            AdminProductRecord(
                                id = ep.id,
                                name = ep.nameFa.ifBlank { ep.name },
                                category = cat,
                                operatorName = ep.provider,
                                priceUsd = ep.priceUsd.toDouble(),
                                stockCount = ep.availableStock,
                                autoStock = true,
                                active = ep.isActive,
                                salesCount = ep.salesCount
                            )
                        }
                        _uiState.update { it.copy(products = mapped) }
                    }
                }
            }
            viewModelScope.launch {
                val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
                dao.observeAdminAlerts().collect { dbAlerts ->
                    val mapped = dbAlerts.map { al ->
                        AdminAlertItem(
                            id = "db_al_${al.id}",
                            title = al.title,
                            description = al.description,
                            severityHigh = al.severityHigh,
                            timeLabel = timeFmt.format(Date(al.createdAt)),
                            isRead = al.isRead
                        )
                    }
                    _uiState.update { it.copy(alerts = mapped + AdminSeedData.initialAlerts()) }
                }
            }
            viewModelScope.launch {
                val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
                dao.observeAdminLogs().collect { persisted ->
                    if (persisted.isNotEmpty()) {
                        val mapped = persisted.map { entity ->
                            val role = AdminRole.entries.firstOrNull { it.name == entity.roleName }
                                ?: AdminRole.SUPER_ADMIN
                            AdminAuditLog(
                                id = "db_${entity.id}",
                                actorName = entity.actorName,
                                role = role,
                                actionTitle = entity.actionTitle,
                                detail = entity.detail,
                                timeLabel = timeFmt.format(Date(entity.createdAt))
                            )
                        }
                        _uiState.update { state ->
                            state.copy(auditLogs = mapped + AdminSeedData.initialAuditLogs())
                        }
                    }
                }
            }
        }
    }

    fun selectSection(section: AdminSection) {
        _uiState.update { it.copy(currentSection = section) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun markAllAlertsRead() {
        dao?.let { d ->
            viewModelScope.launch { d.markAllAdminAlertsRead() }
        }
        _uiState.update { state ->
            state.copy(alerts = state.alerts.map { it.copy(isRead = true) })
        }
    }

    fun setSupplierApiMode(mode: SupplierApiMode) {
        SupplierApiRegistry.setMode(mode)
        _uiState.update { state ->
            val log = createLog(state, "تغییر وضعیت API تأمین‌کنندگان", mode.titleFa)
            state.copy(
                supplierApiMode = mode,
                auditLogs = listOf(log) + state.auditLogs,
                toastMessage = "وضعیت API تأمین‌کنندگان: ${mode.titleFa}"
            )
        }
        if (mode != SupplierApiMode.OFFLINE) {
            retryAllQueuedOrders()
        }
    }

    fun retryAllQueuedOrders() {
        val d = dao ?: return
        viewModelScope.launch {
            val processor = AutoOrderProcessor(dao = d)
            val count = processor.retryAllQueuedOrders()
            if (count > 0) {
                _uiState.update {
                    it.copy(toastMessage = "$count سفارش در صف انتظار برای فعال‌سازی مجدد ارسال شد")
                }
            }
        }
    }

    fun switchRole(role: AdminRole) {
        _uiState.update { state ->
            val log = createLog(state, "تغییر نقش فعال", "نقش مدیریتی به ${role.titleFa} تغییر یافت")
            state.copy(
                activeRole = role,
                auditLogs = listOf(log) + state.auditLogs,
                toastMessage = "نقش فعال: ${role.titleFa}"
            )
        }
    }

    // --- Users Management ---
    fun toggleUserBlock(userId: String) {
        _uiState.update { state ->
            var targetName = ""
            var newStatus = UserAccountStatus.ACTIVE
            val updated = state.users.map { user ->
                if (user.id == userId) {
                    targetName = user.name
                    newStatus = if (user.status == UserAccountStatus.BLOCKED) {
                        UserAccountStatus.ACTIVE
                    } else {
                        UserAccountStatus.BLOCKED
                    }
                    user.copy(status = newStatus)
                } else user
            }
            val log = createLog(state, "تغییر وضعیت کاربر", "$targetName → ${newStatus.titleFa}")
            state.copy(
                users = updated,
                auditLogs = listOf(log) + state.auditLogs,
                toastMessage = "$targetName: ${newStatus.titleFa}"
            )
        }
    }

    fun adjustUserBalance(userId: String, currency: CurrencyCode, delta: Double) {
        if (delta == 0.0) return
        _uiState.update { state ->
            var targetName = ""
            val updated = state.users.map { user ->
                if (user.id == userId) {
                    targetName = user.name
                    val current = user.wallets[currency] ?: 0.0
                    val next = maxOf(0.0, current + delta)
                    user.copy(wallets = user.wallets + (currency to next))
                } else user
            }
            val sign = if (delta >= 0) "+" else ""
            val log = createLog(state, "تعدیل دستی موجودی کاربر", "$targetName: $sign${currency.formatAmount(delta)}")
            state.copy(
                users = updated,
                auditLogs = listOf(log) + state.auditLogs,
                toastMessage = "موجودی $targetName به‌روزرسانی شد"
            )
        }
    }

    fun sendUserDirectMessage(userId: String, message: String) {
        if (message.isBlank()) return
        _uiState.update { state ->
            val user = state.users.firstOrNull { it.id == userId } ?: return@update state
            val log = createLog(state, "ارسال پیام به کاربر", "${user.name}: $message")
            state.copy(
                auditLogs = listOf(log) + state.auditLogs,
                toastMessage = "پیام برای ${user.name} ارسال شد"
            )
        }
    }

    // --- Agents Management ---
    fun updateAgentCommission(agentId: String, newPercent: Double) {
        _uiState.update { state ->
            var agentName = ""
            val updated = state.agents.map { ag ->
                if (ag.id == agentId) {
                    agentName = ag.name
                    ag.copy(commissionPercent = newPercent)
                } else ag
            }
            val log = createLog(state, "تغییر درصد کمیسیون نماینده", "$agentName → $newPercent٪")
            state.copy(
                agents = updated,
                auditLogs = listOf(log) + state.auditLogs,
                toastMessage = "کمیسیون $agentName روی $newPercent٪ تنظیم شد"
            )
        }
    }

    fun setAgentApproval(agentId: String, status: AgentApprovalStatus) {
        _uiState.update { state ->
            var agentName = ""
            val updated = state.agents.map { ag ->
                if (ag.id == agentId) {
                    agentName = ag.name
                    ag.copy(approvalStatus = status)
                } else ag
            }
            val log = createLog(state, "تعیین وضعیت نمایندگی", "$agentName → ${status.titleFa}")
            state.copy(
                agents = updated,
                auditLogs = listOf(log) + state.auditLogs,
                toastMessage = "$agentName: ${status.titleFa}"
            )
        }
    }

    // --- Transactions & Remittances ---
    fun updateTransactionStatus(txId: String, newStatus: AdminTxStatus, adminNote: String) {
        _uiState.update { state ->
            var ref = ""
            val updated = state.transactions.map { tx ->
                if (tx.id == txId) {
                    ref = tx.refCode
                    val newLog = AdminTxLog(
                        time = "اکنون",
                        actor = state.activeAdminName,
                        note = "تغییر وضعیت به ${newStatus.titleFa}${if (adminNote.isNotBlank()) ": $adminNote" else ""}"
                    )
                    tx.copy(
                        status = newStatus,
                        note = adminNote.ifBlank { tx.note },
                        logs = tx.logs + newLog
                    )
                } else tx
            }
            val log = createLog(state, "تغییر وضعیت تراکنش", "$ref → ${newStatus.titleFa}")
            state.copy(
                transactions = updated,
                auditLogs = listOf(log) + state.auditLogs,
                toastMessage = "وضعیت $ref به ${newStatus.titleFa} تغییر یافت"
            )
        }
    }

    fun buildTransactionsCsv(): String {
        val header = "RefCode,User,Type,Currency,Amount,Status,Date,Note\n"
        val rows = _uiState.value.transactions.joinToString("\n") { tx ->
            "${tx.refCode},${tx.userName},${tx.typeLabel},${tx.currency.code},${tx.amount},${tx.status.titleFa},${tx.dateLabel},${tx.note}"
        }
        return header + rows
    }

    // --- Deposit Slips Review (Separated per currency) ---
    fun reviewDepositSlip(slipId: Long, approve: Boolean, adminNote: String) {
        val state = _uiState.value
        if (dao != null) {
            viewModelScope.launch {
                val updated = dao.reviewDepositSlip(
                    slipId = slipId,
                    approve = approve,
                    adminNote = adminNote,
                    actorName = state.activeAdminName,
                    roleName = state.activeRole.name
                )
                if (updated != null) {
                    _uiState.update {
                        it.copy(
                            toastMessage = if (approve) {
                                "فیش ${updated.trackingCode} (${updated.currencyCode}) تأیید شد"
                            } else {
                                "فیش ${updated.trackingCode} (${updated.currencyCode}) رد شد"
                            }
                        )
                    }
                }
            }
        } else {
            val now = System.currentTimeMillis()
            val resolvedNote = adminNote.ifBlank {
                if (approve) "تأیید واریز توسط مدیر" else "عدم تطابق فیش"
            }
            _uiState.update { cur ->
                val target = cur.depositSlips.firstOrNull { it.id == slipId } ?: return@update cur
                val updatedSlips = cur.depositSlips.map { s ->
                    if (s.id == slipId) {
                        s.copy(
                            status = if (approve) DepositSlipStatus.APPROVED.name else DepositSlipStatus.REJECTED.name,
                            adminNote = resolvedNote,
                            reviewedAt = now
                        )
                    } else s
                }
                val log = createLog(
                    cur,
                    if (approve) "تأیید فیش واریزی ${target.currencyCode}" else "رد فیش واریزی ${target.currencyCode}",
                    "${target.trackingCode}: $resolvedNote"
                )
                cur.copy(
                    depositSlips = updatedSlips,
                    auditLogs = listOf(log) + cur.auditLogs,
                    toastMessage = if (approve) "فیش ${target.trackingCode} تأیید شد" else "فیش ${target.trackingCode} رد شد"
                )
            }
        }
    }

    // --- Platform Wallet Reserves ---
    fun adjustPlatformReserve(currency: CurrencyCode, delta: Double) {
        _uiState.update { state ->
            val current = state.platformReserves[currency] ?: 0.0
            val updated = maxOf(0.0, current + delta)
            val log = createLog(state, "تعدیل خزانه ${currency.code}", "تغییر ${currency.formatAmount(delta)}")
            dao?.let { d ->
                viewModelScope.launch {
                    d.appendWalletLedger(
                        WalletTransactionEntity(
                            walletCurrency = currency.code,
                            type = if (delta >= 0) "deposit" else "withdraw",
                            amount = BigDecimal.valueOf(delta),
                            balanceAfter = BigDecimal.valueOf(updated),
                            referenceId = "ADM-${UUID.randomUUID().toString().take(6)}",
                            description = "تعدیل دستی خزانه توسط ${state.activeAdminName}"
                        )
                    )
                }
            }
            state.copy(
                platformReserves = state.platformReserves + (currency to updated),
                auditLogs = listOf(log) + state.auditLogs,
                toastMessage = "موجودی خزانه ${currency.code} به‌روزرسانی شد"
            )
        }
    }

    // --- Digital Products ---
    fun upsertProduct(
        id: String?,
        name: String,
        category: DigitalServiceCategory,
        operatorName: String,
        priceUsd: Double,
        stockCount: Int,
        autoStock: Boolean,
        active: Boolean
    ) {
        if (name.isBlank()) return
        _uiState.update { state ->
            val exists = id != null && state.products.any { it.id == id }
            val updated = if (exists) {
                state.products.map { p ->
                    if (p.id == id) {
                        p.copy(
                            name = name,
                            category = category,
                            operatorName = operatorName,
                            priceUsd = priceUsd,
                            stockCount = stockCount,
                            autoStock = autoStock,
                            active = active
                        )
                    } else p
                }
            } else {
                listOf(
                    AdminProductRecord(
                        id = "prd_${UUID.randomUUID().toString().take(6)}",
                        name = name,
                        category = category,
                        operatorName = operatorName.ifBlank { "بغلان پی" },
                        priceUsd = priceUsd,
                        stockCount = stockCount,
                        autoStock = autoStock,
                        active = active,
                        salesCount = 0
                    )
                ) + state.products
            }
            val finalId = if (exists) id!! else updated.first().id
            dao?.let { d ->
                viewModelScope.launch {
                    d.upsertProduct(
                        ProductEntity(
                            id = finalId,
                            category = category.name,
                            name = name,
                            nameFa = name,
                            provider = operatorName.ifBlank { "بغلان پی" },
                            priceUsd = BigDecimal.valueOf(priceUsd),
                            stock = stockCount,
                            isActive = active,
                            deletedAt = null
                        )
                    )
                }
            }
            val log = createLog(state, if (exists) "ویرایش محصول دیجیتال" else "افزودن محصول دیجیتال", name)
            state.copy(
                products = updated,
                auditLogs = listOf(log) + state.auditLogs,
                toastMessage = "محصول «$name» ذخیره شد"
            )
        }
    }

    fun toggleProductActive(productId: String) {
        _uiState.update { state ->
            var toggled: AdminProductRecord? = null
            val updated = state.products.map { p ->
                if (p.id == productId) {
                    p.copy(active = !p.active).also { toggled = it }
                } else p
            }
            toggled?.let { prod ->
                dao?.let { d ->
                    viewModelScope.launch {
                        d.upsertProduct(
                            ProductEntity(
                                id = prod.id,
                                category = prod.category.name,
                                name = prod.name,
                                nameFa = prod.name,
                                provider = prod.operatorName,
                                priceUsd = BigDecimal.valueOf(prod.priceUsd),
                                stock = prod.stockCount,
                                isActive = prod.active,
                                deletedAt = null
                            )
                        )
                    }
                }
            }
            val log = createLog(state, "تغییر وضعیت محصول", toggled?.name.orEmpty())
            state.copy(products = updated, auditLogs = listOf(log) + state.auditLogs)
        }
    }

    // --- Promotional Banners Management ---
    fun upsertBanner(banner: PromoBannerEntity) {
        if (banner.title.isBlank()) return
        val state = _uiState.value
        val isNew = banner.id == 0L
        val log = createLog(
            state,
            if (isNew) "افزودن بنر تبلیغاتی" else "ویرایش بنر تبلیغاتی",
            banner.title
        )
        if (dao != null) {
            viewModelScope.launch {
                if (isNew) dao.insertBanner(banner) else dao.updateBanner(banner)
                _uiState.update { cur ->
                    cur.copy(
                        auditLogs = listOf(log) + cur.auditLogs,
                        toastMessage = if (isNew) "بنر «${banner.title}» منتشر شد" else "بنر «${banner.title}» به‌روزرسانی شد"
                    )
                }
            }
        } else {
            _uiState.update { cur ->
                val updated = if (isNew) {
                    val nextId = (cur.banners.maxOfOrNull { it.id } ?: 0L) + 1L
                    cur.banners + banner.copy(id = nextId)
                } else {
                    cur.banners.map { if (it.id == banner.id) banner else it }
                }
                cur.copy(
                    banners = updated.sortedWith(compareBy<PromoBannerEntity> { it.displayOrder }.thenBy { it.id }),
                    auditLogs = listOf(log) + cur.auditLogs,
                    toastMessage = "بنر «${banner.title}» ذخیره شد"
                )
            }
        }
    }

    fun toggleBannerActive(bannerId: Long) {
        val state = _uiState.value
        val target = state.banners.firstOrNull { it.id == bannerId } ?: return
        val updatedBanner = target.copy(isActive = !target.isActive)
        val statusText = if (updatedBanner.isActive) "فعال" else "غیرفعال"
        val log = createLog(state, "تغییر وضعیت بنر", "${target.title} → $statusText")
        if (dao != null) {
            viewModelScope.launch {
                dao.updateBanner(updatedBanner)
                _uiState.update { cur ->
                    cur.copy(
                        auditLogs = listOf(log) + cur.auditLogs,
                        toastMessage = "بنر «${target.title}» $statusText شد"
                    )
                }
            }
        } else {
            _uiState.update { cur ->
                cur.copy(
                    banners = cur.banners.map { if (it.id == bannerId) updatedBanner else it },
                    auditLogs = listOf(log) + cur.auditLogs,
                    toastMessage = "بنر «${target.title}» $statusText شد"
                )
            }
        }
    }

    fun moveBannerOrder(bannerId: Long, moveUp: Boolean) {
        val state = _uiState.value
        val ordered = state.banners.sortedWith(compareBy<PromoBannerEntity> { it.displayOrder }.thenBy { it.id })
        val idx = ordered.indexOfFirst { it.id == bannerId }
        if (idx == -1) return
        val swapIdx = if (moveUp) idx - 1 else idx + 1
        if (swapIdx !in ordered.indices) return

        val reordered = ordered.toMutableList()
        val temp = reordered[idx]
        reordered[idx] = reordered[swapIdx]
        reordered[swapIdx] = temp

        val normalized = reordered.mapIndexed { i, b -> b.copy(displayOrder = i + 1) }
        val log = createLog(state, "تغییر ترتیب بنر", "${temp.title} → جایگاه ${swapIdx + 1}")
        if (dao != null) {
            viewModelScope.launch {
                dao.insertBanners(normalized)
                _uiState.update { cur ->
                    cur.copy(
                        auditLogs = listOf(log) + cur.auditLogs,
                        toastMessage = "ترتیب نمایش بنرها به‌روزرسانی شد"
                    )
                }
            }
        } else {
            _uiState.update { cur ->
                cur.copy(
                    banners = normalized,
                    auditLogs = listOf(log) + cur.auditLogs,
                    toastMessage = "ترتیب نمایش بنرها به‌روزرسانی شد"
                )
            }
        }
    }

    fun deleteBanner(bannerId: Long) {
        val state = _uiState.value
        val target = state.banners.firstOrNull { it.id == bannerId } ?: return
        val log = createLog(state, "حذف بنر تبلیغاتی", target.title)
        if (dao != null) {
            viewModelScope.launch {
                dao.deleteBannerById(bannerId)
                _uiState.update { cur ->
                    cur.copy(
                        auditLogs = listOf(log) + cur.auditLogs,
                        toastMessage = "بنر «${target.title}» حذف شد"
                    )
                }
            }
        } else {
            _uiState.update { cur ->
                cur.copy(
                    banners = cur.banners.filterNot { it.id == bannerId },
                    auditLogs = listOf(log) + cur.auditLogs,
                    toastMessage = "بنر «${target.title}» حذف شد"
                )
            }
        }
    }

    // --- Exchange Rates ---
    fun updateExchangeRate(currency: CurrencyCode, newRate: Double, newMargin: Double, autoSync: Boolean) {
        if (newRate <= 0.0) return
        _uiState.update { state ->
            var oldRateStr = ""
            val updatedRates = state.exchangeRates.map { r ->
                if (r.currency == currency) {
                    oldRateStr = r.ratePerUsd.toString()
                    r.copy(
                        ratePerUsd = newRate,
                        marginPercent = newMargin,
                        apiAutoSync = autoSync,
                        lastUpdated = "اکنون"
                    )
                } else r
            }
            dao?.let { d ->
                viewModelScope.launch {
                    d.upsertExchangeRate(
                        ExchangeRateEntity(
                            currencyCode = currency.code,
                            ratePerUsd = BigDecimal.valueOf(newRate),
                            marginPercent = BigDecimal.valueOf(newMargin),
                            isManual = !autoSync
                        )
                    )
                }
            }
            val hist = RateHistoryEntry(
                id = UUID.randomUUID().toString(),
                pair = "USD / ${currency.code}",
                oldRate = oldRateStr,
                newRate = newRate.toString(),
                actor = state.activeAdminName,
                timeLabel = "اکنون"
            )
            val log = createLog(state, "تغییر نرخ ارز ${currency.code}", "$oldRateStr → $newRate (مارجین $newMargin٪)")
            state.copy(
                exchangeRates = updatedRates,
                rateHistory = listOf(hist) + state.rateHistory,
                auditLogs = listOf(log) + state.auditLogs,
                toastMessage = "نرخ ${currency.code} ذخیره شد"
            )
        }
    }

    // --- System Settings ---
    fun saveSystemSettings(newSettings: AdminSystemSettings) {
        _uiState.update { state ->
            val log = createLog(state, "ذخیره تنظیمات سیستم", "تنظیمات عمومی، کارمزد و امنیت به‌روزرسانی شد")
            state.copy(
                settings = newSettings,
                auditLogs = listOf(log) + state.auditLogs,
                toastMessage = "تنظیمات سیستم با موفقیت ذخیره شد"
            )
        }
    }

    // --- Support & Tickets ---
    fun replyTicket(ticketId: String, text: String, resolve: Boolean = false) {
        if (text.isBlank() && !resolve) return
        _uiState.update { state ->
            var subj = ""
            val updated = state.tickets.map { tk ->
                if (tk.id == ticketId) {
                    subj = tk.subject
                    val newMsgs = if (text.isNotBlank()) {
                        tk.messages + AdminTicketMessage(
                            id = UUID.randomUUID().toString(),
                            sender = state.activeAdminName,
                            isAdmin = true,
                            text = text.trim(),
                            timeLabel = "اکنون"
                        )
                    } else tk.messages
                    tk.copy(
                        status = if (resolve) TicketStatus.RESOLVED else TicketStatus.IN_PROGRESS,
                        updatedAt = "اکنون",
                        messages = newMsgs
                    )
                } else tk
            }
            val log = createLog(state, "پاسخ به تیکت پشتیبانی", subj)
            state.copy(
                tickets = updated,
                auditLogs = listOf(log) + state.auditLogs,
                toastMessage = if (resolve) "تیکت بسته شد" else "پاسخ ارسال شد"
            )
        }
    }

    // --- Staff & Roles ---
    fun addStaffMember(name: String, contact: String, role: AdminRole, twoFactor: Boolean) {
        if (name.isBlank() || contact.isBlank()) return
        _uiState.update { state ->
            val member = AdminStaffMember(
                id = "st_${UUID.randomUUID().toString().take(5)}",
                name = name.trim(),
                emailOrPhone = contact.trim(),
                role = role,
                twoFactorEnabled = twoFactor,
                active = true
            )
            val log = createLog(state, "افزودن مدیر جدید", "$name (${role.titleFa})")
            state.copy(
                staff = listOf(member) + state.staff,
                auditLogs = listOf(log) + state.auditLogs,
                toastMessage = "مدیر جدید اضافه شد"
            )
        }
    }

    fun toggleStaff2FA(staffId: String) {
        _uiState.update { state ->
            val updated = state.staff.map { s ->
                if (s.id == staffId) s.copy(twoFactorEnabled = !s.twoFactorEnabled) else s
            }
            val log = createLog(state, "تغییر وضعیت ۲FA مدیر", "شناسه $staffId")
            state.copy(staff = updated, auditLogs = listOf(log) + state.auditLogs)
        }
    }

    private fun createLog(state: AdminUiState, title: String, detail: String): AdminAuditLog {
        dao?.let { d ->
            viewModelScope.launch {
                d.insertAdminLog(
                    AdminLogEntity(
                        actorName = state.activeAdminName,
                        roleName = state.activeRole.name,
                        actionTitle = title,
                        detail = detail
                    )
                )
            }
        }
        return AdminAuditLog(
            id = UUID.randomUUID().toString(),
            actorName = state.activeAdminName,
            role = state.activeRole,
            actionTitle = title,
            detail = detail,
            timeLabel = "اکنون"
        )
    }

    class Factory(private val dao: BaghlanDao) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AdminViewModel(dao) as T
        }
    }
}
