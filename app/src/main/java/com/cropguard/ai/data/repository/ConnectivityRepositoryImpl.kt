package com.cropguard.ai.data.repository

import com.cropguard.ai.data.connectivity.NetworkConnectivityObserver
import com.cropguard.ai.domain.repository.ConnectivityRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Implementation of [ConnectivityRepository] using [NetworkConnectivityObserver].
 */
class ConnectivityRepositoryImpl @Inject constructor(
    private val observer: NetworkConnectivityObserver
) : ConnectivityRepository {

    override fun observeIsOnline(): Flow<Boolean> = observer.isOnline
}
