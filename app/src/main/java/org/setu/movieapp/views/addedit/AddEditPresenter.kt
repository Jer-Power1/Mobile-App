package org.setu.movieapp.views.addedit

import org.setu.movieapp.R
import org.setu.movieapp.main.AppData
import org.setu.movieapp.models.Movie
import org.setu.movieapp.models.MovieList
import timber.log.Timber
import java.io.IOException

class AddEditPresenter(
    private val view: AddEditView,
    private val movies: MovieList = AppData.movies
) {

    private var editingId: Long? = null

    var selectedDay: Int? = null
        private set

    var selectedMonth: Int? = null
        private set

    var selectedImageUri: String? = null
        private set

    var selectedLatitude: Double? = null
        private set

    var selectedLongitude: Double? = null
        private set

    // Initialise the presenter for adding or editing
    fun initialise(movieId: Long?) {

        editingId = movieId

        if (movieId != null) {
            view.showEditMode()
            loadExistingMovie(movieId)
        }
    }

    // Loads an existing movie from the model
    private fun loadExistingMovie(id: Long) {

        val movie = movies.findOne(id)

        if (movie == null) {
            view.showMessage(R.string.movie_not_found)
            view.closeScreen()
            return
        }

        selectedDay = movie.releaseDay.toInt()
        selectedMonth = movie.releaseMonth.toInt()
        selectedImageUri = movie.imageUri
        selectedLatitude = movie.latitude
        selectedLongitude = movie.longitude

        view.showMovieDetails(
            movie.title,
            movie.description
        )

        updateDateText()
        updateLocationText()

        view.showMovieImage(selectedImageUri)
    }

    // Stores the selected release date
    fun selectDate(day: Int, month: Int) {

        selectedDay = day
        selectedMonth = month

        updateDateText()
    }

    // Requests the view to display the selected release date
    private fun updateDateText() {

        val day = selectedDay ?: return
        val month = selectedMonth ?: return

        view.showReleaseDate(day, month)
    }

    // Stores the selected movie poster
    fun selectImage(imageUri: String) {

        selectedImageUri = imageUri

        view.showMovieImage(imageUri)
    }

    // Validates and stores the cinema coordinates
    fun selectLocation(latitude: Double, longitude: Double) {

        if (latitude.isFinite() &&
            longitude.isFinite() &&
            latitude in -90.0..90.0 &&
            longitude in -180.0..180.0
        ) {

            selectedLatitude = latitude
            selectedLongitude = longitude

            updateLocationText()
        }
    }

    // Requests the view to display the cinema coordinates
    private fun updateLocationText() {

        view.showLocation(
            selectedLatitude,
            selectedLongitude
        )
    }

    // Requests the view to open the map picker
    fun openMapPicker(title: String) {

        view.launchMapPicker(
            title.trim(),
            editingId ?: -1L,
            selectedLatitude,
            selectedLongitude
        )
    }

    // Validates and saves the movie
    fun saveMovie(title: String, description: String) {

        val movieTitle = title.trim()
        val movieDescription = description.trim()

        if (movieTitle.isEmpty()) {
            view.showTitleError(R.string.title_required)
            return
        }

        val day = selectedDay
        val month = selectedMonth

        if (day == null || month == null) {
            view.showMessage(R.string.release_date_required)
            return
        }

        // Create the movie using the selected details
        val movie = Movie(
            id = editingId ?: 0L,
            title = movieTitle,
            description = movieDescription,
            releaseDay = day.toDouble(),
            releaseMonth = month.toDouble(),
            imageUri = selectedImageUri,
            latitude = selectedLatitude,
            longitude = selectedLongitude
        )

        try {

            if (editingId == null) {

                movies.create(movie)

                view.showMessage(R.string.movie_created)

            } else {

                movies.update(movie)

                view.showMessage(R.string.movie_updated)
            }

            view.closeScreen()

        } catch (e: IllegalArgumentException) {

            Timber.e(e, "Invalid movie details")

            view.showMessage(R.string.invalid_movie_details)

        } catch (e: IOException) {

            Timber.e(e, "Unable to save movie")

            // Keep the form open if saving fails
            val message = if (movies.loadError != null) {
                R.string.storage_changes_blocked
            } else {
                R.string.unable_to_save_movie
            }

            view.showMessage(message, true)
        }
    }

    // Cancels editing without saving
    fun cancel() {
        view.closeScreen()
    }
}