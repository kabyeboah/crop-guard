package com.cropguard.ai.domain.usecase.auth

import com.cropguard.ai.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Verifies that a password reset code is valid.
 */
class VerifyResetCodeUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(code: String) {
        authRepository.verifyResetCode(code)
    }
}
