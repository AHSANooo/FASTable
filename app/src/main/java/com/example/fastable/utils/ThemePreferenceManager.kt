package com.example.fastable.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

/**
 * Persists and applies the user's preferred app theme (System / Light / Dark)
 * so students can switch to Light Mode under bright outdoor sunlight (D5B Rec 2 / REG-10).
 */
object ThemePreferenceManager {

    private const val PREFS_NAME = "fastable_theme_prefs"
    private const val KEY_THEME_MODE = "theme_mode"

    const val MODE_SYSTEM = 0
    const val MODE_LIGHT = 1
    const val MODE_DARK = 2

    fun getSavedThemeMode(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_THEME_MODE, MODE_SYSTEM)
    }

    fun setThemeMode(context: Context, mode: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply()
        applyNightMode(mode)
    }

    fun applySavedTheme(context: Context) {
        applyNightMode(getSavedThemeMode(context))
    }

    private fun applyNightMode(mode: Int) {
        val nightMode = when (mode) {
            MODE_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            MODE_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)
    }
}
