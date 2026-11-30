package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class CurrencyCode(
    val code: String,
    val symbol: String,
    val flagEmoji: String,
    val usdRate: Double, // 1 USD = usdRate units of this currency
    val accentColor: Color
) {
    AFN("AFN", "؋", "🇦🇫", 69.50, Color(0xFF0B6E4F)),
    IRT("IRT", "تومان", "🇮🇷", 64200.0, Color(0xFF0284C7)),
    TRY("TRY", "₺", "🇹🇷", 34.40, Color(0xFFDC2626)),
    USD("USD", "$", "🇺🇸", 1.0, Color(0xFFD4AF37)),
    USDT("USDT", "₮", "💎", 1.0, Color(0xFF16A34A));

    fun localizedName(language: AppLanguage): String = when (this) {
        AFN -> when (language) {
            AppLanguage.TURKISH -> "Afgani"
            AppLanguage.ENGLISH -> "Afghani"
            else -> "افغانی"
        }
        IRT -> when (language) {
            AppLanguage.TURKISH -> "Tümen"
            AppLanguage.ENGLISH -> "Toman"
            else -> "تومان"
        }
        TRY -> when (language) {
            AppLanguage.TURKISH -> "Türk Lirası"
            AppLanguage.ENGLISH -> "Turkish Lira"
            else -> "لیر ترکیه"
        }
        USD -> when (language) {
            AppLanguage.TURKISH -> "ABD Doları"
            AppLanguage.ENGLISH -> "US Dollar"
            else -> "دلار آمریکا"
        }
        USDT -> when (language) {
            AppLanguage.TURKISH -> "Tether (USDT)"
            AppLanguage.ENGLISH -> "Tether (USDT)"
            else -> "تتر (USDT)"
        }
    }

    fun convertTo(amount: Double, target: CurrencyCode): Double {
        if (this == target) return amount
        val inUsd = amount / this.usdRate
        return inUsd * target.usdRate
    }

    fun exchangeRateTo(target: CurrencyCode): Double {
        return target.usdRate / this.usdRate
    }

    fun formatAmount(amount: Double, includeSymbol: Boolean = true): String {
        val pattern = when (this) {
            IRT, AFN -> "#,##0"
            TRY -> "#,##0.##"
            USD, USDT -> "#,##0.00"
        }
        val df = DecimalFormat(pattern, DecimalFormatSymbols(Locale.US))
        val formatted = df.format(amount)
        return if (includeSymbol) "$formatted $symbol" else formatted
    }

    companion object {
        fun fromCode(code: String): CurrencyCode =
            entries.firstOrNull { it.code == code } ?: AFN
    }
}

enum class AccountTier(val feeRate: Double) {
    STANDARD(0.012), // 1.2%
    AGENT(0.005),    // 0.5% + 3% commission
    GOLD(0.008);     // 0.8%

    fun label(strings: AppStrings): String = when (this) {
        STANDARD -> strings.tierStandard
        AGENT -> strings.tierAgent
        GOLD -> strings.tierGold
    }
}

enum class Country(
    val flag: String,
    val isoCode: String,
    val dialCode: String,
    val defaultCurrency: CurrencyCode,
    val cities: List<String>
) {
    AFGHANISTAN(
        flag = "🇦🇫",
        isoCode = "AF",
        dialCode = "+93",
        defaultCurrency = CurrencyCode.AFN,
        cities = listOf("کابل", "پلخمری (بغلان)", "مزار شریف", "هرات", "قندهار")
    ),
    IRAN(
        flag = "🇮🇷",
        isoCode = "IR",
        dialCode = "+98",
        defaultCurrency = CurrencyCode.IRT,
        cities = listOf("تهران", "مشهد", "اصفهان", "شیراز", "قم")
    ),
    TURKEY(
        flag = "🇹🇷",
        isoCode = "TR",
        dialCode = "+90",
        defaultCurrency = CurrencyCode.TRY,
        cities = listOf("استانبول", "آنکارا", "ازمیر", "آنتالیا")
    );

    fun shortName(language: AppLanguage): String = when (this) {
        AFGHANISTAN -> when (language) {
            AppLanguage.TURKISH -> "Afganistan"
            AppLanguage.ENGLISH -> "Afghanistan"
            else -> "افغانستان"
        }
        IRAN -> when (language) {
            AppLanguage.TURKISH -> "İran"
            AppLanguage.ENGLISH -> "Iran"
            else -> "ایران"
        }
        TURKEY -> when (language) {
            AppLanguage.TURKISH -> "Türkiye"
            AppLanguage.ENGLISH -> "Turkey"
            else -> "ترکیه"
        }
    }

    fun label(language: AppLanguage): String = when (this) {
        AFGHANISTAN -> when (language) {
            AppLanguage.TURKISH -> "Afganistan (Kabil / Baglan)"
            AppLanguage.ENGLISH -> "Afghanistan (Kabul / Baghlan)"
            AppLanguage.PASHTO -> "افغانستان (کابل / بغلان)"
            else -> "افغانستان (کابل / پلخمری بغلان)"
        }
        IRAN -> when (language) {
            AppLanguage.TURKISH -> "İran (Tahran / Meşhed)"
            AppLanguage.ENGLISH -> "Iran (Tehran / Mashhad)"
            AppLanguage.PASHTO -> "ایران (تهران / مشهد)"
            else -> "ایران (تهران / مشهد)"
        }
        TURKEY -> when (language) {
            AppLanguage.TURKISH -> "Türkiye (İstanbul / Ankara)"
            AppLanguage.ENGLISH -> "Turkey (Istanbul / Ankara)"
            else -> "ترکیه (استانبول / آنکارا)"
        }
    }
}

