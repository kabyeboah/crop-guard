package com.cropguard.ai.domain.usecase.auth

import com.cropguard.ai.domain.model.AuthTokens
import com.cropguard.ai.domain.model.User
import com.cropguard.ai.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LoginUseCaseTest {

    private lateinit var authRepository: AuthRepository
    private lateinit var loginUseCase: LoginUseCase

    @Before
    fun setup() {
        authRepository = mockk()
        loginUseCase = LoginUseCase(authRepository)
    }

    @Test
    fun invoke_callsRepositoryAndReturnsUserAndTokens() = runTest {
        val user = User("1", "Test", "test@test.com", null)
        val tokens = AuthTokens("access", "refresh")
        coEvery { authRepository.login(any(), any()) } returns (user to tokens)

        val result = loginUseCase("test@test.com", "hashed")

        assertEquals(user, result.first)
        assertEquals(tokens, result.second)
        coVerify(exactly = 1) { authRepository.login("test@test.com", "hashed") }
    }
}
