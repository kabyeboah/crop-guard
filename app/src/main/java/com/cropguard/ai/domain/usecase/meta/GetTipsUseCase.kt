package com.cropguard.ai.domain.usecase.meta

import com.cropguard.ai.domain.model.Tip
import com.cropguard.ai.domain.repository.MetaRepository
import javax.inject.Inject

/**
 * Fetches crop care tips from the backend.
 */
class GetTipsUseCase @Inject constructor(
    private val metaRepository: MetaRepository
) {
    suspend operator fun invoke(): List<Tip> = metaRepository.getTips()
}
