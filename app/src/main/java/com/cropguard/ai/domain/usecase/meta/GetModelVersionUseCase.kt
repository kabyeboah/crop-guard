package com.cropguard.ai.domain.usecase.meta

import com.cropguard.ai.domain.repository.MetaRepository
import javax.inject.Inject

/**
 * Fetches the current ML model version from the backend.
 */
class GetModelVersionUseCase @Inject constructor(
    private val metaRepository: MetaRepository
) {
    suspend operator fun invoke(): String = metaRepository.getModelVersion()
}
