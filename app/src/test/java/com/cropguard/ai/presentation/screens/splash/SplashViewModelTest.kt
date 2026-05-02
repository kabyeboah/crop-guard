package com.cropguard.ai.presentation.screens.splash

import com.cropguard.ai.domain.usecase.auth.CheckSessionTimeoutUseCase
import com.cropguard.ai.domain.usecase.settings.GetOnboardingCompletedUseCase
import com.google.firebase.auth.FirebaseAuth
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var getOnboardingCompletedUseCase: GetOnboardingCompletedUseCase
    private lateinit var checkSessionTimeoutUseCase: CheckSessionTimeoutUseCase
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var viewModel: SplashViewModel

    @Before
    fun setup() {
        kotlinx.coroutines.Dispatchers.setMain(testDispatcher)
        getOnboardingCompletedUseCase = mockk()
        checkSessionTimeoutUseCase = mockk()
        firebaseAuth = mockk(relaxed = true)
        every { checkSessionTimeoutUseCase(any()) } returns flowOf(true)
        every { firebaseAuth.currentUser } returns null
    }

    @Test
    fun whenOnboardingNotCompleted_emitsNavigateToOnboarding() = runTest {
        every { getOnboardingCompletedUseCase() } returns flowOf(false)
        viewModel = SplashViewModel(getOnboardingCompletedUseCase, checkSessionTimeoutUseCase, firebaseAuth)
        advanceTimeBy(2000)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is SplashUiState.NavigateToOnboarding)
    }

    @Test
    fun whenOnboardingCompletedSessionValidButNoUser_emitsNavigateToAuth() = runTest {
        every { getOnboardingCompletedUseCase() } returns flowOf(true)
        every { checkSessionTimeoutUseCase(any()) } returns flowOf(true)
        viewModel = SplashViewModel(getOnboardingCompletedUseCase, checkSessionTimeoutUseCase, firebaseAuth)
        advanceTimeBy(2000)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is SplashUiState.NavigateToAuth)
    }
}
