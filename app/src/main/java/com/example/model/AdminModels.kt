package com.example.model

import androidx.compose.ui.graphics.Color

enum class AdminSection(val titleFa: String) {
    DASHBOARD("داشبورد"),
    USERS("کاربران"),
    AGENTS("نمایندگان"),
    TRANSACTIONS("تراکنش‌ها و حواله‌ها"),
    DEPOSIT_SLIPS("فیش‌های واریزی"),
    WALLETS("کیف پول و موجودی‌ها"),
    PRODUCTS("خدمات دیجیتال (محصولات)"),
    BANNERS("مدیریت بنرها"),
    EXCHANGE_RATES("نرخ ارز"),
    REPORTS("گزارش‌ها و آمار"),
    SETTINGS("تنظیمات سیستم"),
    SUPPORT("پشتیبانی و تیکت‌ها"),
    ADMINS_ROLES("مدیران و نقش‌ها")
}

enum class AdminRole(val titleFa: String, val permissionsSummary: String) {
    SUPER_ADMIN("سوپر ادمین", "دسترسی کامل به تمام بخش‌ها، تنظیمات امنیتی و مدیریت نقش‌ها"),
    FINANCE("مالی", "مدیریت تراکنش‌ها، نرخ ارز، کیف پول‌ها، گزارش‌های مالی و تأیید حواله"),
    SUPPORT("پشتیبانی", "پاسخگویی به تیکت‌ها، مشاهده کاربران و ارسال پیام"),
    OPERATOR("اپراتور", "مدیریت محصولات دیجیتال، موجودی سیمکارت و پیگیری سفارشات")
}

enum class UserAccountStatus(val titleFa: String) {
    ACTIVE("فعال"),
    BLOCKED("مسدود"),
    PENDING("در انتظار تأیید")
}

enum class AgentLevel(val titleFa: String) {
    STANDARD("عادی"),
    GOLD("طلایی"),
    VIP("ویژه")
}

enum class AgentApprovalStatus(val titleFa: String) {
    APPROVED("تأیید شده"),
    PENDING("در انتظار بررسی"),
    REJECTED("رد شده")
}

enum class AdminTxStatus(val titleFa: String) {
    SUCCESS("موفق"),
    PENDING("در انتظار"),
    UNDER_REVIEW("در حال بررسی"),
    FAILED("ناموفق"),
    CANCELLED("لغو شده")
}

enum class TicketStatus(val titleFa: String) {
    OPEN("باز"),
    IN_PROGRESS("در حال پیگیری"),
    RESOLVED("بسته شده")
}

data class AdminAlertItem(
    val id: String,
    val title: String,
    val description: String,
    val severityHigh: Boolean,
    val timeLabel: String,
    val isRead: Boolean = false
)

data class AdminUserRecord(
    val id: String,
    val name: String,
    val phone: String,
    val country: Country,
    val wallets: Map<CurrencyCode, Double>,
    val txCount: Int,
    val status: UserAccountStatus,
    val registeredDate: String
) {
    val totalUsd: Double
        get() = wallets.entries.sumOf { (c, amt) -> c.convertTo(amt, CurrencyCode.USD) }
}

data class AdminSubAgentNode(
    val name: String,
    val city: String,
    val volumeUsd: Double,
    val active: Boolean
)

data class AdminAgentRecord(
    val id: String,
    val name: String,
    val phone: String,
    val city: String,
    val level: AgentLevel,
    val commissionPercent: Double,
    val earnedCommissionAfn: Double,
    val salesVolumeUsd: Double,
    val approvalStatus: AgentApprovalStatus,
    val subAgents: List<AdminSubAgentNode>
)

data class AdminTxLog(
    val time: String,
    val actor: String,
    val note: String
)

data class AdminTransactionRecord(
    val id: String,
    val refCode: String,
    val userName: String,
    val typeLabel: String,
    val currency: CurrencyCode,
    val amount: Double,
    val status: AdminTxStatus,
    val dateLabel: String,
    val note: String,
    val logs: List<AdminTxLog>
)

data class AdminProductRecord(
    val id: String,
    val name: String,
    val category: DigitalServiceCategory,
    val operatorName: String,
    val priceUsd: Double,
    val stockCount: Int,
    val autoStock: Boolean,
    val active: Boolean,
    val salesCount: Int
)

