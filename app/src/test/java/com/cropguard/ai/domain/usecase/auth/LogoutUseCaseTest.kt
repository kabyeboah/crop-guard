package com.cropguard.ai.domain.usecase.auth

import com.cropguard.ai.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class LogoutUseCaseTest {

    private lateinit var authRepository: AuthRepository
    private lateinit var logoutUseCase: LogoutUseCase

    @Before
    fun setup() {
        authRepository = mockk(relaxUnitFun = true)
        logoutUseCase = LogoutUseCase(authRepository)
    }

    @Test
    fun invoke_callsRepositoryLogout() = runTest {
        coEvery { authRepository.logout() } returns Unit

        logoutUseCase()

        coVerify(exactly = 1) { authRepository.logout() }
    }
}