enum class PaymentMethod {
    WALLET,
    BANK_GATEWAY,
    DEPOSIT_SLIP
}

enum class DepositSlipPurpose(val titleFa: String, val supportsOrderCode: Boolean) {
    WALLET_TOPUP("شارژ کیف پول", false),
    REMITTANCE_PAYMENT("پرداخت حواله", true),
    DIGITAL_SERVICE("خرید خدمات دیجیتال", true),
    OTHER("سایر", true)
}

enum class DepositSlipStatus(val titleFa: String) {
    PENDING("در انتظار بررسی"),
    APPROVED("تأیید شده"),
    REJECTED("رد شده")
}

data class CompanyBankAccount(
    val id: String,
    val currency: CurrencyCode,
    val bankName: String,
    val maskedNumber: String,
    val fullAccountOrIban: String,
    val holderName: String,
    val active: Boolean = true
) {
    val dropdownLabel: String get() = "$bankName - $maskedNumber"
}

fun normalizeNumericInput(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
        when (ch) {
            in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
            in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
            '٫', ',' -> if (ch == '٫') sb.append('.') // ignore grouping comma
            else -> if (ch.isDigit() || ch == '.') sb.append(ch)
        }
    }
    return sb.toString()
}

enum class TransactionType {
    TRANSFER,
    DEPOSIT,
    WITHDRAW,
    EXCHANGE,
    SERVICE_TOPUP,
    SERVICE_INTERNET,
    SERVICE_DIAMOND,
    SERVICE_UC,
    SERVICE_TURKEY_CARD,
    COMMISSION
}

enum class TransactionStatus {
    COMPLETED,
    PROCESSING,
    FAILED;

    fun label(strings: AppStrings): String = when (this) {
        COMPLETED -> strings.statusCompleted
        PROCESSING -> strings.statusProcessing
        FAILED -> strings.statusFailed
    }
}

enum class DigitalServiceCategory {
    ALL,
    AF_INTERNET,
    SIM_TOPUP,
    DIAMONDS,
    PUBG_UC,
    TURKEY_CREDIT;

    fun label(strings: AppStrings): String = when (this) {
        ALL -> strings.catAll
        AF_INTERNET -> strings.catAfInternet
        SIM_TOPUP -> strings.catSimTopup
        DIAMONDS -> strings.catDiamonds
        PUBG_UC -> strings.catPubgUc
        TURKEY_CREDIT -> strings.catTurkeyCredit
    }
}

data class DigitalProduct(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
    val category: DigitalServiceCategory,
    val operatorName: String,
    val priceUsd: Double,
    val badgeColor: Color
) {
    fun localizedTitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH || language == AppLanguage.TURKISH) titleEn else titleFa

    fun localizedSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH || language == AppLanguage.TURKISH) subtitleEn else subtitleFa
}

data class ContactOrAgent(
    val id: String,
    val name: String,
    val phone: String,
    val city: String,
    val country: Country,
    val isAgent: Boolean
)

data class ExchangeRateTickerItem(
    val pairLabel: String,
    val rateText: String,
    val changePercent: String,
    val isPositive: Boolean
)

data class SupportMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val timeLabel: String
)

object SampleCatalog {
    val tickerItems = listOf(
        ExchangeRateTickerItem("USD / AFN", "69.50 ؋", "+0.4%", true),
        ExchangeRateTickerItem("USD / IRT", "64,200 T", "+0.8%", true),
        ExchangeRateTickerItem("USD / TRY", "34.40 ₺", "-0.2%", false),
        ExchangeRateTickerItem("AFN / IRT", "924 T", "+0.3%", true),
        ExchangeRateTickerItem("USDT / USD", "1.00 $", "0.0%", true),
        ExchangeRateTickerItem("TRY / AFN", "2.02 ؋", "+0.1%", true)
    )