data class AdminExchangeRate(
    val currency: CurrencyCode,
    val ratePerUsd: Double,
    val marginPercent: Double,
    val apiAutoSync: Boolean,
    val lastUpdated: String
)

data class RateHistoryEntry(
    val id: String,
    val pair: String,
    val oldRate: String,
    val newRate: String,
    val actor: String,
    val timeLabel: String
)

data class AdminTicketMessage(
    val id: String,
    val sender: String,
    val isAdmin: Boolean,
    val text: String,
    val timeLabel: String
)

data class AdminTicket(
    val id: String,
    val userName: String,
    val userPhone: String,
    val subject: String,
    val status: TicketStatus,
    val updatedAt: String,
    val messages: List<AdminTicketMessage>
)

data class AdminStaffMember(
    val id: String,
    val name: String,
    val emailOrPhone: String,
    val role: AdminRole,
    val twoFactorEnabled: Boolean,
    val active: Boolean
)

data class AdminAuditLog(
    val id: String,
    val actorName: String,
    val role: AdminRole,
    val actionTitle: String,
    val detail: String,
    val timeLabel: String
)

data class AdminSystemSettings(
    val appName: String = "بغلان پی",
    val supportPhone: String = "+93 799 123 456",
    val iranGatewayKey: String = "IR-GATE-****-9421",
    val afghanistanGatewayKey: String = "AF-HESAB-****-3810",
    val turkeyGatewayKey: String = "TR-PAPARA-****-7712",
    val defaultTransferFeePercent: Double = 1.2,
    val defaultAgentCommissionPercent: Double = 3.0,
    val ipWhitelist: String = "185.120.44.10, 91.98.112.5",
    val enforceAdmin2FA: Boolean = true,
    val smsAlertsEnabled: Boolean = true
)

data class ChartDayPoint(
    val dayLabel: String,
    val volumeUsd: Float
)

data class CurrencyShareSlice(
    val currency: CurrencyCode,
    val percent: Float,
    val color: Color
)

object AdminSeedData {
    val weeklyVolume = listOf(
        ChartDayPoint("شنبه", 14200f),
        ChartDayPoint("یکشنبه", 18600f),
        ChartDayPoint("دوشنبه", 16900f),
        ChartDayPoint("سه‌شنبه", 23400f),
        ChartDayPoint("چهارشنبه", 21800f),
        ChartDayPoint("پنجشنبه", 28900f),
        ChartDayPoint("جمعه", 31500f)
    )

    val currencyShares = listOf(
        CurrencyShareSlice(CurrencyCode.AFN, 34f, Color(0xFF0B6E4F)),
        CurrencyShareSlice(CurrencyCode.IRT, 28f, Color(0xFF0284C7)),
        CurrencyShareSlice(CurrencyCode.USD, 18f, Color(0xFFD4AF37)),
        CurrencyShareSlice(CurrencyCode.TRY, 12f, Color(0xFFDC2626)),
        CurrencyShareSlice(CurrencyCode.USDT, 8f, Color(0xFF16A34A))
    )

    fun initialAlerts() = listOf(
        AdminAlertItem(
            id = "al1",
            title = "تراکنش با مبلغ بالا",
            description = "حواله ۹,۵۰۰ دلاری در مسیر ایران ← افغانستان در انتظار تأیید نهایی",
            severityHigh = true,
            timeLabel = "۵ دقیقه پیش"
        ),
        AdminAlertItem(
            id = "al2",
            title = "موجودی کم نمایندگی هرات",
            description = "موجودی افغانی نمایندگی هرات به کمتر از ۲۰,۰۰۰ افغانی رسیده است",
            severityHigh = true,
            timeLabel = "۱۸ دقیقه پیش"
        ),
        AdminAlertItem(
            id = "al3",
            title = "درخواست نمایندگی جدید",
            description = "صرافی نور مزار شریف مدارک ثبت‌نام نمایندگی را ارسال کرد",
            severityHigh = false,
            timeLabel = "۱ ساعت پیش"
        )
    )

