package com.cropguard.ai.domain.repository

import com.cropguard.ai.domain.model.CommunityPost
import kotlinx.coroutines.flow.Flow

interface CommunityRepository {
    fun observePosts(userId: String): Flow<List<CommunityPost>>
    suspend fun addPost(userId: String, post: CommunityPost)
    suspend fun ensureSeedPostsIfEmpty(userId: String)
}
