package com.cropguard.ai.data.ml

import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Incremented when a new TFLite file is written so [com.cropguard.ai.ml.CropDiseaseClassifier]
 * reloads the interpreter on the next classify/load.
 */
@Singleton
class TfliteModelReloadSignal @Inject constructor() {

    private val generation = AtomicInteger(0)

    fun notifyNewModelOnDisk() {
        generation.incrementAndGet()
    }

    fun currentGeneration(): Int = generation.get()
}