    fun initialUsers() = listOf(
        AdminUserRecord(
            id = "u1",
            name = "احمد فهیم بغلانی",
            phone = "+93 799 123 456",
            country = Country.AFGHANISTAN,
            wallets = mapOf(
                CurrencyCode.AFN to 48500.0,
                CurrencyCode.IRT to 26500000.0,
                CurrencyCode.TRY to 8450.0,
                CurrencyCode.USD to 640.0,
                CurrencyCode.USDT to 320.0
            ),
            txCount = 42,
            status = UserAccountStatus.ACTIVE,
            registeredDate = "1403/08/12"
        ),
        AdminUserRecord(
            id = "u2",
            name = "مریم سادات حسینی",
            phone = "+98 912 650 3319",
            country = Country.IRAN,
            wallets = mapOf(
                CurrencyCode.AFN to 12000.0,
                CurrencyCode.IRT to 45000000.0,
                CurrencyCode.TRY to 1200.0,
                CurrencyCode.USD to 210.0,
                CurrencyCode.USDT to 150.0
            ),
            txCount = 19,
            status = UserAccountStatus.ACTIVE,
            registeredDate = "1403/08/25"
        ),
        AdminUserRecord(
            id = "u3",
            name = "فریدون کارگر",
            phone = "+90 535 219 8840",
            country = Country.TURKEY,
            wallets = mapOf(
                CurrencyCode.AFN to 3500.0,
                CurrencyCode.IRT to 5000000.0,
                CurrencyCode.TRY to 19200.0,
                CurrencyCode.USD to 480.0,
                CurrencyCode.USDT to 600.0
            ),
            txCount = 27,
            status = UserAccountStatus.ACTIVE,
            registeredDate = "1403/09/01"
        ),
        AdminUserRecord(
            id = "u4",
            name = "سمیر رحمانی",
            phone = "+93 700 998 112",
            country = Country.AFGHANISTAN,
            wallets = mapOf(
                CurrencyCode.AFN to 2100.0,
                CurrencyCode.IRT to 0.0,
                CurrencyCode.TRY to 0.0,
                CurrencyCode.USD to 45.0,
                CurrencyCode.USDT to 0.0
            ),
            txCount = 4,
            status = UserAccountStatus.PENDING,
            registeredDate = "1403/09/08"
        ),
        AdminUserRecord(
            id = "u5",
            name = "امید توسلی",
            phone = "+98 935 881 4020",
            country = Country.IRAN,
            wallets = mapOf(
                CurrencyCode.AFN to 0.0,
                CurrencyCode.IRT to 1200000.0,
                CurrencyCode.TRY to 0.0,
                CurrencyCode.USD to 0.0,
                CurrencyCode.USDT to 0.0
            ),
            txCount = 2,
            status = UserAccountStatus.BLOCKED,
            registeredDate = "1403/07/19"
        )
    )

    fun initialAgents() = listOf(
        AdminAgentRecord(
            id = "ag1",
            name = "صرافی برادران نوری (پلخمری)",
            phone = "+93 799 221 440",
            city = "پلخمری، بغلان",
            level = AgentLevel.VIP,
            commissionPercent = 3.5,
            earnedCommissionAfn = 64500.0,
            salesVolumeUsd = 28400.0,
            approvalStatus = AgentApprovalStatus.APPROVED,
            subAgents = listOf(
                AdminSubAgentNode("دفتر بغلان مرکزی", "بغلان", 11200.0, true),
                AdminSubAgentNode("نمایندگی دوشی", "بغلان", 6400.0, true)
            )
        ),
        AdminAgentRecord(
            id = "ag2",
            name = "نمایندگی امین شهرنو",
            phone = "+93 700 812 900",
            city = "کابل",
            level = AgentLevel.GOLD,
            commissionPercent = 3.0,
            earnedCommissionAfn = 41200.0,
            salesVolumeUsd = 19100.0,
            approvalStatus = AgentApprovalStatus.APPROVED,
            subAgents = listOf(
                AdminSubAgentNode("باجه دشت برچی", "کابل", 8200.0, true),
                AdminSubAgentNode("باجه خیرخانه", "کابل", 4900.0, true)
            )
        ),
        AdminAgentRecord(
            id = "ag3",
            name = "دفتر خدمات گلشهر",
            phone = "+98 915 442 8810",
            city = "مشهد، ایران",
            level = AgentLevel.GOLD,
            commissionPercent = 3.0,
            earnedCommissionAfn = 29800.0,
            salesVolumeUsd = 14300.0,
            approvalStatus = AgentApprovalStatus.APPROVED,
            subAgents = listOf(
                AdminSubAgentNode("نماینده طلاب", "مشهد", 5100.0, true)
            )
        ),
        AdminAgentRecord(
            id = "ag4",
            name = "صرافی نور مزار شریف",
            phone = "+93 788 552 090",
            city = "مزار شریف",
            level = AgentLevel.STANDARD,
            commissionPercent = 2.5,
            earnedCommissionAfn = 0.0,
            salesVolumeUsd = 0.0,
            approvalStatus = AgentApprovalStatus.PENDING,
            subAgents = emptyList()
        )
    )

