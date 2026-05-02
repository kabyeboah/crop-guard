package com.cropguard.ai.data.remote.network

import okhttp3.logging.HttpLoggingInterceptor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoggingInterceptorProviderTest {

    @Test
    fun create_returnsHttpLoggingInterceptorConfiguredForSafeDebugLogging() {
        val interceptor = LoggingInterceptorProvider.create()
        assertTrue(interceptor is HttpLoggingInterceptor)
        val logging = interceptor as HttpLoggingInterceptor
        assertEquals(HttpLoggingInterceptor.Level.HEADERS, logging.level)
    }
}
