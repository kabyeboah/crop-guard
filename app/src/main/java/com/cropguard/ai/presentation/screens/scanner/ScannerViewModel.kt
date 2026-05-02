package com.cropguard.ai.presentation.screens.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.graphics.Bitmap
import com.cropguard.ai.data.image.BitmapImageEncoder
import com.cropguard.ai.data.image.ScanBitmapPipeline
import com.cropguard.ai.data.local.preferences.UserPreferencesDataSource
import com.cropguard.ai.data.usecase.scan.AnalyzeImageQualityUseCase
import com.cropguard.ai.data.usecase.scan.SaveScanImageUseCase
import com.cropguard.ai.domain.model.ClassificationResult
import com.cropguard.ai.domain.model.ScanResult
import com.cropguard.ai.domain.model.ScanSeverity
import com.cropguard.ai.domain.repository.ModelConfigRepository
import com.cropguard.ai.domain.repository.SettingsRepository
import com.cropguard.ai.domain.usecase.connectivity.ObserveNetworkConnectivityUseCase
import com.cropguard.ai.domain.usecase.review.IncrementScanCountUseCase
import com.cropguard.ai.domain.usecase.scan.ClassifyCropImageUseCase
import com.cropguard.ai.domain.usecase.scan.SaveScanResultUseCase
import com.cropguard.ai.domain.usecase.user.GetUserProfileUseCase
import com.cropguard.ai.util.ImageQualityIssue
import com.cropguard.ai.util.ScanFeedbackHelper
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

sealed class ScannerClassificationError {
    data object ModelUnavailable : ScannerClassificationError()
    data object NoPredictions : ScannerClassificationError()
    data object GuestScanLimit : ScannerClassificationError()
    data class Message(val text: String) : ScannerClassificationError()
}

