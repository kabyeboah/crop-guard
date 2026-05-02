package com.cropguard.ai.di

import android.content.Context
import com.cropguard.ai.data.security.BiometricAuthManager
import com.cropguard.ai.data.security.EncryptedFileManager
import com.cropguard.ai.data.security.EncryptedPrefsManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {

    @Provides
    @Singleton
    fun provideEncryptedPrefsManager(@ApplicationContext context: Context): EncryptedPrefsManager =
        EncryptedPrefsManager(context)

    @Provides
    @Singleton
    fun provideEncryptedFileManager(@ApplicationContext context: Context): EncryptedFileManager =
        EncryptedFileManager(context)

    @Provides
    @Singleton
    fun provideBiometricAuthManager(@ApplicationContext context: Context): BiometricAuthManager =
        BiometricAuthManager(context)
}
