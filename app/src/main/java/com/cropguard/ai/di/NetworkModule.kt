package com.cropguard.ai.di

import com.cropguard.ai.data.remote.api.MetaApi
import com.cropguard.ai.data.remote.network.OkHttpClientProvider
import com.cropguard.ai.data.remote.network.RetrofitProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.cropguard.ai.data.remote.network.FirebaseAuthTokenCache
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(tokenCache: FirebaseAuthTokenCache): OkHttpClient =
        OkHttpClientProvider.create(tokenCache)

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit =
        RetrofitProvider.create(okHttpClient)

    @Provides
    @Singleton
    fun provideMetaApi(retrofit: Retrofit): MetaApi = retrofit.create(MetaApi::class.java)
}
