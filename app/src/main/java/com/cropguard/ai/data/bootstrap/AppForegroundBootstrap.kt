package com.cropguard.ai.data.bootstrap

import com.cropguard.ai.data.ml.FirebaseMlModelDownloadHelper
import com.cropguard.ai.domain.repository.ModelConfigRepository
import com.cropguard.ai.util.AppLogger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppForegroundBootstrap @Inject constructor(
    private val modelConfigRepository: ModelConfigRepository,
    private val firebaseMlModelDownloadHelper: FirebaseMlModelDownloadHelper,
    private val firebaseAppCheckInstaller: FirebaseAppCheckInstaller
) {

    suspend fun runStartupTasks() {
        try {
            modelConfigRepository.refresh()
        } catch (e: Exception) {
            AppLogger.e("Remote Config fetch failed", e)
        }
        try {
            firebaseAppCheckInstaller.install()
        } catch (e: Exception) {
            AppLogger.e("App Check install failed", e)
        }
        try {
            firebaseMlModelDownloadHelper.downloadIfNeeded()
        } catch (e: Exception) {
            AppLogger.e("ML model download bootstrap failed", e)
        }
    }
}
