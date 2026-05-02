package com.cropguard.ai.data.remote.network

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Provides a configured OkHttpClient instance.
 *
 * Certificate pinning is intentionally omitted until real SPKI pins are supplied for
 * production hosts; placeholder pins break TLS or create a false sense of security.
 */
object OkHttpClientProvider {

    fun create(tokenCache: FirebaseAuthTokenCache): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenCache))
            .addInterceptor(LoggingInterceptorProvider.create())
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
}
