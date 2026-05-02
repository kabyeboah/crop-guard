package com.cropguard.ai.data.remote.network

import com.cropguard.ai.BuildConfig
import com.cropguard.ai.util.AppLogger
import okhttp3.Interceptor
import okhttp3.logging.HttpLoggingInterceptor

/**
 * Factory for creating a logging interceptor that respects debug/release builds
 * and avoids logging sensitive data in production.
 */
object LoggingInterceptorProvider {

    /**
     * Creates a configured [Interceptor] for HTTP logging.
     */
    fun create(): Interceptor {
        val logger = HttpLoggingInterceptor.Logger { message ->
            if (BuildConfig.DEBUG) {
                AppLogger.d("HTTP $message")
            }
        }
        val interceptor = HttpLoggingInterceptor(logger)
        interceptor.redactHeader("Authorization")
        interceptor.redactHeader("Cookie")
        interceptor.level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.HEADERS
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
        return interceptor
    }
}

