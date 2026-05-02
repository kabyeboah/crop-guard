package com.cropguard.ai.domain.model

/**
 * Outcome of running the on-device disease classifier (and optional Remote Config threshold in the use case).
 * Never fabricates probabilities when the model fails; use [ModelNotAvailable] or [Error] instead.
 */
sealed class ClassificationResult {

    data class Success(
        val predictions: List<Prediction>,
        /** Bundled label, e.g. [bundled-1.0], or remote hash-based id after download. */
        val modelVersion: String
    ) : ClassificationResult()

    /**
     * Top prediction is below the configured [com.cropguard.ai.domain.repository.ModelConfigRepository.scanConfidenceThreshold].
     */
    data class LowConfidence(
        val predictions: List<Prediction>,
        val modelVersion: String
    ) : ClassificationResult()

    data object ModelNotAvailable : ClassificationResult()

    data class Error(val message: String) : ClassificationResult()
}
