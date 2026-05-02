package com.cropguard.ai.data.repository

import com.cropguard.ai.data.remote.api.MetaApi
import com.cropguard.ai.domain.model.Tip
import com.cropguard.ai.domain.repository.MetaRepository
import javax.inject.Inject

/**
 * Fetches tips and model version from the backend. Returns defaults on failure.
 */
class MetaRepositoryImpl @Inject constructor(
    private val metaApi: MetaApi
) : MetaRepository {

    override suspend fun getTips(): List<Tip> = try {
        metaApi.getTips().map { dto ->
            Tip(id = dto.id, title = dto.title, body = dto.body)
        }
    } catch (_: Exception) {
        emptyList()
    }

    override suspend fun getModelVersion(): String = try {
        metaApi.getModelVersion().version
    } catch (_: Exception) {
        "1.0"
    }
}
