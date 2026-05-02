package com.cropguard.ai.domain.model

/**
 * Domain model representing high-level scan statistics for a user.
 */
data class UserStats(
    val totalScans: Int,
    val healthyScans: Int,
    val diseasedScans: Int,
    val warningScans: Int
)

