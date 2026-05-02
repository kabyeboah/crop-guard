package com.cropguard.ai.domain.repository

/**
 * Remote Config-backed scan/ML and feature flags. Values are cached after [refresh].
 */
interface ModelConfigRepository {

    /**
     * Fetches and activates Remote Config. Returns whether activation succeeded.
     */
    suspend fun refresh(): Boolean

    fun scanConfidenceThreshold(): Double

    fun minModelVersion(): String

    fun maxGuestScans(): Int

    fun featureWeatherEnabled(): Boolean

    fun featureCommunityEnabled(): Boolean

    fun featureHeatMapEnabled(): Boolean
}
