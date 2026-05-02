package com.cropguard.ai.data.remote.api

import com.cropguard.ai.data.remote.dto.ModelVersionDto
import com.cropguard.ai.data.remote.dto.TipDto
import retrofit2.http.GET

/**
 * Metadata endpoints, including tips and model info.
 */
interface MetaApi {

    @GET("meta/tips")
    suspend fun getTips(): List<TipDto>

    @GET("meta/model-version")
    suspend fun getModelVersion(): ModelVersionDto
}

