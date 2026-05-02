package com.cropguard.ai.domain.model

/**
 * Domain model representing application-level settings.
 */
data class AppSettings(
    val notificationsEnabled: Boolean,
    val languageCode: String,
    val darkModeEnabled: Boolean,
    /** Minimum hours between reminder-style notifications (when enabled). */
    val notificationFrequencyHours: Int = 24,
    /** UI text scale 85–130 (%). */
    val fontScalePercent: Int = 100,
    val highContrastEnabled: Boolean = false,
    val scanSoundEnabled: Boolean = true,
    val scanHapticEnabled: Boolean = true
)

