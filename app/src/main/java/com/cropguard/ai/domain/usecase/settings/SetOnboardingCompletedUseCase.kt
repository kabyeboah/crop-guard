package com.cropguard.ai.domain.usecase.settings

import com.cropguard.ai.domain.repository.SettingsRepository

/**
 * Use case for persisting onboarding completion state.
 */
class SetOnboardingCompletedUseCase(
    private val settingsRepository: SettingsRepository
) {

    /**
     * Persists the onboarding completion flag.
     */
    suspend operator fun invoke(completed: Boolean) {
        settingsRepository.setOnboardingCompleted(completed)
    }
}

