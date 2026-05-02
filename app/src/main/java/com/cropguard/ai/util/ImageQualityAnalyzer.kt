package com.cropguard.ai.util

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.max
import kotlin.math.min

/**
 * Lightweight pre-scan checks: Laplacian variance (blur proxy), mean luminance, minimum resolution.
 */
object ImageQualityAnalyzer {

    private const val ANALYSIS_MAX_SIDE = 320
    private const val MIN_SHORT_SIDE_PX = 160
    private const val MIN_LAPLACIAN_VARIANCE = 38.0
    private const val MIN_MEAN_LUMINANCE = 0.11
    private const val MAX_MEAN_LUMINANCE = 0.90

    fun analyze(bitmap: Bitmap): ImageQualityResult {
        val w = bitmap.width
        val h = bitmap.height
        val shortSide = min(w, h)
        if (shortSide < MIN_SHORT_SIDE_PX) {
            return ImageQualityResult(false, ImageQualityIssue.TooSmall)
        }

        val scaled = scaleForAnalysis(bitmap)
        val gray = toGrayscale(scaled)
        if (scaled !== bitmap && !scaled.isRecycled) {
            scaled.recycle()
        }

        val height = gray.size
        val width = gray[0].size
        val meanLum = meanLuminance(gray, width, height)
        if (meanLum < MIN_MEAN_LUMINANCE) {
            return ImageQualityResult(false, ImageQualityIssue.TooDark)
        }
        if (meanLum > MAX_MEAN_LUMINANCE) {
            return ImageQualityResult(false, ImageQualityIssue.TooBright)
        }

        val lapVar = laplacianVariance(gray, width, height)
        if (lapVar < MIN_LAPLACIAN_VARIANCE) {
            return ImageQualityResult(false, ImageQualityIssue.Blurry)
        }

        return ImageQualityResult(true, null)
    }

    /**
     * Non-blocking quality hints for preview UI (lighting / focus / leaf coverage).
     */
    fun previewScanQuality(bitmap: Bitmap): ScanPreviewQuality {
        val w = bitmap.width
        val h = bitmap.height
        val shortSide = min(w, h)
        val scaled = scaleForAnalysis(bitmap)
        val gray = toGrayscale(scaled)
        val gh = gray.size
        val gw = gray[0].size
        val meanLum = meanLuminance(gray, gw, gh)
        val lapVar = laplacianVariance(gray, gw, gh)
        if (scaled !== bitmap && !scaled.isRecycled) {
            scaled.recycle()
        }

        val lighting = when {
            meanLum < 0.12 || meanLum > 0.92 -> PreviewQualityBand.POOR
            meanLum in 0.15..0.82 -> PreviewQualityBand.GOOD
            else -> PreviewQualityBand.FAIR
        }
        val focus = when {
            lapVar < 28.0 -> PreviewQualityBand.POOR
            lapVar >= 65.0 -> PreviewQualityBand.GOOD
            else -> PreviewQualityBand.FAIR
        }
        val coverage = when {
            shortSide < 280 -> PreviewQualityBand.POOR
            shortSide < 480 -> PreviewQualityBand.FAIR
            else -> PreviewQualityBand.GOOD
        }
        return ScanPreviewQuality(lighting, focus, coverage)
    }

    private fun scaleForAnalysis(bitmap: Bitmap): Bitmap {
        val longest = max(bitmap.width, bitmap.height)
        if (longest <= ANALYSIS_MAX_SIDE) return bitmap
        val scale = ANALYSIS_MAX_SIDE.toFloat() / longest
        val tw = max(1, (bitmap.width * scale).toInt())
        val th = max(1, (bitmap.height * scale).toInt())
        return Bitmap.createScaledBitmap(bitmap, tw, th, true)
    }

    private fun toGrayscale(bitmap: Bitmap): Array<IntArray> {
        val w = bitmap.width
        val h = bitmap.height
        val gray = Array(h) { IntArray(w) }
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        var i = 0
        for (y in 0 until h) {
            for (x in 0 until w) {
                val c = pixels[i++]
                val r = Color.red(c)
                val g = Color.green(c)
                val b = Color.blue(c)
                gray[y][x] = ((0.299 * r + 0.587 * g + 0.114 * b).toInt()).coerceIn(0, 255)
            }
        }
        return gray
    }

    private fun meanLuminance(gray: Array<IntArray>, width: Int, height: Int): Double {
        var sum = 0.0
        for (y in 0 until height) {
            for (x in 0 until width) {
                sum += gray[y][x] / 255.0
            }
        }
        return sum / (width * height).toDouble()
    }

    private fun laplacianVariance(gray: Array<IntArray>, width: Int, height: Int): Double {
        if (width < 3 || height < 3) return 0.0
        var sum = 0.0
        var sumSq = 0.0
        var count = 0
        for (y in 1 until height - 1) {
            for (x in 1 until width - 1) {
                val center = gray[y][x]
                val lap = (
                    gray[y - 1][x] + gray[y + 1][x] +
                        gray[y][x - 1] + gray[y][x + 1] -
                        4 * center
                    ).toDouble()
                sum += lap
                sumSq += lap * lap
                count++
            }
        }
        if (count == 0) return 0.0
        val mean = sum / count
        return (sumSq / count) - mean * mean
    }
}

data class ImageQualityResult(
    val isAcceptable: Boolean,
    val issue: ImageQualityIssue?
)

enum class ImageQualityIssue {
    Blurry,
    TooDark,
    TooBright,
    TooSmall
}

enum class PreviewQualityBand {
    GOOD,
    FAIR,
    POOR
}

data class ScanPreviewQuality(
    val lighting: PreviewQualityBand,
    val focus: PreviewQualityBand,
    val coverage: PreviewQualityBand
)
