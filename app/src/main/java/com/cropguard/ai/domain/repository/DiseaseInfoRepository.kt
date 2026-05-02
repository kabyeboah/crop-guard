package com.cropguard.ai.domain.repository

import com.cropguard.ai.domain.model.DiseaseInfo

/**
 * Provides treatment, prevention, and description for a disease (by label/name).
 */
interface DiseaseInfoRepository {

    /**
     * Returns disease info for the given label (e.g. from ML model output), or null if unknown.
     */
    fun getDiseaseInfo(diseaseLabel: String): DiseaseInfo?
}
