package com.bengalbytes.calpro.datastore

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings_preferences")

enum class ThemeMode {
    GRAPHITE, PAPER, MINT, TERMINAL, MIDNIGHT, DYNAMIC
}

data class UserSettings(
    val theme: ThemeMode = ThemeMode.GRAPHITE,
    val homeCurrency: String = "USD",
    val homeRegion: String = "US",
    val appLockEnabled: Boolean = false,
    val passcodeHash: String = "",
    val secureScreenEnabled: Boolean = true,
    val clipboardAutoClearTimeout: Int = 60,
    val brandIntroShown: Boolean = false,
    val calculatorOnlyModeEnabled: Boolean = false
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val HOME_CURRENCY = stringPreferencesKey("home_currency")
        val HOME_REGION = stringPreferencesKey("home_region")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val PASSCODE_HASH = stringPreferencesKey("passcode_hash")
        val SECURE_SCREEN_ENABLED = booleanPreferencesKey("secure_screen_enabled")
        val CLIPBOARD_TIMEOUT = intPreferencesKey("clipboard_timeout")
        val BRAND_INTRO_SHOWN = booleanPreferencesKey("brand_intro_shown")
        val CALCULATOR_ONLY_MODE = booleanPreferencesKey("calculator_only_mode")
    }

    val userSettings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            theme = try { ThemeMode.valueOf(prefs[Keys.THEME] ?: "GRAPHITE") } catch (e: Exception) { ThemeMode.GRAPHITE },
            homeCurrency = prefs[Keys.HOME_CURRENCY] ?: "USD",
            homeRegion = prefs[Keys.HOME_REGION] ?: "US",
            appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
            passcodeHash = prefs[Keys.PASSCODE_HASH] ?: "",
            secureScreenEnabled = prefs[Keys.SECURE_SCREEN_ENABLED] ?: true,
            clipboardAutoClearTimeout = prefs[Keys.CLIPBOARD_TIMEOUT] ?: 60,
            brandIntroShown = prefs[Keys.BRAND_INTRO_SHOWN] ?: false,
            calculatorOnlyModeEnabled = prefs[Keys.CALCULATOR_ONLY_MODE] ?: false
        )
    }

    suspend fun setTheme(theme: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setHomeCurrency(currency: String) {
        context.dataStore.edit { it[Keys.HOME_CURRENCY] = currency }
    }

    suspend fun setHomeRegion(region: String) {
        context.dataStore.edit { it[Keys.HOME_REGION] = region }
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.APP_LOCK_ENABLED] = enabled }
    }

    suspend fun setPasscode(passcode: String) {
        val hash = if (passcode.isEmpty()) "" else passcode.hashCode().toString()
        context.dataStore.edit {
            it[Keys.PASSCODE_HASH] = hash
            it[Keys.APP_LOCK_ENABLED] = passcode.isNotEmpty()
        }
    }

    suspend fun setSecureScreenEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SECURE_SCREEN_ENABLED] = enabled }
    }

    suspend fun setBrandIntroShown(shown: Boolean) {
        context.dataStore.edit { it[Keys.BRAND_INTRO_SHOWN] = shown }
    }

    suspend fun setCalculatorOnlyModeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CALCULATOR_ONLY_MODE] = enabled }
    }
}
