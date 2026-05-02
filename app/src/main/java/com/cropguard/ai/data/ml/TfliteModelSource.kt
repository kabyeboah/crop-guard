package com.cropguard.ai.data.ml

import android.content.Context
import com.cropguard.ai.core.utils.ModelConfig
import com.cropguard.ai.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Resolves the active TFLite model: downloaded file in app storage if present and non-empty,
 * otherwise the bundled asset [ModelConfig.MODEL_FILE_NAME].
 *
 * Swapping to 300×300 / [-1,1] requires updating [com.cropguard.ai.ml.CropDiseaseClassifier]
 * input size and normalization, plus labels alignment.
 */
interface TfliteModelSource {

    suspend fun loadModelBuffer(): LoadedTfliteModel
}

data class LoadedTfliteModel(
    val buffer: ByteBuffer,
    val versionLabel: String
)

class TfliteModelSourceImpl(
    private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : TfliteModelSource {

    override suspend fun loadModelBuffer(): LoadedTfliteModel = withContext(ioDispatcher) {
        val dir = File(context.filesDir, MODEL_DIR)
        val downloaded = File(dir, DOWNLOADED_MODEL_FILE)
        if (downloaded.exists() && downloaded.length() > MIN_BYTES) {
            val versionFile = File(dir, VERSION_FILE)
            val version = versionFile.takeIf { it.exists() }?.readText()?.trim()?.ifBlank { null }
                ?: DEFAULT_DOWNLOADED_VERSION_LABEL
            LoadedTfliteModel(wrapFile(downloaded), version)
        } else {
            LoadedTfliteModel(loadBundled(), BUNDLED_VERSION_LABEL)
        }
    }

    private fun loadBundled(): ByteBuffer {
        context.assets.open(ModelConfig.MODEL_FILE_NAME).use { input ->
            val bytes = input.readBytes()
            return ByteBuffer.allocateDirect(bytes.size).apply {
                order(ByteOrder.nativeOrder())
                put(bytes)
                rewind()
            }
        }
    }

    private fun wrapFile(file: File): ByteBuffer {
        file.inputStream().use { input ->
            val bytes = input.readBytes()
            return ByteBuffer.allocateDirect(bytes.size).apply {
                order(ByteOrder.nativeOrder())
                put(bytes)
                rewind()
            }
        }
    }

    companion object {
        const val BUNDLED_VERSION_LABEL = "bundled-1.0"
        const val MODEL_DIR = "ml_models"
        const val DOWNLOADED_MODEL_FILE = "cropguard_remote.tflite"
        const val VERSION_FILE = "cropguard_remote.version"
        const val DEFAULT_DOWNLOADED_VERSION_LABEL = "downloaded-1.0"
        private const val MIN_BYTES = 1024L
    }
}
