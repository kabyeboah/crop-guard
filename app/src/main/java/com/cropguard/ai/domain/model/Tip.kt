package com.cropguard.ai.domain.model

/**
 * Domain model for a crop care tip from the backend.
 */
data class Tip(
    val id: String,
    val title: String,
    val body: String
)
