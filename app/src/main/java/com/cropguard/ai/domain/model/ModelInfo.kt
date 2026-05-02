package com.cropguard.ai.domain.model

/**
 * Domain model describing the ML model metadata.
 */
data class ModelInfo(
    val version: String,
    val releasedAtMillis: Long
)

