
package org.setu.movieapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import timber.log.Timber

class MapListActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var mapTitleText: TextView
    private lateinit var mapDescText: TextView
    private lateinit var mapDateText: TextView
    private lateinit var mapImageView: ImageView
    private lateinit var mapInstructions: TextView
    private lateinit var editMovieButton: Button

    private var selectedMovieId: Long? = null

    // Refresh the map after returning from the edit screen
    private val editMovieLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        loadMarkers()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Configure OpenStreetMap
        Configuration.getInstance().userAgentValue = packageName

        setContentView(R.layout.activity_map_list)

        // Prevent content overlapping the system bars
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->
            val systemBars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        // Connect the layout elements
        mapView = findViewById(R.id.mapList)
        mapTitleText = findViewById(R.id.mapTitleText)
        mapDescText = findViewById(R.id.mapDescText)
        mapDateText = findViewById(R.id.mapDateText)
        mapImageView = findViewById(R.id.mapImageView)
        mapInstructions = findViewById(R.id.mapInstructions)
        editMovieButton = findViewById(R.id.editMovieButton)

        val mapReturnButton =
            findViewById<Button>(R.id.mapReturnButton)

        // Restore the selected movie if the activity is recreated
        selectedMovieId = savedInstanceState
            ?.getLong("selectedMovieId", -1L)
            ?.takeIf { it != -1L }

        // Return to the main menu
        mapReturnButton.setOnClickListener {
            finish()
        }

        // Open the selected movie for editing
        editMovieButton.setOnClickListener {
            editSelectedMovie()
        }

        // Initialise the map
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        // Set Waterford as the default map location
        mapView.controller.setZoom(12.0)
        mapView.controller.setCenter(
            GeoPoint(52.245954, -7.139539)
        )

        // Display saved cinema locations
        loadMarkers()
    }

    // Opens the existing movie editing screen
    private fun editSelectedMovie() {

        val movieId = selectedMovieId ?: return

        val movie = AppData.movies.findOne(movieId)

        // Check that the selected movie still exists
        if (movie == null) {
            loadMarkers()
            return
        }

        val editIntent = Intent(
            this,
            AddEditActivity::class.java
        )

        editIntent.putExtra("id", movieId)

        editMovieLauncher.launch(editIntent)

        Timber.i("Editing movie from map: ${movie.title}")
    }

    // Loads markers for movies with saved cinema locations
    private fun loadMarkers() {

        // Remove old markers before refreshing the map
        mapView.overlays.removeAll { it is Marker }

        val movies = AppData.movies.findAll()
        val locations = ArrayList<GeoPoint>()

        var selectedMovie: Movie? = null

        for (movie in movies) {

            val latitude = movie.latitude
            val longitude = movie.longitude

            // Skip movies without a valid cinema location
            if (latitude == null || longitude == null ||
                !latitude.isFinite() || !longitude.isFinite() ||
                latitude !in -90.0..90.0 ||
                longitude !in -180.0..180.0
            ) {
                continue
            }

            val location = GeoPoint(latitude, longitude)

            // Create a marker for the movie
            val marker = Marker(mapView)

            marker.position = location
            marker.title = movie.title
            marker.snippet = movie.description

            marker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )

            // Display movie details when a marker is selected
            marker.setOnMarkerClickListener { _, _ ->
                displayMovie(movie)
                true
            }

            mapView.overlays.add(marker)

            // Store the location for automatic zoom
            locations.add(location)

            // Find the previously selected movie
            if (movie.id == selectedMovieId) {
                selectedMovie = movie
            }
        }

        // Handle an empty map
        if (locations.isEmpty()) {

            showEmptyMap()

            mapView.controller.setZoom(12.0)
            mapView.controller.setCenter(
                GeoPoint(52.245954, -7.139539)
            )

        } else {

            mapInstructions.text =
                "Tap a cinema marker to view movie details"

            // Refresh the selected movie information
            if (selectedMovie != null) {
                displayMovie(selectedMovie)
            } else {
                clearSelection()
            }

            zoomToLocations(locations)
        }

        mapView.invalidate()

        Timber.i("Loaded ${locations.size} cinema markers")
    }

    // Resets the information panel when no movie is selected
    private fun clearSelection() {

        selectedMovieId = null

        mapTitleText.text = "No movie selected"

        mapDescText.text =
            "Select a marker to display movie information."

        mapDateText.text = "Release date"

        mapImageView.setImageResource(
            android.R.drawable.ic_menu_gallery
        )

        editMovieButton.isEnabled = false
    }

    // Displays a message when no cinema locations are saved
    private fun showEmptyMap() {

        selectedMovieId = null

        mapInstructions.text = "No saved cinema locations"

        mapTitleText.text = "No cinema locations"

        mapDescText.text = if (AppData.movies.loadError != null) {
            "Saved movies could not be loaded."
        } else {
            "Add a cinema location to a movie to display it on the map."
        }

        mapDateText.text = ""

        mapImageView.setImageResource(
            android.R.drawable.ic_menu_gallery
        )

        editMovieButton.isEnabled = false
    }

    // Automatically adjusts the map to display saved locations
    private fun zoomToLocations(locations: List<GeoPoint>) {

        if (locations.isEmpty()) {
            return
        }

        // Wait until the map has been measured
        mapView.doOnLayout {

            val firstLocation = locations.first()

            // Check whether all markers share the same location
            val sameLocation = locations.all {
                it.latitude == firstLocation.latitude &&
                        it.longitude == firstLocation.longitude
            }

            if (sameLocation) {

                // Zoom in when there is only one unique location
                mapView.controller.setZoom(15.0)
                mapView.controller.setCenter(firstLocation)

            } else {

                // Find the outer edges of all saved locations
                val north = locations.maxOf { it.latitude }
                val south = locations.minOf { it.latitude }
                val east = locations.maxOf { it.longitude }
                val west = locations.minOf { it.longitude }

                // Add a small minimum area for nearby markers
                val latitudePadding =
                    if (north - south < 0.002) 0.001 else 0.0

                val longitudePadding =
                    if (east - west < 0.002) 0.001 else 0.0

                val boundingBox = BoundingBox(
                    (north + latitudePadding).coerceAtMost(90.0),
                    (east + longitudePadding).coerceAtMost(180.0),
                    (south - latitudePadding).coerceAtLeast(-90.0),
                    (west - longitudePadding).coerceAtLeast(-180.0)
                )

                // Leave space around the markers
                val padding =
                    (32 * resources.displayMetrics.density).toInt()

                val safePadding = minOf(
                    padding,
                    mapView.width / 4,
                    mapView.height / 4
                )

                mapView.zoomToBoundingBox(
                    boundingBox,
                    false,
                    safePadding
                )

                // Prevent excessive zoom for nearby locations
                if (mapView.zoomLevelDouble > 16.0) {
                    mapView.controller.setZoom(16.0)
                }
            }

            mapView.invalidate()
        }
    }

    // Displays information about the selected movie
    private fun displayMovie(movie: Movie) {

        selectedMovieId = movie.id

        // Enable editing when a movie is selected
        editMovieButton.isEnabled = true

        mapTitleText.text = movie.title

        mapDescText.text = movie.description.ifBlank {
            "No description available"
        }

        // Convert the saved month number into a month name
        val monthNames = listOf(
            "January",
            "February",
            "March",
            "April",
            "May",
            "June",
            "July",
            "August",
            "September",
            "October",
            "November",
            "December"
        )

        val day = movie.releaseDay.toInt()
        val month = movie.releaseMonth.toInt()

        val monthName = monthNames.getOrNull(month - 1)

        // Display the movie release date
        if (monthName != null && day in 1..31) {
            mapDateText.text = "Release: $day $monthName"
        } else {
            mapDateText.text = "Release date unavailable"
        }

        // Clear the previous movie poster
        mapImageView.setImageDrawable(null)

        // Display the selected movie poster
        val imageUri = movie.imageUri

        if (!imageUri.isNullOrBlank()) {
            try {
                mapImageView.setImageURI(Uri.parse(imageUri))
            } catch (e: Exception) {
                Timber.e(e, "Unable to display movie poster")
            }
        }

        // Display a placeholder if no poster is available
        if (mapImageView.drawable == null) {
            mapImageView.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }

        Timber.i("Selected movie: ${movie.title}")
    }

    // Save the selected movie when the activity is recreated
    override fun onSaveInstanceState(outState: Bundle) {

        outState.putLong(
            "selectedMovieId",
            selectedMovieId ?: -1L
        )

        super.onSaveInstanceState(outState)
    }

    // Resume the map when the activity becomes visible
    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    // Pause the map when leaving the activity
    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    // Release map resources
    override fun onDestroy() {
        mapView.onDetach()
        super.onDestroy()
    }

    // Clear cached map tiles when memory is low
    override fun onLowMemory() {
        super.onLowMemory()
        mapView.tileProvider.clearTileCache()
        mapView.invalidate()
    }
}
