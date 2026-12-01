package org.setu.movieapp.views.home

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import org.setu.movieapp.R
import org.setu.movieapp.views.addedit.AddEditView
import org.setu.movieapp.views.maplist.MapListView
import org.setu.movieapp.views.movielist.MovieListView
import timber.log.Timber

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        // Display the splash screen before loading the main screen
        installSplashScreen()

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val viewMoviesButton = findViewById<Button>(R.id.viewMoviesButton)
        val addMovieButton = findViewById<Button>(R.id.addMovieButton)
        val viewCinemaMapButton = findViewById<Button>(R.id.viewCinemaMapButton)

        // Open the movie list
        viewMoviesButton.setOnClickListener {
            startActivity(Intent(this, MovieListView::class.java))
        }

        // Open the add movie screen
        addMovieButton.setOnClickListener {
            startActivity(Intent(this, AddEditView::class.java))
        }

        // Open the cinema map
        viewCinemaMapButton.setOnClickListener {
            startActivity(Intent(this, MapListView::class.java))
        }

        Timber.i("Movie App started")
    }
}