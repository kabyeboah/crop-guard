package com.cropguard.ai.data.repository

import com.cropguard.ai.core.utils.ModelConfig
import com.cropguard.ai.domain.repository.ModelConfigRepository
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ModelConfigRepositoryImpl @Inject constructor(
    private val remoteConfig: FirebaseRemoteConfig
) : ModelConfigRepository {

    init {
        val settings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(MIN_FETCH_INTERVAL_SEC)
            .build()
        remoteConfig.setConfigSettingsAsync(settings)
        remoteConfig.setDefaultsAsync(
            mapOf(
                KEY_SCAN_CONFIDENCE_THRESHOLD to ModelConfig.CONFIDENCE_THRESHOLD.toDouble(),
                KEY_MIN_MODEL_VERSION to DEFAULT_MIN_MODEL_VERSION,
                KEY_MAX_GUEST_SCANS to DEFAULT_MAX_GUEST_SCANS.toLong(),
                KEY_FEATURE_WEATHER to true,
                KEY_FEATURE_COMMUNITY to false,
                KEY_FEATURE_HEAT_MAP to false
            )
        )
    }

    override suspend fun refresh(): Boolean = try {
        remoteConfig.fetchAndActivate().await()
    } catch (_: Exception) {
        false
    }

    override fun scanConfidenceThreshold(): Double =
        remoteConfig.getDouble(KEY_SCAN_CONFIDENCE_THRESHOLD).coerceIn(0.05, 0.99)

    override fun minModelVersion(): String =
        remoteConfig.getString(KEY_MIN_MODEL_VERSION).ifBlank { DEFAULT_MIN_MODEL_VERSION }

    override fun maxGuestScans(): Int =
        remoteConfig.getLong(KEY_MAX_GUEST_SCANS).toInt().coerceAtLeast(1)

    override fun featureWeatherEnabled(): Boolean = remoteConfig.getBoolean(KEY_FEATURE_WEATHER)

    override fun featureCommunityEnabled(): Boolean = remoteConfig.getBoolean(KEY_FEATURE_COMMUNITY)

    override fun featureHeatMapEnabled(): Boolean = remoteConfig.getBoolean(KEY_FEATURE_HEAT_MAP)

    private companion object {
        const val KEY_SCAN_CONFIDENCE_THRESHOLD = "scan_confidence_threshold"
        const val KEY_MIN_MODEL_VERSION = "min_model_version"
        const val KEY_MAX_GUEST_SCANS = "max_guest_scans"
        const val KEY_FEATURE_WEATHER = "feature_weather_enabled"
        const val KEY_FEATURE_COMMUNITY = "feature_community_enabled"
        const val KEY_FEATURE_HEAT_MAP = "feature_heat_map_enabled"

        const val DEFAULT_MIN_MODEL_VERSION = "bundled-1.0"
        const val DEFAULT_MAX_GUEST_SCANS = 5L
        const val MIN_FETCH_INTERVAL_SEC = 3600L
    }
}
