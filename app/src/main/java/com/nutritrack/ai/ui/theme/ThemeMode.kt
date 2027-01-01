package com.nutritrack.ai.ui.theme

import android.content.Context
import androidx.core.content.edit

/** User-selectable appearance mode. System follows the device setting. */
enum class ThemeMode(val storageValue: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    fun isDark(systemDark: Boolean): Boolean = when (this) {
        SYSTEM -> systemDark
        LIGHT -> false
        DARK -> true
    }

    companion object {
        fun fromStorage(value: String?): ThemeMode =
            entries.firstOrNull { it.storageValue == value } ?: SYSTEM
    }
}

/**
 * Persists the appearance choice in app-private SharedPreferences. This stays outside Room so
 * the database schema and migrations are untouched and no new dependency is required.
 */
object ThemeModeStore {
    private const val PREFS_NAME = "nutritrack_appearance"
    private const val KEY_THEME_MODE = "theme_mode"

    fun read(context: Context): ThemeMode {
        val stored = prefs(context).getString(KEY_THEME_MODE, ThemeMode.SYSTEM.storageValue)
        return ThemeMode.fromStorage(stored)
    }

    fun write(context: Context, mode: ThemeMode) {
        prefs(context).edit { putString(KEY_THEME_MODE, mode.storageValue) }
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
