package org.setu.movieapp.helpers

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

object ThemePreferences {

    private const val PREFS_NAME = "movie_preferences"
    private const val DARK_MODE_KEY = "dark_mode"

    // Read the saved theme preference
    fun isDarkMode(context: Context): Boolean {

        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        return preferences.getBoolean(DARK_MODE_KEY, true)
    }

    // Save the selected theme
    fun saveTheme(context: Context, darkMode: Boolean) {

        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        preferences.edit()
            .putBoolean(DARK_MODE_KEY, darkMode)
            .apply()

        applyTheme(context)
    }

    // Apply the saved application theme
    fun applyTheme(context: Context) {

        val nightMode = if (isDarkMode(context)) {

            AppCompatDelegate.MODE_NIGHT_YES

        } else {

            AppCompatDelegate.MODE_NIGHT_NO
        }

        AppCompatDelegate.setDefaultNightMode(nightMode)
    }
}