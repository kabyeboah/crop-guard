package com.cropguard.ai.domain.usecase.scan

import com.cropguard.ai.domain.model.ClassificationResult
import com.cropguard.ai.domain.repository.ModelConfigRepository
import com.cropguard.ai.domain.repository.ScanRepository

/**
 * Use case for running the ML model on a crop image and applying Remote Config confidence threshold.
 */
class ClassifyCropImageUseCase(
    private val scanRepository: ScanRepository,
    private val modelConfigRepository: ModelConfigRepository
) {

    /**
     * Classifies the provided image bytes (e.g. JPEG) and returns a structured result.
     */
    suspend operator fun invoke(imageBytes: ByteArray): ClassificationResult {
        return when (val raw = scanRepository.classify(imageBytes = imageBytes)) {
            is ClassificationResult.Success -> {
                val top = raw.predictions.firstOrNull()?.probability ?: 0f
                val threshold = modelConfigRepository.scanConfidenceThreshold().toFloat()
                if (top < threshold) {
                    ClassificationResult.LowConfidence(raw.predictions, raw.modelVersion)
                } else {
                    raw
                }
            }
            else -> raw
        }
    }
}
