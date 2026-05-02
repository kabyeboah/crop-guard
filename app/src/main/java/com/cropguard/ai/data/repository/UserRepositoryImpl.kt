package com.cropguard.ai.data.repository

import com.cropguard.ai.data.local.preferences.SessionPreferencesDataSource
import com.cropguard.ai.data.local.dao.ScanDao
import com.cropguard.ai.data.local.dao.UserDao
import com.cropguard.ai.data.local.entity.UserEntity
import com.cropguard.ai.domain.model.User
import com.cropguard.ai.domain.model.UserStats
import com.cropguard.ai.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi

/**
 * Implementation of [UserRepository] using Room.
 */
class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val scanDao: ScanDao,
    private val sessionPreferences: SessionPreferencesDataSource
) : UserRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeUser(): Flow<User?> = sessionPreferences.currentUserId.flatMapLatest { id ->
        if (id != null) userDao.observeUser(id) else flowOf(null)
    }.map { it?.toDomain() }

    override suspend fun saveUser(user: User) {
        val existing = userDao.getUserById(user.id)
        userDao.upsertUser(
            UserEntity(
                id = user.id,
                name = user.name,
                email = user.email,
                phone = user.phone,
                totalScans = existing?.totalScans ?: 0,
                healthyScans = existing?.healthyScans ?: 0,
                diseasedScans = existing?.diseasedScans ?: 0,
                warningScans = existing?.warningScans ?: 0,
                farmName = user.farmName ?: existing?.farmName,
                farmLocation = user.farmLocation ?: existing?.farmLocation,
                cropTypesGrown = user.cropTypesGrown ?: existing?.cropTypesGrown,
                avatarUri = user.avatarUri ?: existing?.avatarUri
            )
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeUserStats(): Flow<UserStats> {
        return sessionPreferences.currentUserId.flatMapLatest { userId ->
            if (userId.isNullOrBlank()) {
                flowOf(
                    UserStats(
                        totalScans = 0,
                        healthyScans = 0,
                        diseasedScans = 0,
                        warningScans = 0,
                    ),
                )
            } else {
                scanDao.getAllScansByUser(userId).map { list ->
                    val total = list.size
                    val healthy = list.count { it.diseaseName.contains("healthy", ignoreCase = true) }
                    val diseased = list.count { it.severity.equals("diseased", ignoreCase = true) }
                    val warning = list.count { it.severity.equals("warning", ignoreCase = true) }
                    UserStats(
                        totalScans = total,
                        healthyScans = healthy,
                        diseasedScans = diseased,
                        warningScans = warning
                    )
                }
            }
        }
    }

    private fun UserEntity.toDomain(): User = User(
        id = id,
        name = name,
        email = email,
        phone = phone,
        farmName = farmName,
        farmLocation = farmLocation,
        cropTypesGrown = cropTypesGrown,
        avatarUri = avatarUri
    )
}
