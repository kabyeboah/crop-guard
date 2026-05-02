package com.cropguard.ai.domain.usecase.auth

import com.cropguard.ai.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use case that exposes whether the current session is still valid.
 */
class CheckSessionTimeoutUseCase(
    private val authRepository: AuthRepository
) {

    /**
     * Observes session validity given a timeout window in milliseconds.
     */
    operator fun invoke(timeoutMillis: Long): Flow<Boolean> {
        return authRepository.isSessionValid(timeoutMillis = timeoutMillis)
    }
}

