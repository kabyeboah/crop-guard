package com.cropguard.ai.data.repository

import com.cropguard.ai.data.local.dao.CommunityDao
import com.cropguard.ai.data.local.entity.CommunityPostEntity
import com.cropguard.ai.domain.model.CommunityPost
import com.cropguard.ai.domain.repository.CommunityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommunityRepositoryImpl @Inject constructor(
    private val communityDao: CommunityDao,
) : CommunityRepository {

    override fun observePosts(userId: String): Flow<List<CommunityPost>> =
        communityDao.observeByUser(userId)
            .onStart {
                ensureSeedPostsIfEmpty(userId)
            }
            .map { list -> list.map { it.toDomain() } }

    override suspend fun addPost(userId: String, post: CommunityPost) {
        communityDao.insert(
            CommunityPostEntity(
                id = post.id,
                userId = userId,
                author = post.author,
                title = post.title,
                body = post.body,
                tag = post.tag,
                createdAtMillis = System.currentTimeMillis(),
                synced = false,
            ),
        )
    }

    override suspend fun ensureSeedPostsIfEmpty(userId: String) {
        if (communityDao.countForUser(userId) > 0) return
        val now = System.currentTimeMillis()
        listOf(
            CommunityPostEntity(
                id = "seed_p1",
                userId = userId,
                author = "Ama K.",
                title = "Tomato leaf spotting after rain",
                body = "Has anyone managed early blight this week in humid fields?",
                tag = "Tomato",
                createdAtMillis = now - 86_400_000L,
                synced = false,
            ),
            CommunityPostEntity(
                id = "seed_p2",
                userId = userId,
                author = "Kojo A.",
                title = "Cassava mosaic symptoms",
                body = "Sharing photos helped me confirm mosaic quickly and isolate affected rows.",
                tag = "Cassava",
                createdAtMillis = now - 172_800_000L,
                synced = false,
            ),
        ).forEach { communityDao.insert(it) }
    }

    private fun CommunityPostEntity.toDomain() = CommunityPost(
        id = id,
        author = author,
        title = title,
        body = body,
        tag = tag,
    )
}
