package com.cropguard.ai.domain.usecase.scan

import com.cropguard.ai.domain.model.ScanResult
import com.cropguard.ai.domain.repository.ScanRepository
import kotlinx.coroutines.flow.Flow

/**
 * Observes a single scan by local id.
 */
class GetScanByIdUseCase(
    private val scanRepository: ScanRepository
) {

    operator fun invoke(id: Long): Flow<ScanResult?> = scanRepository.observeScanById(id)
}
