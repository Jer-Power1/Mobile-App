package org.setu.movieapp.views.movielist

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.AdapterView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.setu.movieapp.R
import org.setu.movieapp.models.Movie
import org.setu.movieapp.views.addedit.AddEditView

class MovieListView : AppCompatActivity(), OnMovieListener {

    private lateinit var presenter: MovieListPresenter

    private lateinit var adapter: MovieAdapter
    private lateinit var monthSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_movie_list)

        // Create the presenter
        presenter = MovieListPresenter(this)

        // Set up the RecyclerView
        val recyclerView =
            findViewById<RecyclerView>(R.id.moviesRecyclerView)

        adapter = MovieAdapter(
            movies = emptyList(),
            listener = this
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Set up the month dropdown
        monthSpinner = findViewById(R.id.monthSpinner)

        // Load the month names from string resources
        val months = listOf(
            getString(R.string.all_months)
        ) + resources.getStringArray(R.array.month_names).toList()

        val spinnerAdapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            months
        ) {

            override fun getView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {

                val view = super.getView(
                    position,
                    convertView,
                    parent
                )

                // Match the spinner text to the current theme
                (view as TextView).setTextColor(
                    this@MovieListView.getColor(R.color.app_text)
                )

                return view
            }
        }

        spinnerAdapter.setDropDownViewResource(
            R.layout.item_spinner_month
        )

        monthSpinner.adapter = spinnerAdapter

        // Send month selection events to the presenter
        monthSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    presenter.selectMonth(position)
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {

                    presenter.selectMonth(0)
                }
            }

        val returnButton =
            findViewById<Button>(R.id.returnButton)

        // Return to the main menu
        returnButton.setOnClickListener {
            presenter.returnToMenu()
        }

        // Load the saved movies
        presenter.initialise()
    }

    // Displays movies in the RecyclerView
    fun showMovies(movies: List<Movie>) {

        adapter.updateMovies(movies)
    }

    // Sends movie selection events to the presenter
    override fun onMovieClick(movie: Movie) {

        presenter.editMovie(movie)
    }

    // Sends long press events to the presenter
    override fun onMovieLongClick(movie: Movie): Boolean {

        presenter.requestDelete(movie)

        return true
    }

    // Opens the existing movie editing screen
    fun openEditMovie(movieId: Long) {

        val intent = Intent(
            this,
            AddEditView::class.java
        )

        intent.putExtra("id", movieId)

        startActivity(intent)
    }

    // Displays the movie deletion confirmation
    fun showDeleteConfirmation(movie: Movie) {

        AlertDialog.Builder(this)
            .setTitle(R.string.delete_movie)
            .setMessage(
                getString(
                    R.string.delete_movie_confirmation,
                    movie.title
                )
            )
            .setPositiveButton(R.string.delete_action) { _, _ ->

                presenter.deleteMovie(movie)
            }
            .setNegativeButton(R.string.cancel_action, null)
            .show()
    }

    // Displays an error if saved movies could not be loaded
    fun showStorageError() {

        AlertDialog.Builder(this)
            .setTitle(R.string.storage_error)
            .setMessage(R.string.storage_error_message)
            .setPositiveButton(R.string.ok_action, null)
            .show()
    }

    // Displays a message to the user
    fun showMessage(@StringRes message: Int) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    // Closes the movie list screen
    fun closeScreen() {

        finish()
    }

    // Refreshes the list after returning from editing
    override fun onResume() {

        super.onResume()

        if (::presenter.isInitialized &&
            ::adapter.isInitialized &&
            ::monthSpinner.isInitialized
        ) {

            presenter.selectMonth(
                monthSpinner.selectedItemPosition
            )
        }
    }
}