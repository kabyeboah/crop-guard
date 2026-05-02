package com.cropguard.ai.presentation.screens.scanner

import android.graphics.Bitmap
import com.cropguard.ai.data.image.BitmapImageEncoder
import com.cropguard.ai.data.local.preferences.UserPreferencesDataSource
import com.cropguard.ai.data.usecase.scan.AnalyzeImageQualityUseCase
import com.cropguard.ai.data.usecase.scan.SaveScanImageUseCase
import com.cropguard.ai.domain.model.ClassificationResult
import com.cropguard.ai.domain.model.Prediction
import com.cropguard.ai.domain.model.ScanResult
import com.cropguard.ai.domain.model.ScanSeverity
import com.cropguard.ai.domain.model.AppSettings
import com.cropguard.ai.domain.model.User
import com.cropguard.ai.domain.repository.ModelConfigRepository
import com.cropguard.ai.domain.repository.SettingsRepository
import com.cropguard.ai.domain.usecase.connectivity.ObserveNetworkConnectivityUseCase
import com.cropguard.ai.domain.usecase.review.IncrementScanCountUseCase
import com.cropguard.ai.domain.usecase.scan.ClassifyCropImageUseCase
import com.cropguard.ai.domain.usecase.scan.SaveScanResultUseCase
import com.cropguard.ai.domain.usecase.user.GetUserProfileUseCase
import com.cropguard.ai.util.ImageQualityResult
import com.cropguard.ai.util.ScanFeedbackHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.Dispatchers
import io.mockk.every

@OptIn(ExperimentalCoroutinesApi::class)
class ScannerViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var classifyCropImageUseCase: ClassifyCropImageUseCase
    private lateinit var saveScanResultUseCase: SaveScanResultUseCase
    private lateinit var saveScanImageUseCase: SaveScanImageUseCase
    private lateinit var getUserProfileUseCase: GetUserProfileUseCase
    private lateinit var incrementScanCountUseCase: IncrementScanCountUseCase
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var analyzeImageQualityUseCase: AnalyzeImageQualityUseCase
    private lateinit var bitmapImageEncoder: BitmapImageEncoder
    private lateinit var scanFeedbackHelper: ScanFeedbackHelper
    private lateinit var observeNetworkConnectivityUseCase: ObserveNetworkConnectivityUseCase
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var userPreferencesDataSource: UserPreferencesDataSource
    private lateinit var modelConfigRepository: ModelConfigRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        classifyCropImageUseCase = mockk()
        saveScanResultUseCase = mockk(relaxed = true)
        saveScanImageUseCase = mockk()
        getUserProfileUseCase = mockk()
        incrementScanCountUseCase = mockk(relaxed = true)
        settingsRepository = mockk()
        analyzeImageQualityUseCase = mockk()
        bitmapImageEncoder = mockk()
        scanFeedbackHelper = mockk(relaxed = true)
        observeNetworkConnectivityUseCase = mockk()
        firebaseAuth = mockk()
        userPreferencesDataSource = mockk(relaxed = true)
        modelConfigRepository = mockk()
    }

    @After
    fun tearDown() {
        resetMain()
    }

    @Test
    fun onScanImage_lowConfidence_savesScanWithUnclearSeverity() = runTest {
        every { observeNetworkConnectivityUseCase() } returns flowOf(true)
        every { settingsRepository.observeOfflineMode() } returns flowOf(false)
        every { settingsRepository.observeHighQualityScans() } returns flowOf(true)
        every { settingsRepository.observeSettings() } returns flowOf(
            AppSettings(
                notificationsEnabled = true,
                languageCode = "en",
                darkModeEnabled = false,
                scanSoundEnabled = false,
                scanHapticEnabled = false,
            ),
        )
        every { getUserProfileUseCase() } returns flowOf(User("user-1", "N", "a@b.com", null))
        every { saveScanImageUseCase(any()) } returns "/tmp/scan.jpg"
        every { bitmapImageEncoder.toJpeg(any()) } returns ByteArray(8)
        every { analyzeImageQualityUseCase(any()) } returns ImageQualityResult(true, null)
        coEvery {
            classifyCropImageUseCase(any())
        } returns ClassificationResult.LowConfidence(
            predictions = listOf(Prediction("tomato_early_blight", 0.42f)),
            modelVersion = "bundled-1.0",
        )
        val saved = slot<ScanResult>()
        coEvery { saveScanResultUseCase(capture(saved)) } returns 99L
        coEvery { incrementScanCountUseCase() } coAnswers { }

        val firebaseUser = mockk<FirebaseUser>()
        every { firebaseUser.isAnonymous } returns false
        every { firebaseAuth.currentUser } returns firebaseUser

        val viewModel = ScannerViewModel(
            classifyCropImageUseCase,
            saveScanResultUseCase,
            saveScanImageUseCase,
            getUserProfileUseCase,
            incrementScanCountUseCase,
            settingsRepository,
            analyzeImageQualityUseCase,
            bitmapImageEncoder,
            scanFeedbackHelper,
            observeNetworkConnectivityUseCase,
            firebaseAuth,
            userPreferencesDataSource,
            modelConfigRepository,
        )

        val bitmap = mockk<Bitmap>(relaxed = true)
        every { bitmap.width } returns 512
        every { bitmap.height } returns 512

        var resultId: Long = -1L
        viewModel.onScanImage(bitmap, selectedCropLabel = null) { resultId = it }
        advanceUntilIdle()

        assertEquals(99L, resultId)
        assertEquals(ScanSeverity.UNCLEAR, saved.captured.severity)
        coVerify(exactly = 1) { saveScanResultUseCase(any()) }
    }
}
