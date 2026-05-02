package com.cropguard.ai.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Repository interface exposing network connectivity state.
 */
interface ConnectivityRepository {

    /**
     * Observes whether the device currently has network connectivity.
     */
    fun observeIsOnline(): Flow<Boolean>
}

