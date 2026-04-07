package com.demo.kwaitsan.store

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

object SettingsStore {
    private const val PREFS_NAME = "settings"
    private const val KEY_DARK_MODE = "dark_mode"
    private const val KEY_KEEP_ALIVE = "keep_alive"
    private const val KEY_HAPTIC = "haptic"

    enum class DarkMode(val value: String, val nightMode: Int) {
        SYSTEM("跟隨系統", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
        DARK("深色", AppCompatDelegate.MODE_NIGHT_YES),
        LIGHT("淺色", AppCompatDelegate.MODE_NIGHT_NO);

        companion object {
            fun fromValue(value: String) = entries.find { it.value == value } ?: SYSTEM
        }
    }

    private lateinit var prefs: android.content.SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    var darkMode: DarkMode
        get() {
            val value = prefs.getString(KEY_DARK_MODE, DarkMode.SYSTEM.value) ?: DarkMode.SYSTEM.value
            return DarkMode.fromValue(value)
        }
        set(value) {
            prefs.edit().putString(KEY_DARK_MODE, value.value).apply()
            AppCompatDelegate.setDefaultNightMode(value.nightMode)
        }

    var keepAliveEnabled: Boolean
        get() = prefs.getBoolean(KEY_KEEP_ALIVE, true)
        set(value) = prefs.edit().putBoolean(KEY_KEEP_ALIVE, value).apply()

    var hapticEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTIC, true)
        set(value) = prefs.edit().putBoolean(KEY_HAPTIC, value).apply()
}
