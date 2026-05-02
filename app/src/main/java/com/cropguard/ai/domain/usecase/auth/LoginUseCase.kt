package com.cropguard.ai.domain.usecase.auth

import com.cropguard.ai.domain.model.AuthTokens
import com.cropguard.ai.domain.model.User
import com.cropguard.ai.domain.repository.AuthRepository

/**
 * Use case for logging in a user with email and password.
 */
class LoginUseCase(
    private val authRepository: AuthRepository
) {

    /**
     * Attempts to log in and returns the authenticated user and tokens.
     */
    suspend operator fun invoke(email: String, password: String): Pair<User, AuthTokens> {
        return authRepository.login(email = email, password = password)
    }
}

