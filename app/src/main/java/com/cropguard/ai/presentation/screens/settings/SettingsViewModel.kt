package com.cropguard.ai.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.usecase.meta.GetModelVersionUseCase
import com.cropguard.ai.domain.usecase.settings.ClearCacheUseCase
import com.cropguard.ai.domain.usecase.settings.GetSettingsUseCase
import com.cropguard.ai.domain.usecase.settings.UpdateLanguageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val modelVersion: String = "1.0",
    val languageCode: String = "en",
    val isClearingCache: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getSettingsUseCase: GetSettingsUseCase,
    private val getModelVersionUseCase: GetModelVersionUseCase,
    private val clearCacheUseCase: ClearCacheUseCase,
    private val updateLanguageUseCase: UpdateLanguageUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState

    init {
        viewModelScope.launch {
            getSettingsUseCase().collect { settings ->
                _uiState.update {
                    it.copy(languageCode = settings.languageCode)
                }
            }
        }
        viewModelScope.launch {
            _uiState.update { it.copy(modelVersion = getModelVersionUseCase()) }
        }
    }

    fun onLanguageSelected(code: String) {
        viewModelScope.launch {
            updateLanguageUseCase(code)
            _uiState.update { it.copy(languageCode = code) }
        }
    }

    fun onClearCache() {
        _uiState.update { it.copy(isClearingCache = true) }
        viewModelScope.launch {
            try {
                clearCacheUseCase()
            } finally {
                _uiState.update { it.copy(isClearingCache = false) }
            }
        }
    }
}
