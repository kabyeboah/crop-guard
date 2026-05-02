package com.cropguard.ai.domain.usecase.settings

import com.cropguard.ai.domain.repository.SettingsRepository

/**
 * Use case for updating the dark mode preference.
 */
class UpdateDarkModeUseCase(
    private val settingsRepository: SettingsRepository
) {

    /**
     * Updates the dark mode enabled flag.
     */
    suspend operator fun invoke(enabled: Boolean) {
        settingsRepository.updateDarkMode(enabled)
    }
}

