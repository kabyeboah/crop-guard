package com.cropguard.ai.domain.model

/**
 * Domain model representing a stored scan result.
 */
data class ScanResult(
    val id: Long,
    val cropType: String,
    val diseaseName: String,
    val severity: String,
    val confidence: Double,
    val timestampMillis: Long,
    val imagePath: String,
    val isHealthy: Boolean,
    /** Top model outputs at scan time. */
    val topPredictions: List<Prediction> = emptyList(),
    /** TFLite / delivery version at scan time. */
    val modelVersion: String = "bundled-1.0"
)
