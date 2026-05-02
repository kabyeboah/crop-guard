package com.cropguard.ai.domain.usecase.scan

import com.cropguard.ai.domain.model.ScanResult
import com.cropguard.ai.domain.repository.ScanRepository

/**
 * Use case for persisting a scan result locally.
 */
class SaveScanResultUseCase(
    private val scanRepository: ScanRepository
) {

    /**
     * Saves the scan and returns its identifier.
     */
    suspend operator fun invoke(result: ScanResult): Long {
        return scanRepository.saveScanResult(result)
    }
}