    val contactsAndAgents = listOf(
        ContactOrAgent("ag1", "نمایندگی مرکزی پلخمری (بغلان)", "+93 799 440 210", "بغلان", Country.AFGHANISTAN, true),
        ContactOrAgent("ag2", "صرافی امین شهرنو", "+93 700 812 900", "کابل", Country.AFGHANISTAN, true),
        ContactOrAgent("ag3", "نمایندگی گلشهر مشهد", "+98 915 442 8810", "مشهد", Country.IRAN, true),
        ContactOrAgent("ag4", "دفتر آکسارای استانبول", "+90 538 771 2040", "استانبول", Country.TURKEY, true),
        ContactOrAgent("ct1", "احمد شاه کریمی", "+93 788 120 554", "مزار شریف", Country.AFGHANISTAN, false),
        ContactOrAgent("ct2", "مریم سادات", "+98 912 650 3319", "تهران", Country.IRAN, false),
        ContactOrAgent("ct3", "فریدون بغلانی", "+90 535 219 8840", "آنکارا", Country.TURKEY, false)
    )

    val digitalProducts = listOf(
        DigitalProduct(
            id = "roshan_15gb",
            titleFa = "بسته اینترنت ۱۵ گیگابایت ماهانه روشن",
            titleEn = "Roshan 15GB Monthly Data",
            subtitleFa = "اعتبار ۳۰ روزه • فعالسازی خودکار",
            subtitleEn = "30 Days • Instant Activation",
            category = DigitalServiceCategory.AF_INTERNET,
            operatorName = "روشن (Roshan)",
            priceUsd = 6.20,
            badgeColor = Color(0xFFDC2626)
        ),
        DigitalProduct(
            id = "etisalat_10gb",
            titleFa = "بسته اینترنت ۱۰ گیگابایت اتصالات",
            titleEn = "Etisalat 10GB 4G Bundle",
            subtitleFa = "اعتبار ۳۰ روزه • پرسرعت 4G",
            subtitleEn = "30 Days • High Speed 4G",
            category = DigitalServiceCategory.AF_INTERNET,
            operatorName = "اتصالات (Etisalat)",
            priceUsd = 4.90,
            badgeColor = Color(0xFF16A34A)
        ),
        DigitalProduct(
            id = "awcc_20gb",
            titleFa = "بسته اینترنت ۲۰ گیگابایت افغان بیسیم",
            titleEn = "AWCC 20GB Super Data",
            subtitleFa = "اعتبار ۳۰ روزه • شبانه و روزانه",
            subtitleEn = "30 Days • All-Day Data",
            category = DigitalServiceCategory.AF_INTERNET,
            operatorName = "افغان بیسیم (AWCC)",
            priceUsd = 7.80,
            badgeColor = Color(0xFF0284C7)
        ),
        DigitalProduct(
            id = "mtn_8gb",
            titleFa = "بسته اینترنت ۸ گیگابایت ام‌تی‌ان",
            titleEn = "MTN 8GB Monthly Pack",
            subtitleFa = "اعتبار ۳۰ روزه • سرتاسر افغانستان",
            subtitleEn = "30 Days • Nationwide",
            category = DigitalServiceCategory.AF_INTERNET,
            operatorName = "ام‌تی‌ان (MTN)",
            priceUsd = 3.90,
            badgeColor = Color(0xFFD97706)
        ),
        DigitalProduct(
            id = "topup_af_500",
            titleFa = "شارژ مستقیم ۵۰۰ افغانی سیمکارت",
            titleEn = "500 AFN Direct Top-up",
            subtitleFa = "روشن، اتصالات، افغان بیسیم، سلام",
            subtitleEn = "Roshan, Etisalat, AWCC, Salaam",
            category = DigitalServiceCategory.SIM_TOPUP,
            operatorName = "روشن (Roshan)",
            priceUsd = 7.35,
            badgeColor = Color(0xFF0B6E4F)
        ),
        DigitalProduct(
            id = "topup_ir_200",
            titleFa = "شارژ ۲۰۰ هزار تومانی ایرانسل / همراه اول",
            titleEn = "200K Toman Irancell / MCI Top-up",
            subtitleFa = "واریز مستقیم به سیمکارت ایران",
            subtitleEn = "Direct Iran SIM Recharge",
            category = DigitalServiceCategory.SIM_TOPUP,
            operatorName = "ایرانسل / همراه اول",
            priceUsd = 3.20,
            badgeColor = Color(0xFFF59E0B)
        ),
        DigitalProduct(
            id = "topup_tr_250",
            titleFa = "شارژ ۲۵۰ لیر ترکسل / ودافون",
            titleEn = "250 TRY Turkcell / Vodafone",
            subtitleFa = "شارژ آنی خط ترکیه",
            subtitleEn = "Instant Turkey Line Top-up",
            category = DigitalServiceCategory.SIM_TOPUP,
            operatorName = "ترکسل (Turkcell)",
            priceUsd = 7.50,
            badgeColor = Color(0xFF2563EB)
        ),
        DigitalProduct(
            id = "imo_500",
            titleFa = "۵۰۰ الماس ایمو (Imo Diamonds)",
            titleEn = "500 Imo Diamonds",
            subtitleFa = "شارژ با آیدی اکانت • زیر ۱ دقیقه",
            subtitleEn = "ID Top-up • Under 1 min",
            category = DigitalServiceCategory.DIAMONDS,
            operatorName = "ایمو (Imo)",
            priceUsd = 7.90,
            badgeColor = Color(0xFF0EA5E9)
        ),
        DigitalProduct(
            id = "likee_450",
            titleFa = "۴۵۰ الماس لایکی (Likee Diamonds)",
            titleEn = "450 Likee Diamonds",
            subtitleFa = "تحویل فوری با Likee ID",
            subtitleEn = "Instant via Likee ID",
            category = DigitalServiceCategory.DIAMONDS,
            operatorName = "لایکی (Likee)",
            priceUsd = 8.40,
            badgeColor = Color(0xFFEC4899)
        ),
        DigitalProduct(
            id = "bigo_500",
            titleFa = "۵۰۰ الماس بیگو لایو (Bigo Live)",
            titleEn = "500 Bigo Live Diamonds",
            subtitleFa = "واریز مستقیم به اکانت بیگو",
            subtitleEn = "Direct Bigo Account Credit",
            category = DigitalServiceCategory.DIAMONDS,
            operatorName = "بیگو (Bigo)",
            priceUsd = 10.50,
            badgeColor = Color(0xFF7C3AED)
        ),
        DigitalProduct(
            id = "pubg_325",
            titleFa = "۳۲۵ UC پابجی موبایل (جهانی)",
            titleEn = "325 PUBG Mobile UC (Global)",
            subtitleFa = "تحویل آنی فقط با Player ID",
            subtitleEn = "Instant via Player ID",
            category = DigitalServiceCategory.PUBG_UC,
            operatorName = "پابجی (PUBG)",
            priceUsd = 4.99,
            badgeColor = Color(0xFFB45309)
        ),
        DigitalProduct(
            id = "pubg_660",
            titleFa = "۶۶۰ UC پابجی موبایل + رویال پس",
            titleEn = "660 PUBG Mobile UC",
            subtitleFa = "فعالسازی خودکار در لحظه",
            subtitleEn = "Auto Instant Activation",
            category = DigitalServiceCategory.PUBG_UC,
            operatorName = "پابجی (PUBG)",
            priceUsd = 9.80,
            badgeColor = Color(0xFFD4AF37)
        ),
        DigitalProduct(
            id = "tr_papara_500",
            titleFa = "شارژ پاپارا / کردیت کارت ۵۰۰ لیر ترکیه",
            titleEn = "500 TRY Papara / Turkey Credit",
            subtitleFa = "مناسب خرید اینترنتی و اشتراک ترکیه",
            subtitleEn = "Turkey Virtual Card Top-up",
            category = DigitalServiceCategory.TURKEY_CREDIT,
            operatorName = "کردیت ترکیه (TRY)",
            priceUsd = 15.20,
            badgeColor = Color(0xFF111827)
        ),
        DigitalProduct(
            id = "tr_itunes_250",
            titleFa = "گیفت کارت و اعتبار ۲۵۰ لیر ترکیه",
            titleEn = "250 TRY Turkey Gift & Credit",
            subtitleFa = "ارسال آنی کد و شارژ اعتبار",
            subtitleEn = "Instant Code & Credit Delivery",
            category = DigitalServiceCategory.TURKEY_CREDIT,
            operatorName = "کردیت ترکیه (TRY)",
            priceUsd = 7.75,
            badgeColor = Color(0xFF0F766E)
        )
    )

