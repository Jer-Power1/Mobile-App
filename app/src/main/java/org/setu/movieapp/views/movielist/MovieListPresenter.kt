package org.setu.movieapp.views.movielist

import org.setu.movieapp.main.AppData
import org.setu.movieapp.models.Movie
import org.setu.movieapp.models.MovieList
import timber.log.Timber
import java.io.IOException

class MovieListPresenter(
    private val view: MovieListView,
    private val movies: MovieList = AppData.movies
) {

    private var selectedMonth = 0

    val months = listOf(
        "All Months",
        "January", "February", "March", "April",
        "May", "June", "July", "August",
        "September", "October", "November", "December"
    )

    // Initialise the movie list
    fun initialise() {

        movies.loadError?.let { message ->
            view.showStorageError(message)
        }

        refreshMovies()
    }

    // Stores the selected month filter
    fun selectMonth(month: Int) {

        selectedMonth = if (month in 0..12) {
            month
        } else {
            0
        }

        refreshMovies()
    }

    // Retrieves and filters saved movies
    fun refreshMovies() {

        val allMovies = movies.findAll()

        val filteredMovies = if (selectedMonth == 0) {
            allMovies
        } else {
            allMovies.filter {
                it.releaseMonth.toInt() == selectedMonth
            }
        }

        view.showMovies(filteredMovies)

        Timber.i(
            "Filtering movies by: ${months[selectedMonth]}"
        )
    }

    // Opens the selected movie for editing
    fun editMovie(movie: Movie) {

        Timber.i("Editing movie: ${movie.title}")

        view.openEditMovie(movie.id)
    }

    // Requests confirmation before deleting a movie
    fun requestDelete(movie: Movie) {

        view.showDeleteConfirmation(movie)
    }

    // Deletes the movie from the model
    fun deleteMovie(movie: Movie) {

        Timber.i("Deleting movie: ${movie.title}")

        try {

            movies.delete(movie.id)

            // Keep the selected month filter active
            refreshMovies()

        } catch (e: IOException) {

            view.showMessage(
                e.message ?: "Unable to delete movie"
            )
        }
    }

    // Returns to the main menu
    fun returnToMenu() {
        view.closeScreen()
    }
}
