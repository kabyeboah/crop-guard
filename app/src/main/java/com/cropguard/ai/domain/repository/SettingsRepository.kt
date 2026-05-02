package com.cropguard.ai.domain.repository

import com.cropguard.ai.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow


/**
 * Repository interface for application-level user settings and onboarding.
 */
interface SettingsRepository {

    /**
     * Observes all application settings.
     */
    fun observeSettings(): Flow<AppSettings>

    /**
     * Marks onboarding as completed or not.
     */
    suspend fun setOnboardingCompleted(completed: Boolean)

    /**
     * Observes whether onboarding is completed.
     */
    fun observeOnboardingCompleted(): Flow<Boolean>

    /**
     * Updates whether notifications are enabled.
     */
    suspend fun updateNotificationsEnabled(enabled: Boolean)

    /**
     * Updates the selected language code.
     */
    suspend fun updateLanguage(languageCode: String)

    /**
     * Updates the dark mode preference.
     */
    suspend fun updateDarkMode(enabled: Boolean)

    /**
     * Observes the count of successful scans used for in-app review prompts.
     */
    fun observeSuccessfulScanCount(): Flow<Int>

    /**
     * Increments the successful scan count.
     */
    suspend fun incrementSuccessfulScanCount()

    fun observeOfflineMode(): Flow<Boolean>
    suspend fun setOfflineMode(enabled: Boolean)

    fun observeHighQualityScans(): Flow<Boolean>
    suspend fun setHighQualityScans(enabled: Boolean)

    fun observeBiometricUnlockEnabled(): Flow<Boolean>
    suspend fun setBiometricUnlockEnabled(enabled: Boolean)

    suspend fun setNotificationFrequencyHours(hours: Int)
    suspend fun setFontScalePercent(percent: Int)
    suspend fun setHighContrastEnabled(enabled: Boolean)
    suspend fun setScanSoundEnabled(enabled: Boolean)
    suspend fun setScanHapticEnabled(enabled: Boolean)
}

