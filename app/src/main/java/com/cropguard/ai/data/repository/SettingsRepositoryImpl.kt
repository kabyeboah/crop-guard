package com.cropguard.ai.data.repository

import com.cropguard.ai.data.local.preferences.UserPreferencesDataSource
import com.cropguard.ai.domain.model.AppSettings
import com.cropguard.ai.domain.repository.SettingsRepository
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

import javax.inject.Inject

/**
 * Implementation of [SettingsRepository] backed by DataStore.
 */
class SettingsRepositoryImpl @Inject constructor(
    private val userPreferences: UserPreferencesDataSource,
    private val firebaseMessaging: FirebaseMessaging
) : SettingsRepository {

    override fun observeSettings(): Flow<AppSettings> {
        val base = combine(
            userPreferences.notificationsEnabled,
            userPreferences.language,
            userPreferences.darkModeEnabled
        ) { notificationsEnabled, languageCode, darkMode ->
            Triple(notificationsEnabled, languageCode, darkMode)
        }
        val extra = combine(
            userPreferences.notificationFrequencyHours,
            userPreferences.fontScalePercent,
            userPreferences.highContrastEnabled,
            userPreferences.scanSoundEnabled,
            userPreferences.scanHapticEnabled
        ) { fh, fp, hc, ss, sh ->
            ExtraAppPrefs(fh, fp, hc, ss, sh)
        }
        return combine(base, extra) { triple, e ->
            AppSettings(
                notificationsEnabled = triple.first,
                languageCode = triple.second,
                darkModeEnabled = triple.third,
                notificationFrequencyHours = e.notificationFrequencyHours,
                fontScalePercent = e.fontScalePercent,
                highContrastEnabled = e.highContrastEnabled,
                scanSoundEnabled = e.scanSoundEnabled,
                scanHapticEnabled = e.scanHapticEnabled
            )
        }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        userPreferences.setOnboardingCompleted(completed)
    }

    override fun observeOnboardingCompleted(): Flow<Boolean> {
        return userPreferences.onboardingCompleted
    }

    override suspend fun updateNotificationsEnabled(enabled: Boolean) {
        userPreferences.setNotificationsEnabled(enabled)
        try {
            if (enabled) {
                firebaseMessaging.subscribeToTopic(NOTIFICATION_TOPIC)
            } else {
                firebaseMessaging.unsubscribeFromTopic(NOTIFICATION_TOPIC)
            }
        } catch (_: Exception) {
            // Keep local preference update even if network topic call fails.
        }
    }

    override suspend fun updateLanguage(languageCode: String) {
        userPreferences.setLanguage(languageCode)
    }

    override suspend fun updateDarkMode(enabled: Boolean) {
        userPreferences.setDarkModeEnabled(enabled)
    }

    override fun observeSuccessfulScanCount(): Flow<Int> {
        return userPreferences.successfulScanCount
    }

    override suspend fun incrementSuccessfulScanCount() {
        userPreferences.incrementSuccessfulScanCount()
    }

    override fun observeOfflineMode(): Flow<Boolean> = userPreferences.offlineMode
    override suspend fun setOfflineMode(enabled: Boolean) { userPreferences.setOfflineMode(enabled) }

    override fun observeHighQualityScans(): Flow<Boolean> = userPreferences.highQualityScans
    override suspend fun setHighQualityScans(enabled: Boolean) { userPreferences.setHighQualityScans(enabled) }

    override fun observeBiometricUnlockEnabled(): Flow<Boolean> = userPreferences.biometricUnlockEnabled
    override suspend fun setBiometricUnlockEnabled(enabled: Boolean) { userPreferences.setBiometricUnlockEnabled(enabled) }

    override suspend fun setNotificationFrequencyHours(hours: Int) {
        userPreferences.setNotificationFrequencyHours(hours)
    }

    override suspend fun setFontScalePercent(percent: Int) {
        userPreferences.setFontScalePercent(percent)
    }

    override suspend fun setHighContrastEnabled(enabled: Boolean) {
        userPreferences.setHighContrastEnabled(enabled)
    }

    override suspend fun setScanSoundEnabled(enabled: Boolean) {
        userPreferences.setScanSoundEnabled(enabled)
    }

    override suspend fun setScanHapticEnabled(enabled: Boolean) {
        userPreferences.setScanHapticEnabled(enabled)
    }

    private companion object {
        private const val NOTIFICATION_TOPIC = "disease_alerts"
    }

    private data class ExtraAppPrefs(
        val notificationFrequencyHours: Int,
        val fontScalePercent: Int,
        val highContrastEnabled: Boolean,
        val scanSoundEnabled: Boolean,
        val scanHapticEnabled: Boolean
    )
}

