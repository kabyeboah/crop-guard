package com.cropguard.ai.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cropguard.ai.data.local.entity.TreatmentCompletionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TreatmentCompletionDao {

    @Query(
        "SELECT scanId FROM treatment_completions WHERE userId = :userId AND completed = 1",
    )
    fun observeCompletedScanIds(userId: String): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TreatmentCompletionEntity)
}
