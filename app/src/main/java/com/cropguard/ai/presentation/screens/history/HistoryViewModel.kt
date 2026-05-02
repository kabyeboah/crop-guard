package com.cropguard.ai.presentation.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.model.ScanResult
import com.cropguard.ai.domain.repository.SettingsRepository
import com.cropguard.ai.domain.usecase.connectivity.ObserveNetworkConnectivityUseCase
import com.cropguard.ai.domain.usecase.scan.DeleteScanUseCase
import com.cropguard.ai.domain.usecase.scan.GetScanHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val scans: List<ScanResult> = emptyList(),
    val filter: HistoryFilter = HistoryFilter.ALL,
    val searchQuery: String = "",
    val dateFilter: HistoryDateFilter = HistoryDateFilter.ALL,
    val isOffline: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

enum class HistoryFilter { ALL, HEALTHY, DISEASED, WARNING }

enum class HistoryDateFilter { ALL, WEEK, MONTH }

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getScanHistoryUseCase: GetScanHistoryUseCase,
    private val deleteScanUseCase: DeleteScanUseCase,
    private val observeNetworkConnectivityUseCase: ObserveNetworkConnectivityUseCase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                getScanHistoryUseCase().collect { list ->
                    _uiState.update { it.copy(scans = list, isLoading = false, errorMessage = null) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Unable to load history.") }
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

    fun onFilterChanged(filter: HistoryFilter) {
        _uiState.update { it.copy(filter = filter) }
    }

    fun onSearchChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onDateFilterChanged(filter: HistoryDateFilter) {
        _uiState.update { it.copy(dateFilter = filter) }
    }

    fun deleteScan(scan: ScanResult) {
        viewModelScope.launch {
            runCatching { deleteScanUseCase(scan) }
                .onFailure {
                    _uiState.update { state -> state.copy(errorMessage = "Unable to delete scan. Please retry.") }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun filteredScans(): List<ScanResult> {
        val s = _uiState.value
        var list = when (s.filter) {
            HistoryFilter.ALL -> s.scans
            HistoryFilter.HEALTHY -> s.scans.filter { it.severity.equals("healthy", ignoreCase = true) }
            HistoryFilter.DISEASED -> s.scans.filter { it.severity.equals("diseased", ignoreCase = true) }
            HistoryFilter.WARNING -> s.scans.filter { it.severity.equals("warning", ignoreCase = true) }
        }
        val now = System.currentTimeMillis()
        list = when (s.dateFilter) {
            HistoryDateFilter.ALL -> list
            HistoryDateFilter.WEEK -> list.filter { now - it.timestampMillis <= 7L * 24 * 60 * 60 * 1000 }
            HistoryDateFilter.MONTH -> list.filter { now - it.timestampMillis <= 30L * 24 * 60 * 60 * 1000 }
        }
        val q = s.searchQuery.trim().lowercase()
        if (q.isNotEmpty()) {
            list = list.filter {
                it.diseaseName.lowercase().contains(q) || it.cropType.lowercase().contains(q)
            }
        }
        return list
    }

    /** Simple sparkline: 7 buckets of scan counts (oldest → newest day). */
    fun weekTrendCounts(): List<Int> {
        val scans = _uiState.value.scans
        val dayMs = 24L * 60 * 60 * 1000
        val now = System.currentTimeMillis()
        val start = now - 7 * dayMs
        return (0 until 7).map { dayIndex ->
            val bucketStart = start + dayIndex * dayMs
            val bucketEnd = bucketStart + dayMs
            scans.count { it.timestampMillis in bucketStart until bucketEnd }
        }
    }
}
