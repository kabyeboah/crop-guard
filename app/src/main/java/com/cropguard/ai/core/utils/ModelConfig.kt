package com.cropguard.ai.core.utils

object ModelConfig {
    const val INPUT_SIZE = 224
    const val NORMALIZE_MIN = -1f
    const val NORMALIZE_MAX = 1f
    const val MODEL_FILE_NAME = "crop_disease_model.tflite"
    const val CONFIDENCE_THRESHOLD = 0.60f
}
