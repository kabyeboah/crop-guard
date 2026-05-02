package com.cropguard.ai.domain.usecase.scan

import com.cropguard.ai.domain.repository.ScanRepository

/**
 * Use case for synchronizing pending scans with the backend.
 */
class SyncPendingScansUseCase(
    private val scanRepository: ScanRepository
) {

    /**
     * Triggers synchronization of pending scans.
     */
    suspend operator fun invoke() {
        scanRepository.syncPendingScans()
    }
}

