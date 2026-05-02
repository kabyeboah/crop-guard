package com.cropguard.ai.domain.model

/**
 * Domain model representing an authenticated user.
 */
data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String?,
    val farmName: String? = null,
    val farmLocation: String? = null,
    val cropTypesGrown: String? = null,
    val avatarUri: String? = null
)

