package com.cropguard.ai.util

import com.cropguard.ai.BuildConfig

/**
 * Centralized logger that only emits in debug builds and never logs PII.
 * Use for diagnostic messages; never include user data, tokens, or image content.
 */
object AppLogger {

    private const val TAG = "CropGuard"

    fun d(message: String) {
        if (BuildConfig.DEBUG) {
            android.util.Log.d(TAG, sanitize(message))
        }
    }

    fun w(message: String) {
        if (BuildConfig.DEBUG) {
            android.util.Log.w(TAG, sanitize(message))
        }
    }

    fun e(message: String) {
        if (BuildConfig.DEBUG) {
            android.util.Log.e(TAG, sanitize(message))
        }
    }

    fun e(throwable: Throwable) {
        if (BuildConfig.DEBUG) {
            android.util.Log.e(TAG, throwable.message ?: "Error", throwable)
        }
    }

    fun e(message: String, throwable: Throwable) {
        if (BuildConfig.DEBUG) {
            android.util.Log.e(TAG, sanitize(message), throwable)
        }
    }

    private fun sanitize(message: String): String {
        return message
            .replace(Regex("""\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b"""), "[EMAIL]")
            .replace(Regex("""\b\d{10,}\b"""), "[ID]")
    }
}
