package com.cropguard.ai.data.usecase.scan

import android.graphics.Bitmap
import com.cropguard.ai.util.ImageQualityAnalyzer
import com.cropguard.ai.util.ImageQualityResult
import javax.inject.Inject

/**
 * Validates capture quality (blur, lighting, resolution) before running classification.
 */
class AnalyzeImageQualityUseCase @Inject constructor() {
    operator fun invoke(bitmap: Bitmap): ImageQualityResult = ImageQualityAnalyzer.analyze(bitmap)
}