    fun initialTransactions() = listOf(
        AdminTransactionRecord(
            id = "tx1",
            refCode = "TRF-849201",
            userName = "مریم سادات حسینی",
            typeLabel = "حواله ایران ← افغانستان",
            currency = CurrencyCode.AFN,
            amount = 45000.0,
            status = AdminTxStatus.PENDING,
            dateLabel = "۱۴۰۳/۰۹/۰۹ • ۱۵:۲۰",
            note = "در انتظار تأیید تحویل در کابل",
            logs = listOf(
                AdminTxLog("۱۵:۲۰", "سیستم", "ثبت سفارش حواله از کیف پول تومان"),
                AdminTxLog("۱۵:۲۱", "سیستم", "ارسال اعلان به نمایندگی شهرنو کابل")
            )
        ),
        AdminTransactionRecord(
            id = "tx2",
            refCode = "TRF-849190",
            userName = "احمد فهیم بغلانی",
            typeLabel = "حواله ایران ← افغانستان",
            currency = CurrencyCode.USD,
            amount = 9500.0,
            status = AdminTxStatus.UNDER_REVIEW,
            dateLabel = "۱۴۰۳/۰۹/۰۹ • ۱۴:۴۵",
            note = "مبلغ بالا — نیاز به بررسی مالی",
            logs = listOf(
                AdminTxLog("۱۴:۴۵", "سیستم", "هشدار مبلغ بالای ۵,۰۰۰ دلار ثبت شد")
            )
        ),
        AdminTransactionRecord(
            id = "tx3",
            refCode = "SRV-551204",
            userName = "فریدون کارگر",
            typeLabel = "۶۶۰ UC پابجی",
            currency = CurrencyCode.TRY,
            amount = 338.0,
            status = AdminTxStatus.SUCCESS,
            dateLabel = "۱۴۰۳/۰۹/۰۹ • ۱۳:۱۰",
            note = "فعالسازی خودکار موفق",
            logs = listOf(
                AdminTxLog("۱۳:۱۰", "سیستم", "تحویل فوری به Player ID انجام شد")
            )
        ),
        AdminTransactionRecord(
            id = "tx4",
            refCode = "SRV-551188",
            userName = "سمیر رحمانی",
            typeLabel = "بسته ۱۵ گیگ روشن",
            currency = CurrencyCode.AFN,
            amount = 430.0,
            status = AdminTxStatus.FAILED,
            dateLabel = "۱۴۰۳/۰۹/۰۹ • ۱۱:۳۰",
            note = "شماره مقصد خاموش / خارج از شبکه",
            logs = listOf(
                AdminTxLog("۱۱:۳۰", "اپراتور روشن", "خطای شماره نامعتبر — مبلغ به کیف پول برگشت")
            )
        ),
        AdminTransactionRecord(
            id = "tx5",
            refCode = "TRF-849055",
            userName = "احمد فهیم بغلانی",
            typeLabel = "حواله ترکیه ← افغانستان",
            currency = CurrencyCode.AFN,
            amount = 22000.0,
            status = AdminTxStatus.SUCCESS,
            dateLabel = "۱۴۰۳/۰۹/۰۸ • ۱۹:۰۰",
            note = "تحویل حضوری در پلخمری بغلان",
            logs = listOf(
                AdminTxLog("۱۹:۰۰", "سیستم", "ثبت حواله"),
                AdminTxLog("۱۹:۱۸", "صرافی نوری", "تحویل مشتری و ثبت کد پیگیری")
            )
        )
    )

