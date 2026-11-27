package com.blastlabs.qrio.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("qrio_settings", Context.MODE_PRIVATE)

    var scanSound by mutableStateOf(prefs.getBoolean("scanSound", true))
        private set
    var haptics by mutableStateOf(prefs.getBoolean("haptics", true))
        private set
    var blurBackground by mutableStateOf(prefs.getBoolean("blurBackground", true))
        private set
    var focusMode by mutableStateOf(prefs.getBoolean("focusMode", true))
        private set
    var useFrontCamera by mutableStateOf(prefs.getBoolean("frontCamera", false))
        private set
    var highQuality by mutableStateOf(prefs.getBoolean("highQuality", true))
        private set
    var devMode by mutableStateOf(prefs.getBoolean("devMode", false))
        private set
    var updateOwner by mutableStateOf(prefs.getString("updateOwner", "Jarradreg") ?: "Jarradreg")
        private set
    var updateRepo by mutableStateOf(prefs.getString("updateRepo", "Qrio") ?: "Qrio")
        private set

    var onboardingDone by mutableStateOf(prefs.getBoolean("onboardingDone", false))
        private set
    var saveScans by mutableStateOf(prefs.getBoolean("saveScans", true))
        private set
    var retentionDays by mutableIntStateOf(prefs.getInt("retentionDays", 0))
        private set

    private fun put(key: String, value: Any) {
        prefs.edit().apply {
            when (value) {
                is Boolean -> putBoolean(key, value)
                is String -> putString(key, value)
                is Int -> putInt(key, value)
            }
        }.apply()
    }

    fun putScanSound(value: Boolean) { put("scanSound", value); scanSound = value }
    fun putHaptics(value: Boolean) { put("haptics", value); haptics = value }
    fun putBlurBackground(value: Boolean) { put("blurBackground", value); blurBackground = value }
    fun putFocusMode(value: Boolean) { put("focusMode", value); focusMode = value }
    fun putUseFrontCamera(value: Boolean) { put("frontCamera", value); useFrontCamera = value }
    fun putHighQuality(value: Boolean) { put("highQuality", value); highQuality = value }
    fun putDevMode(value: Boolean) { put("devMode", value); devMode = value }
    fun putRepoOwner(value: String) { put("updateOwner", value); updateOwner = value }
    fun putRepoName(value: String) { put("updateRepo", value); updateRepo = value }
    fun putOnboardingDone(value: Boolean) { put("onboardingDone", value); onboardingDone = value }
    fun putSaveScans(value: Boolean) { put("saveScans", value); saveScans = value }
    fun putRetentionDays(value: Int) { put("retentionDays", value); retentionDays = value }
}
