package com.cropguard.ai.domain.usecase.settings

import com.cropguard.ai.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use case that exposes the onboarding completion state.
 */
class GetOnboardingCompletedUseCase(
    private val settingsRepository: SettingsRepository
) {

    /**
     * Returns a flow emitting whether onboarding is completed.
     */
    operator fun invoke(): Flow<Boolean> {
        return settingsRepository.observeOnboardingCompleted()
    }
}

