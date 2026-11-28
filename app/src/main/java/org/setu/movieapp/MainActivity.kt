
package org.setu.movieapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import timber.log.Timber

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        val viewMoviesButton =
            findViewById<Button>(R.id.viewMoviesButton)

        val addMovieButton =
            findViewById<Button>(R.id.addMovieButton)

        val viewCinemaMapButton =
            findViewById<Button>(R.id.viewCinemaMapButton)

        // Opens the movie list
        viewMoviesButton.setOnClickListener {
            startActivity(
                Intent(this, MovieListActivity::class.java)
            )
        }

        // Opens the add movie screen
        addMovieButton.setOnClickListener {
            startActivity(
                Intent(this, AddEditActivity::class.java)
            )
        }

        // Opens the cinema map screen
        viewCinemaMapButton.setOnClickListener {
            startActivity(
                Intent(this, MapListActivity::class.java)
            )
        }

        Timber.i("Movie App started")
    }
}
