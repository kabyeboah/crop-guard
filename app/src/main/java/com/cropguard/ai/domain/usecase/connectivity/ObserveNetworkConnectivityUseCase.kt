package com.cropguard.ai.domain.usecase.connectivity

import com.cropguard.ai.domain.repository.ConnectivityRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use case that exposes whether the device is currently online.
 */
class ObserveNetworkConnectivityUseCase(
    private val connectivityRepository: ConnectivityRepository
) {

    /**
     * Returns a flow of true when online and false when offline.
     */
    operator fun invoke(): Flow<Boolean> {
        return connectivityRepository.observeIsOnline()
    }
}

