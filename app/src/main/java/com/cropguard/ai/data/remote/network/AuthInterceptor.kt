package com.cropguard.ai.data.remote.network

import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp interceptor that adds the Authorization header for authenticated requests.
 * Tokens are served from [FirebaseAuthTokenCache] (no per-request [Tasks.await]).
 */
class AuthInterceptor(
    private val tokenCache: FirebaseAuthTokenCache,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val accessToken = tokenCache.getBearerTokenOrNull()

        val request = if (!accessToken.isNullOrBlank() && !isAuthEndpoint(original.url.encodedPath)) {
            original.newBuilder()
                .addHeader("Authorization", "Bearer $accessToken")
                .build()
        } else {
            original
        }

        return chain.proceed(request)
    }

    private fun isAuthEndpoint(path: String): Boolean {
        return path.contains("/auth/")
    }
}

