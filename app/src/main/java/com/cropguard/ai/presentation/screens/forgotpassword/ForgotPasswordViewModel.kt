package com.cropguard.ai.presentation.screens.forgotpassword

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.R
import com.cropguard.ai.domain.usecase.auth.RequestPasswordResetUseCase
import com.cropguard.ai.domain.usecase.auth.ResetPasswordUseCase
import com.cropguard.ai.domain.usecase.auth.VerifyResetCodeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ForgotPasswordUiState(
    val step: ForgotStep = ForgotStep.EMAIL,
    val email: String = "",
    val otp: String = "",
    val newPassword: String = "",
    val isLoading: Boolean = false,
    @StringRes val errorMessageRes: Int? = null
)

enum class ForgotStep { EMAIL, OTP, RESET }

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val requestPasswordResetUseCase: RequestPasswordResetUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase,
    private val verifyResetCodeUseCase: VerifyResetCodeUseCase
) : ViewModel() {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")
    private val otpRegex = Regex("^[0-9]{6}$")

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState

    fun onEmailChanged(value: String) { _uiState.update { it.copy(email = value) } }
    fun onOtpChanged(value: String) { _uiState.update { it.copy(otp = value) } }
    fun onNewPasswordChanged(value: String) { _uiState.update { it.copy(newPassword = value) } }

    fun onSendCode() {
        if (!emailRegex.matches(_uiState.value.email.trim())) {
            _uiState.update { it.copy(errorMessageRes = R.string.auth_error_invalid_email) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null) }
            try {
                requestPasswordResetUseCase(_uiState.value.email)
                _uiState.update { it.copy(isLoading = false, step = ForgotStep.OTP) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessageRes = R.string.error_unexpected)
                }
            }
        }
    }

    fun onVerifyCode() {
        if (!otpRegex.matches(_uiState.value.otp.trim())) {
            _uiState.update { it.copy(errorMessageRes = R.string.auth_error_required_field) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null) }
            try {
                verifyResetCodeUseCase(_uiState.value.otp)
                _uiState.update { it.copy(isLoading = false, step = ForgotStep.RESET) }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessageRes = R.string.error_unexpected) }
            }
        }
    }

    fun onResetPassword(onDone: () -> Unit) {
        if (_uiState.value.newPassword.length < 8) {
            _uiState.update { it.copy(errorMessageRes = R.string.auth_error_password_short) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                resetPasswordUseCase(_uiState.value.email, _uiState.value.otp, _uiState.value.newPassword)
                _uiState.update { it.copy(isLoading = false) }
                onDone()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessageRes = R.string.error_unexpected)
                }
            }
        }
    }
}
