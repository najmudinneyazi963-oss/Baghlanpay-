package com.example.model

import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

enum class AutoPaymentMethod(val titleFa: String) {
    WALLET("کیف پول بغلان پی"),
    GATEWAY("درگاه بانکی مستقیم")
}

enum class AutoOrderStatus(val titleFa: String) {
    QUEUED("در صف پردازش"),
    CONNECTING_API("اتصال به API تأمین‌کننده"),
    RETRYING("تلاش مجدد خودکار"),
    ACTIVATED("فعال شد"),
    QUEUED_RETRY("در صف انتظار (در حال پیگیری)"),
    FAILED("ناموفق")
}

enum class SupplierApiMode(val titleFa: String, val subtitleFa: String) {
    ONLINE("متصل و پایدار", "پاسخ فوری و فعال‌سازی خودکار"),
    RETRY_THEN_SUCCESS("ناپایدار (تلاش مجدد خودکار)", "خطای موقت در تلاش اول و فعال‌سازی در تلاش مجدد"),
    OFFLINE("قطع موقت تأمین‌کننده", "ثبت در صف انتظار + هشدار فوری به ادمین")
}

enum class SupplierChannel(val titleFa: String, val estimatedEtaFa: String) {
    AFGHANISTAN_OPERATOR_API("API اپراتورهای افغانستان (روشن / اتصالات / AWCC / MTN)", "چند ثانیه تا ۲ دقیقه"),
    DIRECT_TOPUP_API("API شارژ مستقیم سیمکارت", "فوری"),
    DIGITAL_VAULT_API("API تأمین‌کننده دیجیتال (پابجی / الماس ایمو)", "فوری تا ۳۰ ثانیه"),
    TURKEY_CREDIT_API("API ترکتلکام / پاپارا ترکیه", "فوری"),
    INTERNAL_WALLET_SWITCH("سوئیچ داخلی کیف پول", "فوری")
}

fun supplierChannelFor(product: DigitalProduct): SupplierChannel = when (product.category) {
    DigitalServiceCategory.AF_INTERNET -> SupplierChannel.AFGHANISTAN_OPERATOR_API
    DigitalServiceCategory.SIM_TOPUP -> SupplierChannel.DIRECT_TOPUP_API
    DigitalServiceCategory.DIAMONDS,
    DigitalServiceCategory.PUBG_UC -> SupplierChannel.DIGITAL_VAULT_API
    DigitalServiceCategory.TURKEY_CREDIT -> SupplierChannel.TURKEY_CREDIT_API
    DigitalServiceCategory.ALL -> SupplierChannel.INTERNAL_WALLET_SWITCH
}

sealed interface RecipientValidationResult {
    data class Valid(val normalizedRecipient: String) : RecipientValidationResult
    data class Invalid(val errorFa: String) : RecipientValidationResult
}

object RecipientValidator {

    fun hintFor(product: DigitalProduct): String = when (product.category) {
        DigitalServiceCategory.AF_INTERNET -> "شماره موبایل افغانستان (مثال: 0799123456)"
        DigitalServiceCategory.SIM_TOPUP -> when {
            product.operatorName.contains("ایرانسل") || product.operatorName.contains("همراه") ->
                "شماره موبایل ایران (مثال: 09121234567)"
            product.operatorName.contains("ترکسل") ->
                "شماره موبایل ترکیه (مثال: 05351234567)"
            else -> "شماره موبایل افغانستان (مثال: 0799123456)"
        }
        DigitalServiceCategory.PUBG_UC -> "Player ID عددی پابجی (مثال: 5184920312)"
        DigitalServiceCategory.DIAMONDS -> "آیدی یا شماره اکانت (مثال: 88421095)"
        DigitalServiceCategory.TURKEY_CREDIT -> "شماره حساب / ایمیل پاپارا یا کردیت ترکیه"
        DigitalServiceCategory.ALL -> "شماره موبایل یا شناسه گیرنده"
    }

