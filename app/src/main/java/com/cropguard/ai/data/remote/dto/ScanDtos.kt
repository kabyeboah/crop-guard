package com.cropguard.ai.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO representing a scan upload request.
 */
data class ScanUploadRequestDto(
    @SerializedName("cropType") val cropType: String,
    @SerializedName("diseaseName") val diseaseName: String,
    @SerializedName("severity") val severity: String,
    @SerializedName("confidence") val confidence: Double,
    @SerializedName("timestampMillis") val timestampMillis: Long,
    @SerializedName("metadata") val metadata: Map<String, Any?>
)

/**
 * DTO representing a scan upload response.
 */
data class ScanUploadResponseDto(
    @SerializedName("remoteId") val remoteId: String
)

/**
 * DTO representing a tip for display on the home screen.
 */
data class TipDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("body") val body: String
)

/**
 * DTO representing model version metadata from backend.
 */
data class ModelVersionDto(
    @SerializedName("version") val version: String,
    @SerializedName("releasedAtMillis") val releasedAtMillis: Long
)

