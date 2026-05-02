package com.cropguard.ai

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.BackoffPolicy
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.cropguard.ai.data.bootstrap.AppForegroundBootstrap
import com.cropguard.ai.work.ScanSyncWorker
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * Root application class for CropGuard AI.
 *
 * This class initializes Hilt dependency injection and WorkManager with HiltWorkerFactory.
 */
@HiltAndroidApp
class CropGuardAiApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var appForegroundBootstrap: AppForegroundBootstrap

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            appForegroundBootstrap.runStartupTasks()
        }
        scheduleScanSync()
    }

    private fun scheduleScanSync() {
        val request = PeriodicWorkRequestBuilder<ScanSyncWorker>(15, TimeUnit.MINUTES)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                10,
                TimeUnit.SECONDS,
            )
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "scan_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
