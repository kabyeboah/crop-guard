package com.cropguard.ai.data.remote.network

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Caches Firebase ID tokens for OkHttp [AuthInterceptor]. Refreshes when the cache is stale
 * or on auth / ID-token events so the interceptor avoids a [Tasks.await] on every request.
 */
@Singleton
class FirebaseAuthTokenCache @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
) {
    private val lock = Any()
    private var cachedToken: String? = null

    /** Epoch millis when the current token expires (from [com.google.firebase.auth.GetTokenResult]). */
    private var expirationTimeMs: Long = 0L

    init {
        firebaseAuth.addAuthStateListener { auth ->
            if (auth.currentUser == null) {
                synchronized(lock) {
                    cachedToken = null
                    expirationTimeMs = 0L
                }
            } else {
                refreshTokenBlocking()
            }
        }
    }

    /**
     * Returns a valid Bearer token when signed in, or null. May block briefly if the cache
     * is cold (same as a single token refresh), but not on every HTTP call when cached.
     */
    fun getBearerTokenOrNull(): String? {
        val now = System.currentTimeMillis()
        synchronized(lock) {
            val token = cachedToken
            val exp = expirationTimeMs
            if (!token.isNullOrBlank() && now < exp - TOKEN_SKEW_MS) {
                return token
            }
        }
        refreshTokenBlocking()
        synchronized(lock) {
            return cachedToken
        }
    }

    private fun refreshTokenBlocking() {
        val user = firebaseAuth.currentUser ?: return
        refreshTokenBlockingForUser(user)
    }

    private fun refreshTokenBlockingForUser(user: FirebaseUser) {
        val result = runCatching {
            Tasks.await(user.getIdToken(false), TOKEN_AWAIT_SEC, TimeUnit.SECONDS)
        }.getOrNull() ?: return
        synchronized(lock) {
            cachedToken = result.token
            expirationTimeMs = result.expirationTimestamp
        }
    }

    private companion object {
        private const val TOKEN_SKEW_MS = 60_000L
        private const val TOKEN_AWAIT_SEC = 5L
    }
}
