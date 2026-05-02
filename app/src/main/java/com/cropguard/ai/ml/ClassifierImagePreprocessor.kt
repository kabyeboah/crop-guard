package com.cropguard.ai.ml

import android.graphics.Bitmap
import com.cropguard.ai.core.utils.ModelConfig

/**
 * Model input path: resize to [ModelConfig.INPUT_SIZE] and normalize pixels for TFLite.
 * Kept separate from [CropDiseaseClassifier] for unit testing.
 */
object ClassifierImagePreprocessor {

    fun resizeToModelInput(bitmap: Bitmap): Bitmap {
        if (bitmap.width == ModelConfig.INPUT_SIZE && bitmap.height == ModelConfig.INPUT_SIZE) {
            return bitmap
        }
        return Bitmap.createScaledBitmap(
            bitmap,
            ModelConfig.INPUT_SIZE,
            ModelConfig.INPUT_SIZE,
            true,
        )
    }

    /**
     * Fills the TFLite input tensor [into] from [bitmap] (must already be INPUT_SIZE×INPUT_SIZE).
     */
    fun fillInputTensor(
        bitmap: Bitmap,
        into: Array<Array<Array<FloatArray>>>,
    ) {
        val min = ModelConfig.NORMALIZE_MIN
        val span = ModelConfig.NORMALIZE_MAX - ModelConfig.NORMALIZE_MIN
        for (y in 0 until ModelConfig.INPUT_SIZE) {
            for (x in 0 until ModelConfig.INPUT_SIZE) {
                val pixel = bitmap.getPixel(x, y)
                val r = ((pixel shr 16) and 0xFF) / 255f
                val g = ((pixel shr 8) and 0xFF) / 255f
                val b = (pixel and 0xFF) / 255f
                into[0][y][x][0] = r * span + min
                into[0][y][x][1] = g * span + min
                into[0][y][x][2] = b * span + min
            }
        }
    }

    /**
     * Pure normalization for JVM tests (no [Bitmap]).
     */
    fun normalizeRgbChannelBytes(r: Int, g: Int, b: Int): Triple<Float, Float, Float> {
        val min = ModelConfig.NORMALIZE_MIN
        val span = ModelConfig.NORMALIZE_MAX - ModelConfig.NORMALIZE_MIN
        val rf = (r and 0xFF) / 255f
        val gf = (g and 0xFF) / 255f
        val bf = (b and 0xFF) / 255f
        return Triple(
            rf * span + min,
            gf * span + min,
            bf * span + min,
        )
    }
}
