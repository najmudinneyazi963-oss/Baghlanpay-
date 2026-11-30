package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.localization.AppLanguage
import com.example.model.AccountTier
import com.example.model.Country
import com.example.model.CurrencyCode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "baghlan_prefs")

data class UserPreferences(
    val isLoggedIn: Boolean = false,
    val userName: String = "احمد فهیم بغلانی",
    val userPhone: String = "+93 799 123 456",
    val username: String = "",
    val countryCode: String = "AF",
    val purchasePin: String = "1234",
    val referralCode: String = "",
    val profilePhotoPath: String = "",
    val accountTier: AccountTier = AccountTier.AGENT,
    val language: AppLanguage = AppLanguage.PERSIAN,
    val darkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val pinEnabled: Boolean = false,
    val pinCode: String = "1234",
    val biometricEnabled: Boolean = true,
    val displayCurrency: CurrencyCode = CurrencyCode.AFN,
    val hideBalances: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USERNAME = stringPreferencesKey("username")
        val COUNTRY_CODE = stringPreferencesKey("country_code")
        val PURCHASE_PIN = stringPreferencesKey("purchase_pin")
        val REFERRAL_CODE = stringPreferencesKey("referral_code")
        val PROFILE_PHOTO_PATH = stringPreferencesKey("profile_photo_path")
        val ACCOUNT_TIER = stringPreferencesKey("account_tier")
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val PIN_CODE = stringPreferencesKey("pin_code")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val DISPLAY_CURRENCY = stringPreferencesKey("display_currency")
        val HIDE_BALANCES = booleanPreferencesKey("hide_balances")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "احمد فهیم بغلانی",
            userPhone = prefs[Keys.USER_PHONE] ?: "+93 799 123 456",
            username = prefs[Keys.USERNAME] ?: "",
            countryCode = prefs[Keys.COUNTRY_CODE] ?: "AF",
            purchasePin = prefs[Keys.PURCHASE_PIN] ?: "1234",
            referralCode = prefs[Keys.REFERRAL_CODE] ?: "",
            profilePhotoPath = prefs[Keys.PROFILE_PHOTO_PATH] ?: "",
            accountTier = AccountTier.entries.firstOrNull {
                it.name == prefs[Keys.ACCOUNT_TIER]
            } ?: AccountTier.AGENT,
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.PERSIAN.code),
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            pinEnabled = prefs[Keys.PIN_ENABLED] ?: false,
            pinCode = prefs[Keys.PIN_CODE] ?: "1234",
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: true,
            displayCurrency = CurrencyCode.fromCode(prefs[Keys.DISPLAY_CURRENCY] ?: CurrencyCode.AFN.code),
            hideBalances = prefs[Keys.HIDE_BALANCES] ?: false
        )
    }

    suspend fun login(name: String?, phone: String, tier: AccountTier?) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = true
            if (!name.isNullOrBlank()) prefs[Keys.USER_NAME] = name.trim()
            if (phone.isNotBlank()) prefs[Keys.USER_PHONE] = phone.trim()
            if (tier != null) prefs[Keys.ACCOUNT_TIER] = tier.name
        }
    }

    suspend fun register(
        fullName: String,
        phone: String,
        username: String,
        purchasePin: String,
        country: Country,
        tier: AccountTier,
        language: AppLanguage,
        referralCode: String,
        profilePhotoPath: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.USER_NAME] = fullName.trim()
            prefs[Keys.USER_PHONE] = phone.trim()
            prefs[Keys.USERNAME] = username.trim().lowercase()
            prefs[Keys.COUNTRY_CODE] = country.isoCode
            prefs[Keys.PURCHASE_PIN] = purchasePin
            prefs[Keys.PIN_CODE] = purchasePin
            prefs[Keys.DISPLAY_CURRENCY] = country.defaultCurrency.code
            prefs[Keys.ACCOUNT_TIER] = tier.name
            prefs[Keys.LANGUAGE] = language.code
            prefs[Keys.REFERRAL_CODE] = referralCode.trim()
            prefs[Keys.PROFILE_PHOTO_PATH] = profilePhotoPath.trim()
        }
    }

    suspend fun logout() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setAccountTier(tier: AccountTier) {
        context.dataStore.edit { it[Keys.ACCOUNT_TIER] = tier.name }
    }

    suspend fun setPinEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PIN_ENABLED] = enabled }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun setDisplayCurrency(currency: CurrencyCode) {
        context.dataStore.edit { it[Keys.DISPLAY_CURRENCY] = currency.code }
    }

    suspend fun setHideBalances(hide: Boolean) {
        context.dataStore.edit { it[Keys.HIDE_BALANCES] = hide }
    }
}
