package com.cropguard.ai.domain.usecase.auth

import com.cropguard.ai.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Updates the last-active timestamp for session timeout calculation.
 * Call when the app comes to foreground or on meaningful user actions.
 */
class MarkSessionActiveUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke() {
        authRepository.markUserActive()
    }
}
