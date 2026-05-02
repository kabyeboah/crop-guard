package com.cropguard.ai.domain.repository

import com.cropguard.ai.domain.model.User
import com.cropguard.ai.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for user profile and statistics.
 */
interface UserRepository {

    /**
     * Observes the current user profile.
     */
    fun observeUser(): Flow<User?>

    /**
     * Persists or updates the current user profile.
     */
    suspend fun saveUser(user: User)

    /**
     * Observes aggregate user scan statistics.
     */
    fun observeUserStats(): Flow<UserStats>
}

