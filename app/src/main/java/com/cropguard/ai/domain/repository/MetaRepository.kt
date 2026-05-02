package com.cropguard.ai.domain.repository

import com.cropguard.ai.domain.model.Tip

/**
 * Repository for metadata from the backend (tips, model version).
 */
interface MetaRepository {

    suspend fun getTips(): List<Tip>
    suspend fun getModelVersion(): String
}
