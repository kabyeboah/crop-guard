package com.cropguard.ai.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.model.ScanResult
import com.cropguard.ai.domain.usecase.scan.GetScanHistoryUseCase
import com.cropguard.ai.util.GhanaSeasonalTip
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val recentScans: List<ScanResult> = emptyList(),
    val isLoading: Boolean = true,
    val seasonalTip: String = GhanaSeasonalTip.forNow()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getScanHistoryUseCase: GetScanHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        viewModelScope.launch {
            getScanHistoryUseCase().collect { list ->
                _uiState.update {
                    it.copy(
                        recentScans = list.take(3),
                        isLoading = false
                    )
                }
            }
        }
    }
}
