package com.cropguard.ai.domain.usecase.scan

import com.cropguard.ai.domain.model.ClassificationResult
import com.cropguard.ai.domain.model.Prediction
import com.cropguard.ai.domain.repository.ModelConfigRepository
import com.cropguard.ai.domain.repository.ScanRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ClassifyCropImageUseCaseTest {

    private lateinit var scanRepository: ScanRepository
    private lateinit var modelConfigRepository: ModelConfigRepository
    private lateinit var useCase: ClassifyCropImageUseCase
    private lateinit var imageBytes: ByteArray

    @Before
    fun setup() {
        scanRepository = mockk()
        modelConfigRepository = mockk()
        every { modelConfigRepository.scanConfidenceThreshold() } returns 0.65
        useCase = ClassifyCropImageUseCase(scanRepository, modelConfigRepository)
        imageBytes = byteArrayOf((-1).toByte(), (-40).toByte(), (-1).toByte())
    }

    @Test
    fun invoke_returnsSuccessFromRepositoryWhenAboveThreshold() = runTest {
        val predictions = listOf(
            Prediction("Tomato_healthy", 0.9f),
            Prediction("Tomato_blight", 0.05f)
        )
        coEvery { scanRepository.classify(any()) } returns ClassificationResult.Success(
            predictions,
            modelVersion = "bundled-1.0"
        )

        val result = useCase(imageBytes)

        assertTrue(result is ClassificationResult.Success)
        assertEquals(2, (result as ClassificationResult.Success).predictions.size)
        assertEquals("Tomato_healthy", result.predictions[0].label)
        assertEquals(0.9f, result.predictions[0].probability)
        assertEquals("bundled-1.0", result.modelVersion)
        coVerify(exactly = 1) { scanRepository.classify(imageBytes) }
    }

    @Test
    fun invoke_returnsLowConfidenceWhenBelowThreshold() = runTest {
        val predictions = listOf(Prediction("Tomato_healthy", 0.5f))
        coEvery { scanRepository.classify(any()) } returns ClassificationResult.Success(
            predictions,
            modelVersion = "bundled-1.0"
        )

        val result = useCase(imageBytes)

        assertTrue(result is ClassificationResult.LowConfidence)
        val low = result as ClassificationResult.LowConfidence
        assertEquals(1, low.predictions.size)
        assertEquals("bundled-1.0", low.modelVersion)
    }
}
