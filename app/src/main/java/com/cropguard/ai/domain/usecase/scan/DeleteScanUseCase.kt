package com.cropguard.ai.domain.usecase.scan

import com.cropguard.ai.domain.model.ScanResult
import com.cropguard.ai.domain.repository.ScanRepository

/**
 * Use case for deleting a scan.
 */
class DeleteScanUseCase(
    private val scanRepository: ScanRepository
) {

    /**
     * Deletes the given scan.
     */
    suspend operator fun invoke(result: ScanResult) {
        scanRepository.deleteScan(result)
    }
}

