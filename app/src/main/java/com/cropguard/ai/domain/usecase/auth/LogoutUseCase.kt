package com.cropguard.ai.domain.usecase.auth

import com.cropguard.ai.domain.repository.AuthRepository

/**
 * Use case for logging out the current user.
 */
class LogoutUseCase(
    private val authRepository: AuthRepository
) {

    /**
     * Clears authentication state.
     */
    suspend operator fun invoke() {
        authRepository.logout()
    }
}

