package com.cropguard.ai.domain.usecase.review

import com.cropguard.ai.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Use case that determines whether an in-app review prompt should be shown.
 */
class ShouldPromptReviewUseCase(
    private val settingsRepository: SettingsRepository
) {

    /**
     * Returns a flow indicating whether the review prompt condition is satisfied.
     */
    operator fun invoke(threshold: Int = DEFAULT_THRESHOLD): Flow<Boolean> {
        return settingsRepository.observeSuccessfulScanCount().map { count ->
            count >= threshold
        }
    }

    private companion object {
        private const val DEFAULT_THRESHOLD = 5
    }
}

