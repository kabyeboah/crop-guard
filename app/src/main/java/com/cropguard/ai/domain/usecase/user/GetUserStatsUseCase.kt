package com.cropguard.ai.domain.usecase.user

import com.cropguard.ai.domain.model.UserStats
import com.cropguard.ai.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use case for observing aggregate user statistics.
 */
class GetUserStatsUseCase(
    private val userRepository: UserRepository
) {

    /**
     * Returns a flow of [UserStats].
     */
    operator fun invoke(): Flow<UserStats> {
        return userRepository.observeUserStats()
    }
}

