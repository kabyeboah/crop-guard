package com.cropguard.ai.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cropguard.ai.data.local.entity.CommunityPostEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommunityDao {

    @Query(
        "SELECT * FROM community_posts WHERE userId = :userId ORDER BY createdAtMillis DESC",
    )
    fun observeByUser(userId: String): Flow<List<CommunityPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CommunityPostEntity)

    @Query("SELECT COUNT(*) FROM community_posts WHERE userId = :userId")
    suspend fun countForUser(userId: String): Int
}
