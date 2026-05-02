package com.cropguard.ai.ml

import com.cropguard.ai.core.utils.ModelConfig
import org.junit.Assert.assertEquals
import org.junit.Test

class ClassifierImagePreprocessorTest {

    @Test
    fun normalizeRgbChannelBytes_matchesModelConfigRange() {
        val (r, g, b) = ClassifierImagePreprocessor.normalizeRgbChannelBytes(255, 0, 0)
        assertEquals(ModelConfig.NORMALIZE_MAX, r, 1e-5f)
        assertEquals(ModelConfig.NORMALIZE_MIN, g, 1e-5f)
        assertEquals(ModelConfig.NORMALIZE_MIN, b, 1e-5f)
    }

    @Test
    fun normalizeRgbChannelBytes_black_isMin() {
        val (r, g, b) = ClassifierImagePreprocessor.normalizeRgbChannelBytes(0, 0, 0)
        assertEquals(ModelConfig.NORMALIZE_MIN, r, 1e-5f)
        assertEquals(ModelConfig.NORMALIZE_MIN, g, 1e-5f)
        assertEquals(ModelConfig.NORMALIZE_MIN, b, 1e-5f)
    }
}
