package com.blastlabs.qrio.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object ScanFeedback {
    private var tone: ToneGenerator? = null

    fun play(context: Context, sound: Boolean, haptics: Boolean) {
        if (sound) {
            try {
                val generator = tone ?: ToneGenerator(AudioManager.STREAM_MUSIC, 55).also { tone = it }
                generator.startTone(ToneGenerator.TONE_PROP_BEEP, 70)
            } catch (_: Exception) {
                // Audio hardware is optional. Scanning never depends on it.
            }
        }
        if (haptics) {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(55, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(55)
            }
        }
    }

    fun release() {
        tone?.release()
        tone = null
    }
}
