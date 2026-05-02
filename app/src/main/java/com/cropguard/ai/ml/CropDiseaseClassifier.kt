package com.cropguard.ai.ml

import android.content.Context
import android.graphics.Bitmap
import androidx.annotation.RawRes
import com.cropguard.ai.R
import com.cropguard.ai.core.utils.ModelConfig
import com.cropguard.ai.data.image.BitmapDecodeUtils
import com.cropguard.ai.data.ml.TfliteModelReloadSignal
import com.cropguard.ai.data.ml.TfliteModelSource
import com.cropguard.ai.domain.model.ClassificationResult
import com.cropguard.ai.domain.model.Prediction
import com.cropguard.ai.util.AppLogger
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.perf.FirebasePerformance
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.gpu.GpuDelegate
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.ByteBuffer

/**
 * TensorFlow Lite-based classifier for crop diseases.
 *
 * Loads the TFLite model from [TfliteModelSource] (downloaded file or bundled asset), runs inference
 * with GPU acceleration when available, and returns structured [ClassificationResult] values.
 */
class CropDiseaseClassifier(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher,
    private val tfliteModelSource: TfliteModelSource,
    private val reloadSignal: TfliteModelReloadSignal
) {

    private val mutex = Mutex()
    private var interpreter: Interpreter? = null
    private var gpuDelegate: GpuDelegate? = null

    @Volatile
    private var modelLoadFailed: Boolean = false

    @Volatile
    private var loadedReloadGeneration: Int = -1

    @Volatile
    private var activeModelVersionLabel: String = ""

    private val labels: List<String> by lazy { loadLabels(R.raw.labels) }

    /** Reused each inference to avoid allocating large tensors on every scan. */
    private val inputTensor = Array(1) {
        Array(ModelConfig.INPUT_SIZE) {
            Array(ModelConfig.INPUT_SIZE) {
                FloatArray(3)
            }
        }
    }

    private val outputTensor = Array(1) { FloatArray(OUTPUT_CLASSES) }

    /**
     * Loads the TensorFlow Lite model if it has not been loaded yet.
     */
    suspend fun loadModel() {
        mutex.withLock {
            loadModelLocked()
        }
    }

    private suspend fun loadModelLocked() {
        if (interpreter != null && loadedReloadGeneration == reloadSignal.currentGeneration()) {
            return
        }
        if (interpreter != null) {
            closeInterpreterUnsafe()
        }
        if (modelLoadFailed && loadedReloadGeneration == reloadSignal.currentGeneration()) {
            return
        }
        modelLoadFailed = false

        val trace = FirebasePerformance.getInstance().newTrace(TRACE_LOAD_MODEL)
        trace.start()

        val loaded = try {
            withContext(ioDispatcher) { tfliteModelSource.loadModelBuffer() }
        } catch (e: Exception) {
            modelLoadFailed = true
            AppLogger.e("TFLite model buffer load failed", e)
            trace.stop()
            FirebaseCrashlytics.getInstance().apply {
                log("model_load_failure")
                recordException(e)
            }
            return
        }

        activeModelVersionLabel = loaded.versionLabel
        val byteBuffer = loaded.buffer

        val options = Interpreter.Options()
        try {
            gpuDelegate = GpuDelegate()
            options.addDelegate(gpuDelegate)
        } catch (t: Throwable) {
            gpuDelegate = null
            AppLogger.e("GpuDelegate init failed, using CPU", t)
        }
        options.setNumThreads(THREAD_COUNT)

        try {
            interpreter = Interpreter(byteBuffer, options)
            loadedReloadGeneration = reloadSignal.currentGeneration()
            trace.putAttribute("model_version", activeModelVersionLabel)
            trace.stop()
        } catch (t: Throwable) {
            modelLoadFailed = true
            interpreter = null
            gpuDelegate?.close()
            gpuDelegate = null
            trace.stop()
            FirebaseCrashlytics.getInstance().apply {
                setCustomKey("model_version", activeModelVersionLabel)
                recordException(t)
            }
            AppLogger.e("Interpreter creation failed", t)
        }
    }

    /**
     * Classifies image bytes (e.g. JPEG) and returns [ClassificationResult].
     */
    suspend fun classify(imageBytes: ByteArray): ClassificationResult {
        return withContext(ioDispatcher) {
            val trace = FirebasePerformance.getInstance().newTrace(TRACE_CLASSIFY)
            trace.start()

            val decoded = BitmapDecodeUtils.decodeSampledFromByteArray(imageBytes)
                ?: run {
                    trace.stop()
                    return@withContext ClassificationResult.Error("Could not decode image")
                }

            mutex.withLock {
                if (interpreter == null ||
                    loadedReloadGeneration != reloadSignal.currentGeneration()
                ) {
                    modelLoadFailed = false
                    loadModelLocked()
                }

                val safeInterpreter = interpreter
                if (safeInterpreter == null) {
                    decoded.recycle()
                    trace.stop()
                    if (modelLoadFailed) {
                        ClassificationResult.ModelNotAvailable
                    } else {
                        ClassificationResult.Error("Model not loaded")
                    }
                } else {
                    val resized = ClassifierImagePreprocessor.resizeToModelInput(decoded)
                    if (resized != decoded) decoded.recycle()

                    try {
                        ClassifierImagePreprocessor.fillInputTensor(resized, inputTensor)
                        safeInterpreter.run(inputTensor, outputTensor)
                        resized.recycle()

                        val probabilities = softmax(outputTensor[0])
                        val indexed = probabilities.mapIndexed { index, prob -> index to prob }
                        val top3 = indexed.sortedByDescending { it.second }.take(3)
                        val version = activeModelVersionLabel.ifBlank { "unknown" }

                        trace.putAttribute("model_version", version)
                        trace.stop()

                        ClassificationResult.Success(
                            top3.map { (index, prob) ->
                                Prediction(
                                    label = labels.getOrNull(index) ?: "Class $index",
                                    probability = prob
                                )
                            },
                            modelVersion = version
                        )
                    } catch (t: Throwable) {
                        if (!resized.isRecycled) resized.recycle()
                        trace.stop()
                        AppLogger.e("TFLite inference failed", t)
                        FirebaseCrashlytics.getInstance().apply {
                            setCustomKey("model_version", activeModelVersionLabel)
                            log("tflite_inference_failure")
                            recordException(t)
                        }
                        ClassificationResult.Error(t.message ?: "Inference failed")
                    }
                }
            }
        }
    }

    /**
     * Releases interpreter and GPU delegate resources.
     */
    fun close() {
        val locked = mutex.tryLock()
        try {
            if (locked) {
                closeInterpreterUnsafe()
            }
        } finally {
            if (locked) {
                mutex.unlock()
            }
        }
    }

    private fun closeInterpreterUnsafe() {
        interpreter?.close()
        interpreter = null
        gpuDelegate?.close()
        gpuDelegate = null
    }

    private fun loadLabels(@RawRes resId: Int): List<String> {
        val inputStream = context.resources.openRawResource(resId)
        val json = BufferedReader(InputStreamReader(inputStream)).use { reader ->
            reader.readText()
        }
        val jsonArray = JSONArray(json)
        val labelsList = mutableListOf<String>()
        for (i in 0 until jsonArray.length()) {
            labelsList.add(jsonArray.getString(i))
        }
        return labelsList
    }

    private fun softmax(logits: FloatArray): FloatArray {
        val maxLogit = logits.maxOrNull() ?: 0f
        var sum = 0.0
        val expValues = DoubleArray(logits.size)
        for (i in logits.indices) {
            val v = kotlin.math.exp((logits[i] - maxLogit).toDouble())
            expValues[i] = v
            sum += v
        }
        val result = FloatArray(logits.size)
        if (sum == 0.0) {
            return result
        }
        for (i in logits.indices) {
            result[i] = (expValues[i] / sum).toFloat()
        }
        return result
    }

    private companion object {
        private const val OUTPUT_CLASSES = 38
        private const val THREAD_COUNT = 4
        private const val TRACE_LOAD_MODEL = "ml_load_model"
        private const val TRACE_CLASSIFY = "ml_classify"
    }
}
