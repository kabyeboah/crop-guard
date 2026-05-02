package com.cropguard.ai.data.repository

import com.cropguard.ai.data.local.dao.TreatmentCompletionDao
import com.cropguard.ai.data.local.entity.TreatmentCompletionEntity
import com.cropguard.ai.domain.repository.TreatmentCompletionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TreatmentCompletionRepositoryImpl @Inject constructor(
    private val dao: TreatmentCompletionDao,
) : TreatmentCompletionRepository {

    override fun observeCompletedScanIds(userId: String): Flow<Set<Long>> =
        dao.observeCompletedScanIds(userId).map { it.toSet() }

    override suspend fun setCompleted(userId: String, scanId: Long, completed: Boolean) {
        dao.upsert(
            TreatmentCompletionEntity(
                userId = userId,
                scanId = scanId,
                completed = completed,
            ),
        )
    }
}