    fun initialProducts() = SampleCatalog.digitalProducts.mapIndexed { index, p ->
        AdminProductRecord(
            id = p.id,
            name = p.titleFa,
            category = p.category,
            operatorName = p.operatorName,
            priceUsd = p.priceUsd,
            stockCount = if (index % 3 == 0) 25 else 140,
            autoStock = index % 2 == 0,
            active = true,
            salesCount = 38 + index * 11
        )
    }

    fun initialRates() = listOf(
        AdminExchangeRate(CurrencyCode.AFN, 69.50, 1.2, true, "۲ دقیقه پیش"),
        AdminExchangeRate(CurrencyCode.IRT, 64200.0, 1.5, true, "۲ دقیقه پیش"),
        AdminExchangeRate(CurrencyCode.TRY, 34.40, 1.1, true, "۵ دقیقه پیش"),
        AdminExchangeRate(CurrencyCode.USD, 1.0, 0.5, true, "لحظه‌ای"),
        AdminExchangeRate(CurrencyCode.USDT, 1.0, 0.4, false, "۱۰ دقیقه پیش")
    )

    fun initialRateHistory() = listOf(
        RateHistoryEntry("rh1", "USD / IRT", "63,900", "64,200", "API لحظه‌ای", "امروز ۱۴:۰۰"),
        RateHistoryEntry("rh2", "USD / AFN", "69.20", "69.50", "مدیر مالی", "امروز ۱۰:۳۰"),
        RateHistoryEntry("rh3", "USD / TRY", "34.48", "34.40", "API لحظه‌ای", "دیروز ۲۱:۱۵")
    )

    fun initialTickets() = listOf(
        AdminTicket(
            id = "tk1",
            userName = "مریم سادات حسینی",
            userPhone = "+98 912 650 3319",
            subject = "پیگیری حواله کابل TRF-849201",
            status = TicketStatus.OPEN,
            updatedAt = "۱۰ دقیقه پیش",
            messages = listOf(
                AdminTicketMessage("tm1", "مریم سادات حسینی", false, "سلام، حواله من به کابل کی تحویل داده می‌شود؟", "۱۵:۲۵")
            )
        ),
        AdminTicket(
            id = "tk2",
            userName = "فریدون کارگر",
            userPhone = "+90 535 219 8840",
            subject = "ارتقاء حساب به سطح طلایی",
            status = TicketStatus.IN_PROGRESS,
            updatedAt = "۱ ساعت پیش",
            messages = listOf(
                AdminTicketMessage("tm2", "فریدون کارگر", false, "لطفاً شرایط دریافت پنل طلایی را بفرمایید.", "۱۴:۱۰"),
                AdminTicketMessage("tm3", "پشتیبانی", true, "در حال بررسی سوابق تراکنش‌های شما هستیم.", "۱۴:۲۲")
            )
        )
    )

    fun initialStaff() = listOf(
        AdminStaffMember("st1", "نصرت مقیمی", "admin@baghlanpay.app", AdminRole.SUPER_ADMIN, true, true),
        AdminStaffMember("st2", "حسیب‌الله نوری", "finance@baghlanpay.app", AdminRole.FINANCE, true, true),
        AdminStaffMember("st3", "زهرا اکبری", "support@baghlanpay.app", AdminRole.SUPPORT, true, true),
        AdminStaffMember("st4", "احمد شاه کریمی", "ops@baghlanpay.app", AdminRole.OPERATOR, false, true)
    )

    fun initialAuditLogs() = listOf(
        AdminAuditLog("log1", "نصرت مقیمی", AdminRole.SUPER_ADMIN, "ورود امن ۲FA", "ورود موفق از IP مجاز 185.120.44.10", "امروز ۱۵:۰۰"),
        AdminAuditLog("log2", "حسیب‌الله نوری", AdminRole.FINANCE, "به‌روزرسانی نرخ افغانی", "نرخ USD/AFN به 69.50 تنظیم شد", "امروز ۱۰:۳۰"),
        AdminAuditLog("log3", "زهرا اکبری", AdminRole.SUPPORT, "پاسخ به تیکت tk2", "ارسال پاسخ به فریدون کارگر", "امروز ۱۴:۲۲")
    )
}
