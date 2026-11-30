package com.example.model

import java.security.MessageDigest

enum class PasswordStrength(val progress: Float, val labelFa: String) {
    EMPTY(0f, ""),
    WEAK(0.33f, "ضعیف"),
    MEDIUM(0.66f, "متوسط"),
    STRONG(1.0f, "قوی")
}

sealed interface UsernameCheckResult {
    data object Idle : UsernameCheckResult
    data object InvalidFormat : UsernameCheckResult
    data object Taken : UsernameCheckResult
    data object Available : UsernameCheckResult
}

object RegistrationValidator {

    val reservedUsernames: Set<String> = setOf(
        "admin",
        "administrator",
        "baghlan",
        "baghlanpay",
        "baghlan_pay",
        "ahmad_fahim",
        "maryam_hosseini",
        "fereydoon",
        "samir_rahmani",
        "support",
        "root",
        "test",
        "user"
    )

    private val usernameRegex = Regex("^[a-zA-Z][a-zA-Z0-9_]{2,23}$")

    fun evaluatePasswordStrength(password: String): PasswordStrength {
        if (password.isEmpty()) return PasswordStrength.EMPTY
        val hasLower = password.any { it.isLowerCase() }
        val hasUpper = password.any { it.isUpperCase() }
        val hasDigit = password.any { it.isDigit() || it in '۰'..'۹' || it in '٠'..'٩' }
        val hasSymbol = password.any { !it.isLetterOrDigit() }

        var score = 0
        if (password.length >= 6) score++
        if (password.length >= 8) score++
        if (hasLower && hasUpper) score++
        if (hasDigit) score++
        if (hasSymbol) score++

        return when {
            password.length < 6 || score <= 1 -> PasswordStrength.WEAK
            password.length >= 8 && score >= 4 -> PasswordStrength.STRONG
            else -> PasswordStrength.MEDIUM
        }
    }

    fun validateUsername(
        input: String,
        extraTaken: Set<String> = emptySet()
    ): UsernameCheckResult {
        val trimmed = input.trim().lowercase()
        if (trimmed.isEmpty()) return UsernameCheckResult.Idle
        if (!usernameRegex.matches(trimmed)) return UsernameCheckResult.InvalidFormat
        val allTaken = reservedUsernames + extraTaken.map { it.trim().lowercase() }
        return if (trimmed in allTaken) {
            UsernameCheckResult.Taken
        } else {
            UsernameCheckResult.Available
        }
    }

    fun normalizePhoneDigits(rawPhone: String): String {
        val normalized = normalizeNumericInput(rawPhone).filter { it.isDigit() }
        return if (normalized.startsWith("0") && normalized.length >= 10) {
            normalized.drop(1)
        } else {
            normalized
        }
    }

    fun validatePhoneForDialCode(dialCode: String, rawPhone: String): Boolean {
        val digits = normalizePhoneDigits(rawPhone)
        return when (dialCode) {
            "+98" -> digits.length == 10 && digits.startsWith("9")
            "+93" -> digits.length == 9 && digits.startsWith("7")
            "+90" -> digits.length == 10 && digits.startsWith("5")
            else -> digits.length in 8..12
        }
    }

    fun formatFullPhone(dialCode: String, rawPhone: String): String {
        val digits = normalizePhoneDigits(rawPhone)
        return "$dialCode $digits"
    }

    fun validatePurchasePin(pin: String): Boolean {
        val normalized = normalizeNumericInput(pin).filter { it.isDigit() }
        return normalized.length == 4
    }

    fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun toPersianDigits(text: String): String {
        val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}
