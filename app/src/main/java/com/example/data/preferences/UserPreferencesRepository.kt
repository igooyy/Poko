package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AppLanguage
import com.example.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pokoDataStore: DataStore<Preferences> by preferencesDataStore(name = "poko_prefs")

data class UserPreferences(
    val hasCompletedOnboarding: Boolean = false,
    val pinCode: String = "123456",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ID,
    val reduceMotion: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val hideBalance: Boolean = false,
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val PIN_CODE = stringPreferencesKey("pin_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val HIDE_BALANCE = booleanPreferencesKey("hide_balance")
    }

    val preferences: Flow<UserPreferences> = context.pokoDataStore.data.map { prefs ->
        UserPreferences(
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false,
            pinCode = prefs[Keys.PIN_CODE] ?: "123456",
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
            }.getOrDefault(ThemeMode.SYSTEM),
            language = runCatching {
                AppLanguage.valueOf(prefs[Keys.LANGUAGE] ?: AppLanguage.ID.name)
            }.getOrDefault(AppLanguage.ID),
            reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            hideBalance = prefs[Keys.HIDE_BALANCE] ?: false,
        )
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.pokoDataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setPinCode(newPin: String) {
        context.pokoDataStore.edit { it[Keys.PIN_CODE] = newPin }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.pokoDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.pokoDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setReduceMotion(reduce: Boolean) {
        context.pokoDataStore.edit { it[Keys.REDUCE_MOTION] = reduce }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.pokoDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setHideBalance(hide: Boolean) {
        context.pokoDataStore.edit { it[Keys.HIDE_BALANCE] = hide }
    }
}
