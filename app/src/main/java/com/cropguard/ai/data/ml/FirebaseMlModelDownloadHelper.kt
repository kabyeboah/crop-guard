package com.cropguard.ai.data.ml

import android.content.Context
import com.cropguard.ai.di.IoDispatcher
import com.cropguard.ai.util.AppLogger
import com.google.firebase.ml.modeldownloader.CustomModelDownloadConditions
import com.google.firebase.ml.modeldownloader.DownloadType
import com.google.firebase.ml.modeldownloader.FirebaseModelDownloader
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Downloads the custom TFLite from Firebase ML when a model named [REMOTE_MODEL_NAME] exists in the project.
 * On success, copies the file into app storage for [TfliteModelSourceImpl] and signals a classifier reload.
 */
@Singleton
class FirebaseMlModelDownloadHelper @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val reloadSignal: TfliteModelReloadSignal
) {

    suspend fun downloadIfNeeded() = withContext(ioDispatcher) {
        try {
            val conditions = CustomModelDownloadConditions.Builder().build()
            val model = FirebaseModelDownloader.getInstance()
                .getModel(REMOTE_MODEL_NAME, DownloadType.LOCAL_MODEL_UPDATE_IN_BACKGROUND, conditions)
                .await()
            val file = model.getFile() ?: return@withContext
            val targetDir = File(context.filesDir, TfliteModelSourceImpl.MODEL_DIR).apply { mkdirs() }
            val outFile = File(targetDir, TfliteModelSourceImpl.DOWNLOADED_MODEL_FILE)
            FileInputStream(file).use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            }
            val hash = model.getModelHash().takeIf { it.isNotBlank() } ?: model.getName()
            File(targetDir, TfliteModelSourceImpl.VERSION_FILE).writeText("remote-$hash")
            reloadSignal.notifyNewModelOnDisk()
        } catch (t: Throwable) {
            AppLogger.e("Firebase ML model download skipped or failed", t)
        }
    }

    private companion object {
        /**
         * Register a custom model with this name in Firebase Console (ML → Custom models).
         */
        const val REMOTE_MODEL_NAME = "cropguard_classifier"
    }
}
