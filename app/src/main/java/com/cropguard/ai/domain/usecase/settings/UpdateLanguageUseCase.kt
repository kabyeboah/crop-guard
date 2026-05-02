package com.cropguard.ai.domain.usecase.settings

import com.cropguard.ai.domain.repository.SettingsRepository

/**
 * Use case for updating the language preference.
 */
class UpdateLanguageUseCase(
    private val settingsRepository: SettingsRepository
) {

    /**
     * Updates the preferred language code.
     */
    suspend operator fun invoke(languageCode: String) {
        settingsRepository.updateLanguage(languageCode)
    }
}

