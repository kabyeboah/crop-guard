package com.cropguard.ai.domain.usecase.scan

import com.cropguard.ai.domain.model.DiseaseInfo
import com.cropguard.ai.domain.repository.DiseaseInfoRepository
import javax.inject.Inject

/**
 * Returns treatment, prevention, and description for a disease label.
 */
class GetDiseaseInfoUseCase @Inject constructor(
    private val diseaseInfoRepository: DiseaseInfoRepository
) {
    operator fun invoke(diseaseLabel: String): DiseaseInfo? =
        diseaseInfoRepository.getDiseaseInfo(diseaseLabel)
}
