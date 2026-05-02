package com.cropguard.ai.domain.usecase.auth

import com.cropguard.ai.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Requests a password reset code for the given email.
 */
class RequestPasswordResetUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String) {
        authRepository.requestPasswordReset(email)
    }
}
