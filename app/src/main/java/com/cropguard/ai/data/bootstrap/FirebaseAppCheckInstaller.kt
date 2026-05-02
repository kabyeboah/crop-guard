package com.cropguard.ai.data.bootstrap

import com.cropguard.ai.BuildConfig
import com.cropguard.ai.util.AppLogger
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAppCheckInstaller @Inject constructor() {

    private var installed: Boolean = false

    fun install() {
        if (installed) return
        try {
            val appCheck = FirebaseAppCheck.getInstance()
            if (BuildConfig.DEBUG) {
                appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
            } else {
                appCheck.installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance())
            }
            installed = true
        } catch (e: Exception) {
            AppLogger.e("Firebase App Check setup failed", e)
        }
    }
}
