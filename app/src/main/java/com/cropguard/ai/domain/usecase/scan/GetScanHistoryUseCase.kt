package com.cropguard.ai.domain.usecase.scan

import com.cropguard.ai.domain.model.ScanResult
import com.cropguard.ai.domain.repository.ScanRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use case for observing the full scan history list.
 */
class GetScanHistoryUseCase(
    private val scanRepository: ScanRepository
) {

    /**
     * Returns a flow of all scan results.
     */
    operator fun invoke(): Flow<List<ScanResult>> {
        return scanRepository.observeScanHistory()
    }
}

