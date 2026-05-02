package com.cropguard.ai.presentation.screens.login

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.R
import com.cropguard.ai.domain.repository.AuthRepository
import com.cropguard.ai.domain.usecase.auth.LoginUseCase
import com.cropguard.ai.util.validation.InputSanitizer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state for the login screen.
 */
sealed class LoginUiState {
    data class Content(
        val email: String = "",
        val password: String = "",
        val isLoading: Boolean = false,
        @StringRes val errorMessageRes: Int? = null
    ) : LoginUiState()
}

/**
 * ViewModel for the login screen using StateFlow-based UI state.
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val inputSanitizer: InputSanitizer,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")

    private val _uiState: MutableStateFlow<LoginUiState.Content> =
        MutableStateFlow(LoginUiState.Content())
    val uiState: StateFlow<LoginUiState.Content> = _uiState

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = inputSanitizer.sanitizeText(value)) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value) }
    }

    fun onLoginClicked(onSuccess: () -> Unit) {
        val current = _uiState.value
        if (!emailRegex.matches(current.email.trim())) {
            _uiState.update { it.copy(errorMessageRes = R.string.auth_error_invalid_email) }
            return
        }
        if (current.password.length < 8) {
            _uiState.update {
                it.copy(errorMessageRes = R.string.auth_error_password_short)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null) }
            try {
                loginUseCase(
                    email = current.email,
                    password = current.password
                )
                onSuccess()
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageRes = R.string.error_unexpected
                    )
                }
            }
        }
    }

    fun onGoogleIdTokenReceived(idToken: String?, onSuccess: () -> Unit) {
        if (idToken.isNullOrBlank()) {
            _uiState.update { it.copy(errorMessageRes = R.string.error_unexpected) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null) }
            try {
                authRepository.signInWithGoogle(idToken)
                onSuccess()
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageRes = R.string.error_unexpected
                    )
                }
            }
        }
    }

    fun onGuestSignInClicked(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null) }
            try {
                authRepository.signInAnonymously()
                onSuccess()
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageRes = R.string.error_unexpected
                    )
                }
            }
        }
    }
}
