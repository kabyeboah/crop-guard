package com.cropguard.ai.domain.model

/**
 * Domain model representing a single disease prediction with probability.
 */
data class Prediction(
    val label: String,
    val probability: Float
)

