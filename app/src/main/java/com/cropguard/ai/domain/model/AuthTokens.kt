package com.cropguard.ai.domain.model

/**
 * Domain model representing access and refresh tokens.
 */
data class AuthTokens(
    val accessToken: String,
    val refreshToken: String
)

