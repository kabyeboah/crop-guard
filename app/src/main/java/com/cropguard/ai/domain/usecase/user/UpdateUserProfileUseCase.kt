package com.cropguard.ai.domain.usecase.user

import com.cropguard.ai.domain.model.User
import com.cropguard.ai.domain.repository.AuthRepository
import com.cropguard.ai.domain.repository.UserRepository

/**
 * Use case for updating and persisting the current user profile.
 */
class UpdateUserProfileUseCase(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) {

    /**
     * Persists the given [User] locally, then merges profile fields to Firestore when online.
     */
    suspend operator fun invoke(user: User) {
        userRepository.saveUser(user)
        runCatching { authRepository.syncRemoteUserProfile(user) }
    }
}

