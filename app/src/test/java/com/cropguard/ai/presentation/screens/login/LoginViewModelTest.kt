package com.cropguard.ai.presentation.screens.login

import com.cropguard.ai.domain.model.AuthTokens
import com.cropguard.ai.domain.model.User
import com.cropguard.ai.domain.repository.AuthRepository
import com.cropguard.ai.domain.usecase.auth.LoginUseCase
import com.cropguard.ai.util.validation.InputSanitizer
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var loginUseCase: LoginUseCase
    private lateinit var inputSanitizer: InputSanitizer
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        kotlinx.coroutines.Dispatchers.setMain(testDispatcher)
        loginUseCase = mockk()
        inputSanitizer = InputSanitizer()
        authRepository = mockk()
        viewModel = LoginViewModel(loginUseCase, inputSanitizer, authRepository)
    }

    @Test
    fun initialState_hasEmptyEmailAndPassword() = runTest {
        assertEquals("", viewModel.uiState.value.email)
        assertEquals("", viewModel.uiState.value.password)
        assertNull(viewModel.uiState.value.errorMessageRes)
    }

    @Test
    fun onEmailChanged_updatesState() = runTest {
        viewModel.onEmailChanged("a@b.com")
        assertEquals("a@b.com", viewModel.uiState.value.email)
    }

    @Test
    fun onLoginClicked_withShortPassword_setsError() = runTest {
        viewModel.onEmailChanged("a@b.com")
        viewModel.onPasswordChanged("short")
        var navigated = false
        viewModel.onLoginClicked(onSuccess = { navigated = true })
        advanceUntilIdle()
        assertEquals(false, navigated)
        assertEquals(com.cropguard.ai.R.string.auth_error_password_short, viewModel.uiState.value.errorMessageRes)
    }

    @Test
    fun onLoginClicked_success_callsUseCaseAndInvokesCallback() = runTest {
        coEvery { loginUseCase(any(), any()) } returns (User("1", "N", "a@b.com", null) to AuthTokens("a", "r"))
        viewModel.onEmailChanged("a@b.com")
        viewModel.onPasswordChanged("password123")
        var navigated = false
        viewModel.onLoginClicked(onSuccess = { navigated = true })
        advanceUntilIdle()
        assertEquals(true, navigated)
    }
}
