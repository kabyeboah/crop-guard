package com.cropguard.ai.di

import com.cropguard.ai.data.repository.CommunityRepositoryImpl
import com.cropguard.ai.data.repository.AuthRepositoryImpl
import com.cropguard.ai.data.repository.TreatmentCompletionRepositoryImpl
import com.cropguard.ai.data.repository.ModelConfigRepositoryImpl
import com.cropguard.ai.data.repository.ConnectivityRepositoryImpl
import com.cropguard.ai.data.repository.DiseaseInfoRepositoryImpl
import com.cropguard.ai.data.repository.MetaRepositoryImpl
import com.cropguard.ai.data.repository.ScanRepositoryImpl
import com.cropguard.ai.data.repository.SettingsRepositoryImpl
import com.cropguard.ai.data.repository.UserRepositoryImpl
import com.cropguard.ai.domain.repository.AuthRepository
import com.cropguard.ai.domain.repository.CommunityRepository
import com.cropguard.ai.domain.repository.TreatmentCompletionRepository
import com.cropguard.ai.domain.repository.ConnectivityRepository
import com.cropguard.ai.domain.repository.DiseaseInfoRepository
import com.cropguard.ai.domain.repository.MetaRepository
import com.cropguard.ai.domain.repository.ModelConfigRepository
import com.cropguard.ai.domain.repository.ScanRepository
import com.cropguard.ai.domain.repository.SettingsRepository
import com.cropguard.ai.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindScanRepository(impl: ScanRepositoryImpl): ScanRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindConnectivityRepository(impl: ConnectivityRepositoryImpl): ConnectivityRepository

    @Binds
    @Singleton
    abstract fun bindMetaRepository(impl: MetaRepositoryImpl): MetaRepository

    @Binds
    @Singleton
    abstract fun bindDiseaseInfoRepository(impl: DiseaseInfoRepositoryImpl): DiseaseInfoRepository

    @Binds
    @Singleton
    abstract fun bindModelConfigRepository(impl: ModelConfigRepositoryImpl): ModelConfigRepository

    @Binds
    @Singleton
    abstract fun bindCommunityRepository(impl: CommunityRepositoryImpl): CommunityRepository

    @Binds
    @Singleton
    abstract fun bindTreatmentCompletionRepository(
        impl: TreatmentCompletionRepositoryImpl,
    ): TreatmentCompletionRepository
}
