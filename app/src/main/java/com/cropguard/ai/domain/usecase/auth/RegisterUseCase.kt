package com.cropguard.ai.domain.usecase.auth

import com.cropguard.ai.domain.model.AuthTokens
import com.cropguard.ai.domain.model.User
import com.cropguard.ai.domain.repository.AuthRepository

/**
 * Use case for registering a new user.
 */
class RegisterUseCase(
    private val authRepository: AuthRepository
) {

    /**
     * Registers a user and returns the created user and tokens.
     */
    suspend operator fun invoke(
        name: String,
        email: String,
        phone: String?,
        password: String
    ): Pair<User, AuthTokens> {
        return authRepository.register(
            name = name,
            email = email,
            phone = phone,
            password = password
        )
    }
}

