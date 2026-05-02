package com.cropguard.ai.data.local.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val USER_PREFERENCES_NAME = "user_preferences"

private val Context.dataStore by preferencesDataStore(name = USER_PREFERENCES_NAME)

/**
 * DataStore-backed user preferences such as onboarding completion and settings.
 */
class UserPreferencesDataSource(
    private val context: Context
) {

    private object Keys {
        val OnboardingCompleted: Preferences.Key<Boolean> = booleanPreferencesKey("onboarding_completed")
        val Language: Preferences.Key<String> = stringPreferencesKey("language")
        val NotificationsEnabled: Preferences.Key<Boolean> = booleanPreferencesKey("notifications_enabled")
        val DarkMode: Preferences.Key<Boolean> = booleanPreferencesKey("dark_mode")
        val SuccessfulScanCount: Preferences.Key<Int> = intPreferencesKey("successful_scan_count")
        val OfflineMode: Preferences.Key<Boolean> = booleanPreferencesKey("offline_mode")
        val HighQualityScans: Preferences.Key<Boolean> = booleanPreferencesKey("high_quality_scans")
        val BiometricUnlockEnabled: Preferences.Key<Boolean> = booleanPreferencesKey("biometric_unlock_enabled")
        val NotificationFrequencyHours: Preferences.Key<Int> = intPreferencesKey("notification_frequency_hours")
        val FontScalePercent: Preferences.Key<Int> = intPreferencesKey("font_scale_percent")
        val HighContrastEnabled: Preferences.Key<Boolean> = booleanPreferencesKey("high_contrast_enabled")
        val ScanSoundEnabled: Preferences.Key<Boolean> = booleanPreferencesKey("scan_sound_enabled")
        val ScanHapticEnabled: Preferences.Key<Boolean> = booleanPreferencesKey("scan_haptic_enabled")
        val GuestScanCount: Preferences.Key<Int> = intPreferencesKey("guest_scan_count")
    }

    /**
     * Observes whether onboarding has been completed.
     */
    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.OnboardingCompleted] ?: false
    }

    /**
     * Updates onboarding completion flag.
     */
    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.OnboardingCompleted] = completed
        }
    }

    /**
     * Observes notification enabled state.
     */
    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.NotificationsEnabled] ?: true
    }

    /**
     * Updates notification settings.
     */
    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NotificationsEnabled] = enabled
        }
    }

    /**
     * Observes selected language code.
     */
    val language: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.Language] ?: "en"
    }

    /**
     * Updates language code.
     */
    suspend fun setLanguage(code: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.Language] = code
        }
    }

    /**
     * Observes dark mode preference.
     */
    val darkModeEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DarkMode] ?: true
    }

    /**
     * Updates dark mode preference.
     */
    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DarkMode] = enabled
        }
    }

    /**
     * Observes count of successful scans.
     */
    val successfulScanCount: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.SuccessfulScanCount] ?: 0
    }

    /**
     * Increments successful scan count.
     */
    suspend fun incrementSuccessfulScanCount() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SuccessfulScanCount] ?: 0
            prefs[Keys.SuccessfulScanCount] = current + 1
        }
    }

    val offlineMode: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[Keys.OfflineMode] ?: false }
    suspend fun setOfflineMode(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.OfflineMode] = enabled }
    }

    val highQualityScans: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[Keys.HighQualityScans] ?: true }
    suspend fun setHighQualityScans(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.HighQualityScans] = enabled }
    }

    val biometricUnlockEnabled: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[Keys.BiometricUnlockEnabled] ?: false }
    suspend fun setBiometricUnlockEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.BiometricUnlockEnabled] = enabled }
    }

    val notificationFrequencyHours: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.NotificationFrequencyHours] ?: 24
    }

    suspend fun setNotificationFrequencyHours(hours: Int) {
        context.dataStore.edit { prefs -> prefs[Keys.NotificationFrequencyHours] = hours.coerceIn(6, 168) }
    }

    val fontScalePercent: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.FontScalePercent] ?: 100
    }

    suspend fun setFontScalePercent(percent: Int) {
        context.dataStore.edit { prefs -> prefs[Keys.FontScalePercent] = percent.coerceIn(85, 130) }
    }

    val highContrastEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.HighContrastEnabled] ?: false
    }

    suspend fun setHighContrastEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.HighContrastEnabled] = enabled }
    }

    val scanSoundEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ScanSoundEnabled] ?: true
    }

    suspend fun setScanSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.ScanSoundEnabled] = enabled }
    }

    val scanHapticEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ScanHapticEnabled] ?: true
    }

    suspend fun setScanHapticEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.ScanHapticEnabled] = enabled }
    }

    suspend fun getGuestScanCount(): Int =
        context.dataStore.data.map { prefs -> prefs[Keys.GuestScanCount] ?: 0 }.first()

    suspend fun incrementGuestScanCount() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.GuestScanCount] ?: 0
            prefs[Keys.GuestScanCount] = current + 1
        }
    }

    suspend fun clearGuestScanCount() {
        context.dataStore.edit { prefs -> prefs.remove(Keys.GuestScanCount) }
    }
}

