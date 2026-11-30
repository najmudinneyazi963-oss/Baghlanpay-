package com.example

import com.example.localization.AppLanguage
import com.example.model.AccountTier
import com.example.model.AdminTxStatus
import com.example.model.CurrencyCode
import com.example.model.UserAccountStatus
import com.example.model.normalizeNumericInput
import com.example.viewmodel.AdminViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun currencyConversion_isAccurate() {
        val usdToAfn = CurrencyCode.USD.convertTo(100.0, CurrencyCode.AFN)
        assertEquals(6950.0, usdToAfn, 0.01)

        val afnBackToUsd = CurrencyCode.AFN.convertTo(usdToAfn, CurrencyCode.USD)
        assertEquals(100.0, afnBackToUsd, 0.01)
    }

    @Test
    fun languageDirections_matchRtlAndLtr() {
        assertTrue(AppLanguage.PERSIAN.isRtl)
        assertTrue(AppLanguage.DARI.isRtl)
        assertTrue(AppLanguage.PASHTO.isRtl)
        assertFalse(AppLanguage.TURKISH.isRtl)
        assertFalse(AppLanguage.ENGLISH.isRtl)
    }

    @Test
    fun accountTierFees_areOrderedCorrectly() {
        assertTrue(AccountTier.AGENT.feeRate < AccountTier.GOLD.feeRate)
        assertTrue(AccountTier.GOLD.feeRate < AccountTier.STANDARD.feeRate)
    }

    @Test
    fun persianAndEnglishDigits_normalizeCorrectly() {
        assertEquals("5000000", normalizeNumericInput("۵٬۰۰۰٬۰۰۰"))
        assertEquals("1250.5", normalizeNumericInput("۱۲۵۰٫۵"))
        assertEquals("4200", normalizeNumericInput("4,200"))
    }

    @Test
    fun adminViewModel_recordsAuditLogsAndUpdatesState() {
        val vm = AdminViewModel()
        val initialLogCount = vm.uiState.value.auditLogs.size

        vm.toggleUserBlock("u1")
        assertEquals(UserAccountStatus.BLOCKED, vm.uiState.value.users.first { it.id == "u1" }.status)
        assertEquals(initialLogCount + 1, vm.uiState.value.auditLogs.size)

        vm.updateTransactionStatus("tx1", AdminTxStatus.SUCCESS, "تأیید شد")
        assertEquals(AdminTxStatus.SUCCESS, vm.uiState.value.transactions.first { it.id == "tx1" }.status)
        assertTrue(vm.buildTransactionsCsv().contains("TRF-849201"))
    }

    @Test
    fun bigDecimalTypeConverter_preservesExactFinancialPrecision() {
        val converter = com.example.data.BaghlanTypeConverters()
        val exact = java.math.BigDecimal("1254300.9875")
        val encoded = converter.fromBigDecimal(exact)
        assertEquals("1254300.9875", encoded)
        assertEquals(exact, converter.toBigDecimal(encoded))
    }

    @Test
    fun companyBankAccounts_areSeparatedPerCurrency() {
        CurrencyCode.entries.forEach { currency ->
            val accounts = com.example.model.SampleCatalog.accountsForCurrency(currency)
            assertTrue("Expected active accounts for ${currency.code}", accounts.isNotEmpty())
            assertTrue(accounts.all { it.currency == currency && it.active })
        }
    }

    @Test
    fun registrationValidator_evaluatesPasswordStrengthAndUsername() {
        assertEquals(
            com.example.model.PasswordStrength.EMPTY,
            com.example.model.RegistrationValidator.evaluatePasswordStrength("")
        )
        assertEquals(
            com.example.model.PasswordStrength.WEAK,
            com.example.model.RegistrationValidator.evaluatePasswordStrength("12345")
        )
        assertEquals(
            com.example.model.PasswordStrength.MEDIUM,
            com.example.model.RegistrationValidator.evaluatePasswordStrength("baghlan1")
        )
        assertEquals(
            com.example.model.PasswordStrength.STRONG,
            com.example.model.RegistrationValidator.evaluatePasswordStrength("Baghlan@2026")
        )

        assertEquals(
            com.example.model.UsernameCheckResult.InvalidFormat,
            com.example.model.RegistrationValidator.validateUsername("12a")
        )
        assertEquals(
            com.example.model.UsernameCheckResult.Taken,
            com.example.model.RegistrationValidator.validateUsername("admin")
        )
        assertEquals(
            com.example.model.UsernameCheckResult.Taken,
            com.example.model.RegistrationValidator.validateUsername("kabul_user", setOf("kabul_user"))
        )
        assertEquals(
            com.example.model.UsernameCheckResult.Available,
            com.example.model.RegistrationValidator.validateUsername("ahmad_mohammadi")
        )
    }

    @Test
    fun countryDialCodes_andPhoneAndPinValidation_workCorrectly() {
        assertEquals("+98", com.example.model.Country.IRAN.dialCode)
        assertEquals(CurrencyCode.IRT, com.example.model.Country.IRAN.defaultCurrency)
        assertEquals("+93", com.example.model.Country.AFGHANISTAN.dialCode)
        assertEquals(CurrencyCode.AFN, com.example.model.Country.AFGHANISTAN.defaultCurrency)
        assertEquals("+90", com.example.model.Country.TURKEY.dialCode)
        assertEquals(CurrencyCode.TRY, com.example.model.Country.TURKEY.defaultCurrency)

        assertTrue(com.example.model.RegistrationValidator.validatePhoneForDialCode("+98", "۰۹۱۲۱۲۳۴۵۶۷"))
        assertTrue(com.example.model.RegistrationValidator.validatePhoneForDialCode("+93", "799123456"))
        assertFalse(com.example.model.RegistrationValidator.validatePhoneForDialCode("+98", "123"))

        assertTrue(com.example.model.RegistrationValidator.validatePurchasePin("۱۲۳۴"))
        assertFalse(com.example.model.RegistrationValidator.validatePurchasePin("123"))
    }

    @Test
    fun recipientValidator_validatesPerServiceCategoryBeforePayment() {
        val afPack = com.example.model.SampleCatalog.digitalProducts.first { it.id == "roshan_15gb" }
        assertTrue(com.example.model.RecipientValidator.validate(afPack, "۰۷۹۹۱۲۳۴۵۶") is com.example.model.RecipientValidationResult.Valid)
        assertTrue(com.example.model.RecipientValidator.validate(afPack, "1234") is com.example.model.RecipientValidationResult.Invalid)

        val pubg = com.example.model.SampleCatalog.digitalProducts.first { it.id == "pubg_660" }
        assertTrue(com.example.model.RecipientValidator.validate(pubg, "5184920312") is com.example.model.RecipientValidationResult.Valid)
        assertTrue(com.example.model.RecipientValidator.validate(pubg, "123") is com.example.model.RecipientValidationResult.Invalid)

        val irTopup = com.example.model.SampleCatalog.digitalProducts.first { it.id == "topup_ir_200" }
        assertTrue(com.example.model.RecipientValidator.validate(irTopup, "09121234567") is com.example.model.RecipientValidationResult.Valid)

        val tracking = com.example.model.TrackingCodeGenerator.generate()
        assertTrue("Unexpected tracking code format: $tracking", Regex("^BP-14\\d{6}-\\d{4}$").matches(tracking))
    }

    @Test
    fun bannerPolicy_filtersPlacementScheduleAndCapsAtFiveSlides() {
        val now = 1_000_000_000L
        val banners = (1..7).map { idx ->
            com.example.data.PromoBannerEntity(
                id = idx.toLong(),
                title = "بنر $idx",
                subtitle = "زیرعنوان",
                displayOrder = 8 - idx, // reverse order to verify sorting
                placement = if (idx == 7) {
                    com.example.model.BannerPlacement.SERVICES_ONLY.name
                } else {
                    com.example.model.BannerPlacement.HOME_ONLY.name
                },
                isActive = idx != 1, // banner 1 disabled
                startDateMillis = if (idx == 2) now + 10_000L else 0L, // banner 2 scheduled for future
                endDateMillis = if (idx == 3) now - 10_000L else 0L // banner 3 expired
            )
        }

        // Only banners 4, 5, 6 qualify for HOME (7 is SERVICES_ONLY, 1 disabled, 2 future, 3 expired)
        val homeSlides = com.example.model.BannerPolicy.filterActiveForSlot(
            banners = banners,
            slot = com.example.model.BannerScreenSlot.HOME,
            nowMillis = now
        )
        assertEquals(listOf(6L, 5L, 4L), homeSlides.map { it.id })

        // Test max 5 slides cap when 8 live banners match HOME
        val eightLive = (1..8).map { idx ->
            com.example.data.PromoBannerEntity(
                id = idx.toLong(),
                title = "فعال $idx",
                subtitle = "",
                displayOrder = idx,
                placement = com.example.model.BannerPlacement.ALL_PAGES.name,
                isActive = true
            )
        }
        val capped = com.example.model.BannerPolicy.filterActiveForSlot(
            banners = eightLive,
            slot = com.example.model.BannerScreenSlot.HOME,
            nowMillis = now
        )
        assertEquals(5, capped.size)
        assertEquals(listOf(1L, 2L, 3L, 4L, 5L), capped.map { it.id })
    }

    @Test
    fun brandKit_svgExportAndLineIcons_areComplete() {
        com.example.ui.components.BaghlanLogoVariant.entries.forEach { variant ->
            val svg = com.example.ui.components.BrandAssetExporter.buildLogoSvg(variant)
            assertTrue(svg.contains("<svg"))
            assertTrue(svg.contains("</svg>"))
        }
        assertEquals(14, com.example.ui.components.BaghlanLineIcons.allSpecs.size)
    }
}
