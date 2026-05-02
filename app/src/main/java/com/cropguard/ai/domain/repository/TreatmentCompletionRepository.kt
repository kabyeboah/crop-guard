package com.cropguard.ai.domain.repository

import kotlinx.coroutines.flow.Flow

interface TreatmentCompletionRepository {
    fun observeCompletedScanIds(userId: String): Flow<Set<Long>>
    suspend fun setCompleted(userId: String, scanId: Long, completed: Boolean)
}
