package com.cropguard.ai.di

import android.content.Context
import com.cropguard.ai.data.local.preferences.SessionPreferencesDataSource
import com.cropguard.ai.data.local.preferences.UserPreferencesDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    fun provideUserPreferences(@ApplicationContext context: Context): UserPreferencesDataSource =
        UserPreferencesDataSource(context)

    @Provides
    @Singleton
    fun provideSessionPreferences(@ApplicationContext context: Context): SessionPreferencesDataSource =
        SessionPreferencesDataSource(context)
}
