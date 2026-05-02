package com.cropguard.ai.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.model.User
import com.cropguard.ai.domain.model.UserStats
import com.cropguard.ai.domain.repository.SettingsRepository
import com.cropguard.ai.domain.usecase.auth.LogoutUseCase
import com.cropguard.ai.domain.usecase.connectivity.ObserveNetworkConnectivityUseCase
import com.cropguard.ai.domain.usecase.settings.UpdateNotificationSettingsUseCase
import com.cropguard.ai.domain.usecase.user.GetUserProfileUseCase
import com.cropguard.ai.domain.usecase.user.GetUserStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val stats: UserStats = UserStats(0, 0, 0, 0),
    val alertsEnabled: Boolean = true,
    val offlineMode: Boolean = false,
    val highQualityScans: Boolean = true,
    val isOffline: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getUserStatsUseCase: GetUserStatsUseCase,
    private val settingsRepository: SettingsRepository,
    private val updateNotificationSettingsUseCase: UpdateNotificationSettingsUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val observeNetworkConnectivityUseCase: ObserveNetworkConnectivityUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState

    init {
        viewModelScope.launch {
            combine(
                getUserProfileUseCase(),
                getUserStatsUseCase()
            ) { user, stats -> Pair(user, stats) }.collect { (user, stats) ->
                _uiState.update { it.copy(user = user, stats = stats) }
            }
        }
        viewModelScope.launch {
            settingsRepository.observeSettings().collect { settings ->
                _uiState.update { it.copy(alertsEnabled = settings.notificationsEnabled) }
            }
        }
        viewModelScope.launch {
            settingsRepository.observeOfflineMode().collect { enabled ->
                _uiState.update { it.copy(offlineMode = enabled) }
            }
        }
        viewModelScope.launch {
            settingsRepository.observeHighQualityScans().collect { enabled ->
                _uiState.update { it.copy(highQualityScans = enabled) }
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

    fun onAlertsToggled(enabled: Boolean) {
        viewModelScope.launch {
            updateNotificationSettingsUseCase(enabled)
            _uiState.update { it.copy(alertsEnabled = enabled) }
        }
    }

    fun onOfflineModeToggled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setOfflineMode(enabled)
            _uiState.update { it.copy(offlineMode = enabled) }
        }
    }

    fun onHighQualityToggled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHighQualityScans(enabled)
            _uiState.update { it.copy(highQualityScans = enabled) }
        }
    }

    fun onSignOut(onDone: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            onDone()
        }
    }
}
