package com.cropguard.ai.domain.usecase.user

import com.cropguard.ai.domain.model.User
import com.cropguard.ai.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use case for observing the current user profile.
 */
class GetUserProfileUseCase(
    private val userRepository: UserRepository
) {

    /**
     * Returns a flow of the current [User], or null if not logged in.
     */
    operator fun invoke(): Flow<User?> {
        return userRepository.observeUser()
    }
}

