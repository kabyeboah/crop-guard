package com.cropguard.ai.domain.usecase.review

import com.cropguard.ai.domain.repository.SettingsRepository

/**
 * Use case for incrementing the successful scan counter.
 */
class IncrementScanCountUseCase(
    private val settingsRepository: SettingsRepository
) {

    /**
     * Increments the stored successful scan count.
     */
    suspend operator fun invoke() {
        settingsRepository.incrementSuccessfulScanCount()
    }
}

