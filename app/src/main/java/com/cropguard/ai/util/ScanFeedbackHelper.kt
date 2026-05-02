package com.cropguard.ai.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Plays short feedback after a scan completes (respect user settings from caller).
 */
@Singleton
class ScanFeedbackHelper @Inject constructor(
    @ApplicationContext private val appContext: Context
) {

    fun playScanComplete(isHealthy: Boolean, soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (hapticEnabled) {
            vibrateShort()
        }
        if (soundEnabled) {
            playTone(isHealthy)
        }
    }

    private fun vibrateShort() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(VibratorManager::class.java)
                vm?.defaultVibrator?.vibrate(
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                )
            } else {
                @Suppress("DEPRECATION")
                val v = appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 45, 50, 45), -1))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(90)
                }
            }
        }
    }

    private fun playTone(isHealthy: Boolean) {
        runCatching {
            val tone = if (isHealthy) {
                ToneGenerator.TONE_PROP_ACK
            } else {
                ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD
            }
            ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70).startTone(tone, 180)
        }
    }
}
