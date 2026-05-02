package com.cropguard.ai.domain.usecase.settings

import com.cropguard.ai.domain.model.AppSettings
import com.cropguard.ai.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use case for observing application-level settings.
 */
class GetSettingsUseCase(
    private val settingsRepository: SettingsRepository
) {

    /**
     * Returns a flow of [AppSettings].
     */
    operator fun invoke(): Flow<AppSettings> {
        return settingsRepository.observeSettings()
    }
}

