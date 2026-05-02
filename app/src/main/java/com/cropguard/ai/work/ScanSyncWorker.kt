package com.cropguard.ai.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cropguard.ai.domain.usecase.scan.SyncPendingScansUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * WorkManager worker that syncs pending scan results to the backend.
 */
@HiltWorker
class ScanSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val syncPendingScansUseCase: SyncPendingScansUseCase
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            syncPendingScansUseCase()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
