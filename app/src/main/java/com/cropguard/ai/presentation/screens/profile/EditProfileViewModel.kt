package com.cropguard.ai.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.model.User
import com.cropguard.ai.domain.usecase.user.GetUserProfileUseCase
import com.cropguard.ai.domain.usecase.user.UpdateUserProfileUseCase
import com.cropguard.ai.util.validation.InputSanitizer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditProfileUiState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val farmName: String = "",
    val farmLocation: String = "",
    val cropTypesGrown: String = "",
    val avatarUri: String? = null,
    val isSaving: Boolean = false,
    val loadedUserId: String? = null
)

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val updateUserProfileUseCase: UpdateUserProfileUseCase,
    private val inputSanitizer: InputSanitizer
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState

    init {
        viewModelScope.launch {
            getUserProfileUseCase().collect { user ->
                if (user != null) {
                    _uiState.update {
                        it.copy(
                            name = user.name,
                            email = user.email,
                            phone = user.phone.orEmpty(),
                            farmName = user.farmName.orEmpty(),
                            farmLocation = user.farmLocation.orEmpty(),
                            cropTypesGrown = user.cropTypesGrown.orEmpty(),
                            avatarUri = user.avatarUri,
                            loadedUserId = user.id
                        )
                    }
                }
            }
        }
    }

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(name = inputSanitizer.sanitizeTextForEditing(value)) }
    }

    fun onPhoneChanged(value: String) {
        _uiState.update { it.copy(phone = inputSanitizer.sanitizeTextForEditing(value)) }
    }

    fun onFarmNameChanged(value: String) {
        _uiState.update { it.copy(farmName = inputSanitizer.sanitizeTextForEditing(value)) }
    }

    fun onFarmLocationChanged(value: String) {
        _uiState.update { it.copy(farmLocation = inputSanitizer.sanitizeTextForEditing(value)) }
    }

    fun onCropTypesChanged(value: String) {
        _uiState.update { it.copy(cropTypesGrown = inputSanitizer.sanitizeTextForEditing(value)) }
    }

    fun onCropTagRemoved(tag: String) {
        val current = _uiState.value.cropTypesGrown.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val next = current.filterNot { it.equals(tag, ignoreCase = true) }
        _uiState.update { it.copy(cropTypesGrown = next.joinToString(", ")) }
    }

    fun onCropTagAdded(tag: String) {
        val t = inputSanitizer.sanitizeText(tag).trim()
        if (t.isEmpty()) return
        val current = _uiState.value.cropTypesGrown.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (current.any { it.equals(t, ignoreCase = true) }) return
        _uiState.update { it.copy(cropTypesGrown = (current + t).joinToString(", ")) }
    }

    fun onAvatarPicked(uriString: String?) {
        _uiState.update { it.copy(avatarUri = uriString) }
    }

    fun onSave(onDone: () -> Unit) {
        val state = _uiState.value
        val id = state.loadedUserId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            updateUserProfileUseCase(
                User(
                    id = id,
                    name = inputSanitizer.sanitizeText(state.name),
                    email = state.email,
                    phone = inputSanitizer.sanitizeText(state.phone).ifBlank { null },
                    farmName = inputSanitizer.sanitizeText(state.farmName).ifBlank { null },
                    farmLocation = inputSanitizer.sanitizeText(state.farmLocation).ifBlank { null },
                    cropTypesGrown = inputSanitizer.sanitizeText(state.cropTypesGrown).ifBlank { null },
                    avatarUri = state.avatarUri
                )
            )
            _uiState.update { it.copy(isSaving = false) }
            onDone()
        }
    }
}