    fun validate(product: DigitalProduct, rawTarget: String): RecipientValidationResult {
        val trimmed = rawTarget.trim()
        if (trimmed.isEmpty()) {
            return RecipientValidationResult.Invalid("لطفاً شماره موبایل یا شناسه گیرنده را وارد کنید")
        }

        val normalizedDigits = normalizeNumericInput(trimmed).filter { it.isDigit() }

        return when (product.category) {
            DigitalServiceCategory.AF_INTERNET -> validateAfghanPhone(normalizedDigits)
            DigitalServiceCategory.SIM_TOPUP -> when {
                product.operatorName.contains("ایرانسل") || product.operatorName.contains("همراه") ->
                    validateIranPhone(normalizedDigits)
                product.operatorName.contains("ترکسل") ->
                    validateTurkeyPhone(normalizedDigits)
                else -> validateAfghanPhone(normalizedDigits)
            }
            DigitalServiceCategory.PUBG_UC -> {
                if (normalizedDigits.length in 6..15) {
                    RecipientValidationResult.Valid(normalizedDigits)
                } else {
                    RecipientValidationResult.Invalid("Player ID پابجی باید ۶ تا ۱۵ رقم عددی معتبر باشد")
                }
            }
            DigitalServiceCategory.DIAMONDS -> {
                if (trimmed.length >= 5) {
                    RecipientValidationResult.Valid(trimmed)
                } else {
                    RecipientValidationResult.Invalid("آیدی اکانت باید حداقل ۵ کاراکتر معتبر باشد")
                }
            }
            DigitalServiceCategory.TURKEY_CREDIT -> {
                if (trimmed.length >= 5) {
                    RecipientValidationResult.Valid(trimmed)
                } else {
                    RecipientValidationResult.Invalid("شناسه یا ایمیل حساب ترکیه نامعتبر است")
                }
            }
            DigitalServiceCategory.ALL -> RecipientValidationResult.Valid(trimmed)
        }
    }

    private fun validateAfghanPhone(digits: String): RecipientValidationResult {
        val local = when {
            digits.startsWith("93") && digits.length == 11 -> "0" + digits.drop(2)
            digits.startsWith("7") && digits.length == 9 -> "0$digits"
            else -> digits
        }
        return if (local.length == 10 && local.startsWith("07")) {
            RecipientValidationResult.Valid(local)
        } else {
            RecipientValidationResult.Invalid("شماره گیرنده افغانستان نامعتبر است (مثال: 0799123456)")
        }
    }

    private fun validateIranPhone(digits: String): RecipientValidationResult {
        val local = when {
            digits.startsWith("98") && digits.length == 12 -> "0" + digits.drop(2)
            digits.startsWith("9") && digits.length == 10 -> "0$digits"
            else -> digits
        }
        return if (local.length == 11 && local.startsWith("09")) {
            RecipientValidationResult.Valid(local)
        } else {
            RecipientValidationResult.Invalid("شماره گیرنده ایران نامعتبر است (مثال: 09121234567)")
        }
    }

    private fun validateTurkeyPhone(digits: String): RecipientValidationResult {
        val local = when {
            digits.startsWith("90") && digits.length == 12 -> "0" + digits.drop(2)
            digits.startsWith("5") && digits.length == 10 -> "0$digits"
            else -> digits
        }
        return if (local.length == 11 && local.startsWith("05")) {
            RecipientValidationResult.Valid(local)
        } else {
            RecipientValidationResult.Invalid("شماره گیرنده ترکیه نامعتبر است (مثال: 05351234567)")
        }
    }
}

object TrackingCodeGenerator {
    fun generate(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)
        val (jy, jm, jd) = gregorianToJalali(gy, gm, gd)
        val suffix = Random.nextInt(1000, 9999)
        return String.format(Locale.US, "BP-%04d%02d%02d-%04d", jy, jm, jd, suffix)
    }

    fun formatJalaliDate(millis: Long): String {
        if (millis <= 0L) return "بدون محدودیت"
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val (jy, jm, jd) = gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        return String.format(Locale.US, "%04d/%02d/%02d", jy, jm, jd)
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return Triple(jy, jm, jd)
    }
}
