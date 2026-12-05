package org.setu.movieapp.views.maplist

import org.setu.movieapp.R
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
                R.string.saved_movies_unavailable
            } else {
                R.string.add_location_message
            }

            view.showEmptyMap(message)

        } else {

            view.showMapInstructions(
                R.string.map_list_instructions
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

    // Displays the selected movie information
    fun selectMovie(movieId: Long) {

        val movie = movies.findOne(movieId)

        if (movie == null || !hasValidLocation(movie)) {

            loadMarkers()

            return
        }

        selectedMovieId = movie.id

        // Pass the movie details to the view for display
        view.showMovieDetails(
            movie.title,
            movie.description,
            movie.releaseDay.toInt(),
            movie.releaseMonth.toInt(),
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