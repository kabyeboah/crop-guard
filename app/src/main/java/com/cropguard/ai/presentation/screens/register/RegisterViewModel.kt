package com.cropguard.ai.presentation.screens.register

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.R
import com.cropguard.ai.domain.usecase.auth.RegisterUseCase
import com.cropguard.ai.util.validation.InputSanitizer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val termsAccepted: Boolean = false,
    val isLoading: Boolean = false,
    @StringRes val errorMessageRes: Int? = null
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val inputSanitizer: InputSanitizer
) : ViewModel() {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")
    private val phoneRegex = Regex("^\\+?[0-9]{7,15}$")

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState

    fun onNameChanged(value: String) { _uiState.update { it.copy(name = inputSanitizer.sanitizeText(value)) } }
    fun onEmailChanged(value: String) { _uiState.update { it.copy(email = inputSanitizer.sanitizeText(value)) } }
    fun onPhoneChanged(value: String) { _uiState.update { it.copy(phone = inputSanitizer.sanitizeText(value)) } }
    fun onPasswordChanged(value: String) { _uiState.update { it.copy(password = value) } }
    fun onTermsChanged(accepted: Boolean) { _uiState.update { it.copy(termsAccepted = accepted) } }

    fun onRegisterClicked(onSuccess: () -> Unit) {
        val s = _uiState.value
        if (s.name.isBlank()) {
            _uiState.update { it.copy(errorMessageRes = R.string.auth_error_required_field) }
            return
        }
        if (!emailRegex.matches(s.email.trim())) {
            _uiState.update { it.copy(errorMessageRes = R.string.auth_error_invalid_email) }
            return
        }
        if (s.phone.isNotBlank() && !phoneRegex.matches(s.phone.trim())) {
            _uiState.update { it.copy(errorMessageRes = R.string.auth_error_required_field) }
            return
        }
        if (s.password.length < 8) {
            _uiState.update { it.copy(errorMessageRes = R.string.auth_error_password_short) }
            return
        }
        if (!s.termsAccepted) {
            _uiState.update { it.copy(errorMessageRes = R.string.auth_error_terms_required) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null) }
            try {
                registerUseCase(name = s.name, email = s.email, phone = s.phone.ifBlank { null }, password = s.password)
                onSuccess()
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessageRes = R.string.error_unexpected) }
            }
        }
    }
}
