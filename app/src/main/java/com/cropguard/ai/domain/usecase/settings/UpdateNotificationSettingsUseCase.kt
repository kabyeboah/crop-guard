package com.cropguard.ai.domain.usecase.settings

import com.cropguard.ai.domain.repository.SettingsRepository

/**
 * Use case for toggling notification settings.
 */
class UpdateNotificationSettingsUseCase(
    private val settingsRepository: SettingsRepository
) {

    /**
     * Updates the notification enabled state.
     */
    suspend operator fun invoke(enabled: Boolean) {
        settingsRepository.updateNotificationsEnabled(enabled)
    }
}

