package com.cropguard.ai.presentation.screens.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.core.text.InputSanitizer
import com.cropguard.ai.data.local.preferences.SessionPreferencesDataSource
import com.cropguard.ai.domain.model.CommunityPost
import com.cropguard.ai.domain.repository.CommunityRepository
import com.cropguard.ai.domain.repository.SettingsRepository
import com.cropguard.ai.domain.usecase.connectivity.ObserveNetworkConnectivityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class CommunityUiState(
    val posts: List<CommunityPost> = emptyList(),
    val composerText: String = "",
    val isLoading: Boolean = true,
    val isOffline: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class CommunityViewModel @Inject constructor(
    private val communityRepository: CommunityRepository,
    private val sessionPreferencesDataSource: SessionPreferencesDataSource,
    observeNetworkConnectivityUseCase: ObserveNetworkConnectivityUseCase,
    settingsRepository: SettingsRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CommunityUiState())
    val uiState: StateFlow<CommunityUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                observeNetworkConnectivityUseCase(),
                settingsRepository.observeOfflineMode(),
            ) { isOnline, offlinePref ->
                !isOnline || offlinePref
            }.collect { offline ->
                _uiState.update { it.copy(isOffline = offline) }
            }
        }
        viewModelScope.launch {
            sessionPreferencesDataSource.currentUserId.flatMapLatest { userId ->
                if (userId.isNullOrBlank()) {
                    flowOf(emptyList())
                } else {
                    communityRepository.observePosts(userId)
                }
            }.collect { posts ->
                _uiState.update {
                    it.copy(posts = posts, isLoading = false, errorMessage = null)
                }
            }
        }
    }

    fun onComposerChanged(text: String) {
        _uiState.update {
            it.copy(composerText = InputSanitizer.plainText(text, InputSanitizer.COMMUNITY_POST_MAX))
        }
    }

    fun postUpdate() {
        val body = InputSanitizer.plainText(_uiState.value.composerText, InputSanitizer.COMMUNITY_POST_MAX)
        if (body.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Write a message before posting.") }
            return
        }
        viewModelScope.launch {
            val userId = sessionPreferencesDataSource.currentUserId.first()
            if (userId.isNullOrBlank()) {
                _uiState.update { it.copy(errorMessage = "Sign in to post.") }
                return@launch
            }
            val post = CommunityPost(
                id = UUID.randomUUID().toString(),
                author = "You",
                title = "Field update",
                body = body,
                tag = "General",
            )
            communityRepository.addPost(userId, post)
            _uiState.update {
                it.copy(composerText = "", errorMessage = null)
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
