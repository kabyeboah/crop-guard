package com.cropguard.ai.domain.usecase.auth

import com.cropguard.ai.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Resets password using the OTP sent to the email.
 */
class ResetPasswordUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, otp: String, newPassword: String) {
        authRepository.resetPassword(email, otp, newPassword)
    }
}
