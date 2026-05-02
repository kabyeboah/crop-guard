package com.cropguard.ai.data.remote.network

import com.cropguard.ai.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Provides Retrofit instances configured with the shared OkHttpClient.
 */
object RetrofitProvider {

    /**
     * Creates a configured [Retrofit] instance.
     */
    fun create(okHttpClient: okhttp3.OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
    }
}

