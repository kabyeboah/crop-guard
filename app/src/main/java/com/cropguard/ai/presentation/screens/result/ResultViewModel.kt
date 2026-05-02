package com.cropguard.ai.presentation.screens.result

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri
import com.cropguard.ai.domain.model.DiseaseInfo
import com.cropguard.ai.domain.model.ScanResult
import com.cropguard.ai.domain.usecase.scan.ExportScanReportPdfUseCase
import com.cropguard.ai.domain.usecase.scan.GetDiseaseInfoUseCase
import com.cropguard.ai.domain.repository.SettingsRepository
import com.cropguard.ai.domain.usecase.connectivity.ObserveNetworkConnectivityUseCase
import com.cropguard.ai.domain.usecase.scan.GetScanByIdUseCase
import com.cropguard.ai.presentation.navigation.NavRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResultUiState(
    val scan: ScanResult? = null,
    val diseaseInfo: DiseaseInfo? = null,
    val selectedTab: Int = 0,
    val isLoading: Boolean = true,
    val isOffline: Boolean = false
)

@HiltViewModel
class ResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getScanByIdUseCase: GetScanByIdUseCase,
    private val getDiseaseInfoUseCase: GetDiseaseInfoUseCase,
    private val exportScanReportPdfUseCase: ExportScanReportPdfUseCase,
    private val observeNetworkConnectivityUseCase: ObserveNetworkConnectivityUseCase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val scanId: Long = savedStateHandle.get<Long>(NavRoute.Result.ARG_SCAN_ID) ?: 0L

    private val _uiState = MutableStateFlow(ResultUiState())
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getScanByIdUseCase(scanId).collect { scan ->
                val diseaseInfo = scan?.diseaseName?.let { getDiseaseInfoUseCase(it) }
                _uiState.update { it.copy(scan = scan, diseaseInfo = diseaseInfo, isLoading = false) }
            }
        }
        viewModelScope.launch {
            combine(
                observeNetworkConnectivityUseCase(),
                settingsRepository.observeOfflineMode()
            ) { isOnline, offlinePref ->
                !isOnline || offlinePref
            }.collect { offline ->
                _uiState.update { it.copy(isOffline = offline) }
            }
        }
    }

    fun onTabSelected(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    /**
     * Exports the current scan as PDF and returns the content URI for sharing.
     */
    fun exportPdfForShare(): Uri? {
        return _uiState.value.scan?.let { exportScanReportPdfUseCase(it) }
    }
}
