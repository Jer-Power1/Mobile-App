package org.setu.movieapp.views.maplist

import org.setu.movieapp.main.AppData
import org.setu.movieapp.models.Movie
import org.setu.movieapp.models.MovieList
import timber.log.Timber

class MapListPresenter(
    private val view: MapListView,
    private val movies: MovieList = AppData.movies
) {

    var selectedMovieId: Long? = null
        private set

    private val monthNames = listOf(
        "January", "February", "March", "April",
        "May", "June", "July", "August",
        "September", "October", "November", "December"
    )

    // Restore the previously selected movie
    fun initialise(movieId: Long?) {

        selectedMovieId = movieId

        loadMarkers()
    }

    // Checks whether a movie has a valid cinema location
    private fun hasValidLocation(movie: Movie): Boolean {

        val latitude = movie.latitude ?: return false
        val longitude = movie.longitude ?: return false

        return latitude.isFinite() &&
                longitude.isFinite() &&
                latitude in -90.0..90.0 &&
                longitude in -180.0..180.0
    }

    // Retrieves movies with saved cinema locations
    fun loadMarkers() {

        val locatedMovies = movies.findAll().filter {
            hasValidLocation(it)
        }

        view.clearMarkers()

        if (locatedMovies.isEmpty()) {

            selectedMovieId = null

            val message = if (movies.loadError != null) {
                "Saved movies could not be loaded."
            } else {
                "Add a cinema location to a movie to display it on the map."
            }

            view.showEmptyMap(message)

        } else {

            view.showMapInstructions(
                "Tap a cinema marker to view movie details"
            )

            view.showMarkers(locatedMovies)

            // Restore the selected movie after refreshing
            val selectedMovie = locatedMovies.find {
                it.id == selectedMovieId
            }

            if (selectedMovie != null) {

                selectMovie(selectedMovie.id)

            } else {

                selectedMovieId = null

                view.clearSelection()
            }
        }

        Timber.i(
            "Loaded ${locatedMovies.size} cinema markers"
        )
    }

    // Formats the movie release date
    private fun formatReleaseDate(movie: Movie): String {

        val day = movie.releaseDay.toInt()
        val month = movie.releaseMonth.toInt()

        val monthName = monthNames.getOrNull(month - 1)

        return if (monthName != null && day in 1..31) {

            "Release: $day $monthName"

        } else {

            "Release date unavailable"
        }
    }

    // Displays the selected movie information
    fun selectMovie(movieId: Long) {

        val movie = movies.findOne(movieId)

        if (movie == null || !hasValidLocation(movie)) {

            loadMarkers()

            return
        }

        selectedMovieId = movie.id

        val description = movie.description.ifBlank {
            "No description available"
        }

        view.showMovieDetails(
            movie.title,
            description,
            formatReleaseDate(movie),
            movie.imageUri
        )

        Timber.i("Selected movie: ${movie.title}")
    }

    // Opens the selected movie for editing
    fun editSelectedMovie() {

        val movieId = selectedMovieId ?: return

        val movie = movies.findOne(movieId)

        if (movie == null) {

            loadMarkers()

            return
        }

        view.openEditMovie(movieId)

        Timber.i("Editing movie from map: ${movie.title}")
    }

    // Returns to the main menu
    fun returnToMenu() {

        view.closeScreen()
    }
}
