package org.setu.movieapp.main

import android.app.Application
import android.widget.Toast
import org.setu.movieapp.R
import org.setu.movieapp.helpers.ThemePreferences
import timber.log.Timber

class MovieApplication : Application() {

    override fun onCreate() {

        super.onCreate()

        // Initialise Timber logging
        if (Timber.treeCount == 0) {

            Timber.plant(Timber.DebugTree())
        }

        // Restore the saved application theme
        ThemePreferences.applyTheme(this)

        // Initialise the movie data
        AppData.initialize(this)

        // Display any storage errors
        if (AppData.movies.loadError != null) {

            Toast.makeText(
                this,
                R.string.saved_movies_unavailable,
                Toast.LENGTH_LONG
            ).show()
        }

        Timber.i("Movie App initialised")
    }
}