data class ScannerUiState(
    val isClassifying: Boolean = false,
    val errorMessage: String? = null,
    val classificationError: ScannerClassificationError? = null,
    val imageQualityIssue: ImageQualityIssue? = null,
    val lastScanId: Long? = null,
    val isOffline: Boolean = false
)

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val classifyCropImageUseCase: ClassifyCropImageUseCase,
    private val saveScanResultUseCase: SaveScanResultUseCase,
    private val saveScanImageUseCase: SaveScanImageUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val incrementScanCountUseCase: IncrementScanCountUseCase,
    private val settingsRepository: SettingsRepository,
    private val analyzeImageQualityUseCase: AnalyzeImageQualityUseCase,
    private val bitmapImageEncoder: BitmapImageEncoder,
    private val scanFeedbackHelper: ScanFeedbackHelper,
    private val observeNetworkConnectivityUseCase: ObserveNetworkConnectivityUseCase,
    private val firebaseAuth: FirebaseAuth,
    private val userPreferencesDataSource: UserPreferencesDataSource,
    private val modelConfigRepository: ModelConfigRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState

    init {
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

    fun onScanImage(bitmap: Bitmap, selectedCropLabel: String?, onResult: (Long) -> Unit) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isClassifying = true,
                    errorMessage = null,
                    classificationError = null,
                    imageQualityIssue = null
                )
            }
            try {
                val user = firebaseAuth.currentUser
                if (user?.isAnonymous == true) {
                    val count = userPreferencesDataSource.getGuestScanCount()
                    if (count >= modelConfigRepository.maxGuestScans()) {
                        _uiState.update {
                            it.copy(
                                isClassifying = false,
                                classificationError = ScannerClassificationError.GuestScanLimit
                            )
                        }
                        return@launch
                    }
                }

                val highQualityEnabled = settingsRepository.observeHighQualityScans().first()
                val processedBitmap = ScanBitmapPipeline.prepareForClassifierPipeline(bitmap, highQualityEnabled)
                val quality = withContext(Dispatchers.Default) {
                    analyzeImageQualityUseCase(processedBitmap)
                }
                if (!quality.isAcceptable) {
                    _uiState.update {
                        it.copy(isClassifying = false, imageQualityIssue = quality.issue)
                    }
                    return@launch
                }
                val imagePath = saveScanImageUseCase(processedBitmap)
                val imageBytes = bitmapImageEncoder.toJpeg(processedBitmap)
                when (val classification = classifyCropImageUseCase(imageBytes)) {
                    is ClassificationResult.Success,
                    is ClassificationResult.LowConfidence -> {
                        val predictions = when (classification) {
                            is ClassificationResult.Success -> classification.predictions
                            is ClassificationResult.LowConfidence -> classification.predictions
                            else -> emptyList()
                        }
                        val modelVersion = when (classification) {
                            is ClassificationResult.Success -> classification.modelVersion
                            is ClassificationResult.LowConfidence -> classification.modelVersion
                            else -> "unknown"
                        }
                        if (predictions.isEmpty()) {
                            _uiState.update {
                                it.copy(
                                    isClassifying = false,
                                    classificationError = ScannerClassificationError.NoPredictions
                                )
                            }
                            return@launch
                        }
                        val top = predictions.first()
                        val inferredCropType = inferCropType(top.label)
                        val cropType = selectedCropLabel?.trim()?.takeIf { it.isNotBlank() }
                            ?: inferredCropType
                        val lowConfidence = classification is ClassificationResult.LowConfidence
                        val severity = when {
                            lowConfidence -> ScanSeverity.UNCLEAR
                            top.probability < DISPLAY_LOW_CONFIDENCE_THRESHOLD -> ScanSeverity.WARNING
                            top.label.contains("healthy", ignoreCase = true) -> ScanSeverity.HEALTHY
                            top.probability > 0.7f -> ScanSeverity.DISEASED
                            else -> ScanSeverity.WARNING
                        }
                        val userId = getUserProfileUseCase().first()?.id ?: "local"
                        val topK = predictions.take(3)
                        val result = ScanResult(
                            id = 0L,
                            userId = userId,
                            cropType = cropType,
                            diseaseName = top.label,
                            severity = severity,
                            confidence = top.probability.toDouble(),
                            timestampMillis = System.currentTimeMillis(),
                            imagePath = imagePath,
                            isSynced = false,
                            topPredictions = topK,
                            modelVersion = modelVersion
                        )
                        val id = saveScanResultUseCase(result)
                        if (user?.isAnonymous == true) {
                            userPreferencesDataSource.incrementGuestScanCount()
                        }
                        incrementScanCountUseCase()
                        _uiState.update { it.copy(isClassifying = false, lastScanId = id) }
                        val settings = settingsRepository.observeSettings().first()
                        scanFeedbackHelper.playScanComplete(
                            isHealthy = severity == ScanSeverity.HEALTHY,
                            soundEnabled = settings.scanSoundEnabled,
                            hapticEnabled = settings.scanHapticEnabled
                        )
                        onResult(id)
                    }
                    ClassificationResult.ModelNotAvailable -> {
                        _uiState.update {
                            it.copy(
                                isClassifying = false,
                                classificationError = ScannerClassificationError.ModelUnavailable
                            )
                        }
                    }
                    is ClassificationResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isClassifying = false,
                                classificationError = ScannerClassificationError.Message(classification.message)
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isClassifying = false, errorMessage = e.message ?: "Error")
                }
            }
        }
    }

    fun clearLastScanId() {
        _uiState.update { it.copy(lastScanId = null) }
    }

    private fun inferCropType(label: String): String {
        val normalized = label.trim().replace('-', '_')
        val rawCrop = normalized.substringBefore('_').takeIf { it.isNotBlank() } ?: return "Unknown"
        return rawCrop.lowercase().replaceFirstChar { it.uppercase() }
    }

    private companion object {
        private const val DISPLAY_LOW_CONFIDENCE_THRESHOLD = 0.55f
    }
}
