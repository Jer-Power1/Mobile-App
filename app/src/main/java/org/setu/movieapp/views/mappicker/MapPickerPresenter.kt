package org.setu.movieapp.views.mappicker

import org.setu.movieapp.main.AppData
import org.setu.movieapp.models.MovieList

class MapPickerPresenter(
    private val view: MapPickerView,
    private val movies: MovieList = AppData.movies
) {

    private var movieTitle = ""
    private var editingMovieId = -1L

    // Default location in Waterford
    private var selectedLatitude = 52.245954
    private var selectedLongitude = -7.139539

    // Initialise the map with the current movie details
    fun initialise(
        title: String,
        movieId: Long,
        latitude: Double,
        longitude: Double
    ) {

        movieTitle = title
        editingMovieId = movieId

        // Use the previously selected location if valid
        if (isValidLocation(latitude, longitude)) {
            selectedLatitude = latitude
            selectedLongitude = longitude
        }

        view.centreMap(
            selectedLatitude,
            selectedLongitude
        )

        loadExistingMarkers()

        selectLocation(
            selectedLatitude,
            selectedLongitude
        )
    }

    // Checks that the coordinates are valid
    private fun isValidLocation(
        latitude: Double,
        longitude: Double
    ): Boolean {

        return latitude.isFinite() &&
                longitude.isFinite() &&
                latitude in -90.0..90.0 &&
                longitude in -180.0..180.0
    }

    // Retrieves previously saved cinema locations
    private fun loadExistingMarkers() {

        val savedMovies = movies.findAll()

        for (movie in savedMovies) {

            // Skip the movie currently being edited
            if (movie.id == editingMovieId) {
                continue
            }

            val latitude = movie.latitude
            val longitude = movie.longitude

            if (latitude != null &&
                longitude != null &&
                isValidLocation(latitude, longitude)
            ) {

                view.showExistingMarker(
                    latitude,
                    longitude,
                    movie.title,
                    movie.description
                )
            }
        }
    }

    // Stores the selected cinema location
    fun selectLocation(
        latitude: Double,
        longitude: Double
    ) {

        if (!isValidLocation(latitude, longitude)) {
            return
        }

        selectedLatitude = latitude
        selectedLongitude = longitude

        val markerTitle = movieTitle.ifBlank {
            "Selected Cinema Location"
        }

        view.showSelectedMarker(
            selectedLatitude,
            selectedLongitude,
            markerTitle
        )
    }

    // Requests the current device location
    fun doCurrentLocation() {
        view.requestCurrentLocation()
    }

    // Selects the current device location
    fun selectCurrentLocation(
        latitude: Double,
        longitude: Double
    ) {

        if (!isValidLocation(latitude, longitude)) {
            view.showMessage("Invalid device location")
            return
        }

        selectLocation(latitude, longitude)

        view.centreMap(latitude, longitude)

        view.showMessage("Current location selected")
    }

    // Handles an unsuccessful location request
    fun locationUnavailable() {
        view.showMessage(
            "Unable to find your location. Please select it manually."
        )
    }

    // Returns the selected coordinates to the movie form
    fun confirmLocation() {

        view.returnLocation(
            selectedLatitude,
            selectedLongitude
        )
    }
}