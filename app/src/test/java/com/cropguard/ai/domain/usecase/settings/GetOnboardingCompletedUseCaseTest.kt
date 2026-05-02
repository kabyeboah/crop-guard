package com.cropguard.ai.domain.usecase.settings

import com.cropguard.ai.domain.repository.SettingsRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetOnboardingCompletedUseCaseTest {

    private lateinit var settingsRepository: SettingsRepository
    private lateinit var useCase: GetOnboardingCompletedUseCase

    @Before
    fun setup() {
        settingsRepository = mockk()
        useCase = GetOnboardingCompletedUseCase(settingsRepository)
    }

    @Test
    fun invoke_emitsFalseWhenNotCompleted() = runTest {
        every { settingsRepository.observeOnboardingCompleted() } returns flowOf(false)
        var result = false
        useCase().collect { result = it }
        assertFalse(result)
    }

    @Test
    fun invoke_emitsTrueWhenCompleted() = runTest {
        every { settingsRepository.observeOnboardingCompleted() } returns flowOf(true)
        var result = false
        useCase().collect { result = it }
        assertTrue(result)
    }
}