    val companyBankAccounts = listOf(
        // Iran Toman (IRT)
        CompanyBankAccount(
            id = "acc_irt_mellat",
            currency = CurrencyCode.IRT,
            bankName = "بانک ملت",
            maskedNumber = "۶۰۳۷****۴۵۶۷",
            fullAccountOrIban = "IR42 0120 0000 0010 9876 4567",
            holderName = "شرکت صرافی بغلان پی"
        ),
        CompanyBankAccount(
            id = "acc_irt_melli",
            currency = CurrencyCode.IRT,
            bankName = "بانک ملی",
            maskedNumber = "۶۰۳۷****۸۸۱۲",
            fullAccountOrIban = "IR18 0170 0000 0021 4410 8812",
            holderName = "شرکت صرافی بغلان پی"
        ),
        CompanyBankAccount(
            id = "acc_irt_saman",
            currency = CurrencyCode.IRT,
            bankName = "بانک سامان",
            maskedNumber = "۶۲۱۹****۳۰۹۴",
            fullAccountOrIban = "IR65 0560 0000 0088 1200 3094",
            holderName = "صرافی بغلان پی (تهران)"
        ),
        // Afghanistan Afghani (AFN)
        CompanyBankAccount(
            id = "acc_afn_azizi",
            currency = CurrencyCode.AFN,
            bankName = "عزیزی بانک (کابل)",
            maskedNumber = "۰۰۴۱****۷۸۲۰",
            fullAccountOrIban = "0041-1029-4410-7820",
            holderName = "بغلان پی خدمات مالی"
        ),
        CompanyBankAccount(
            id = "acc_afn_aib",
            currency = CurrencyCode.AFN,
            bankName = "افغانستان انترنشنل بانک (AIB)",
            maskedNumber = "۰۰۹۸****۳۳۱۰",
            fullAccountOrIban = "0098-3301-8820-3310",
            holderName = "Baghlan Pay Remittance Ltd"
        ),
        CompanyBankAccount(
            id = "acc_afn_puli",
            currency = CurrencyCode.AFN,
            bankName = "صرافی مرکزی پلخمری (بغلان)",
            maskedNumber = "باجه ۰۱",
            fullAccountOrIban = "تحویل نقدی / حواله داخلی پلخمری",
            holderName = "نمایندگی مرکزی بغلان"
        ),
        // Turkey Lira (TRY)
        CompanyBankAccount(
            id = "acc_try_ziraat",
            currency = CurrencyCode.TRY,
            bankName = "Ziraat Bankası",
            maskedNumber = "TR44****8910",
            fullAccountOrIban = "TR44 0001 0019 8840 1200 8910",
            holderName = "Baghlan Pay Döviz A.Ş."
        ),
        CompanyBankAccount(
            id = "acc_try_papara",
            currency = CurrencyCode.TRY,
            bankName = "İş Bankası / Papara",
            maskedNumber = "TR72****5402",
            fullAccountOrIban = "TR72 0006 4000 0014 2201 5402",
            holderName = "Baghlan Pay TR"
        ),
        // US Dollar (USD)
        CompanyBankAccount(
            id = "acc_usd_aib",
            currency = CurrencyCode.USD,
            bankName = "AIB USD (کابل)",
            maskedNumber = "۰۰۹۸****۹۱۲۴",
            fullAccountOrIban = "0098-8840-2219-9124",
            holderName = "Baghlan Pay USD Settlement"
        ),
        CompanyBankAccount(
            id = "acc_usd_ziraat",
            currency = CurrencyCode.USD,
            bankName = "Ziraat USD (استانبول)",
            maskedNumber = "TR90****۴۴۱۸",
            fullAccountOrIban = "TR90 0001 0019 8840 5500 4418",
            holderName = "Baghlan Pay Global USD"
        ),
        // Tether (USDT)
        CompanyBankAccount(
            id = "acc_usdt_trc20",
            currency = CurrencyCode.USDT,
            bankName = "شبکه تتر (TRC20)",
            maskedNumber = "TQn9****8xLp",
            fullAccountOrIban = "TQn9Y2khEsLJW1ChVWFMSMeRDow5KcbLSE8xLp",
            holderName = "Baghlan Pay Treasury TRC20"
        ),
        CompanyBankAccount(
            id = "acc_usdt_bep20",
            currency = CurrencyCode.USDT,
            bankName = "شبکه تتر (BEP20)",
            maskedNumber = "0x7A****91cF",
            fullAccountOrIban = "0x7A901fC8824eB110a9D4412c91cF",
            holderName = "Baghlan Pay Treasury BEP20"
        )
    )

    fun accountsForCurrency(currency: CurrencyCode): List<CompanyBankAccount> =
        companyBankAccounts.filter { it.currency == currency && it.active }
}
