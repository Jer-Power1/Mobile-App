package org.setu.movieapp.views.maplist

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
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
import org.setu.movieapp.R
import org.setu.movieapp.models.Movie
import org.setu.movieapp.views.addedit.AddEditView
import timber.log.Timber

class MapListView : AppCompatActivity() {

    private lateinit var presenter: MapListPresenter

    private lateinit var mapView: MapView
    private lateinit var mapTitleText: TextView
    private lateinit var mapDescText: TextView
    private lateinit var mapDateText: TextView
    private lateinit var mapImageView: ImageView
    private lateinit var mapInstructions: TextView
    private lateinit var editMovieButton: Button

    // Refresh the map after returning from editing
    private val editMovieLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {

        presenter.loadMarkers()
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

        // Create the presenter
        presenter = MapListPresenter(this)

        // Return to the main menu
        mapReturnButton.setOnClickListener {

            presenter.returnToMenu()
        }

        // Open the selected movie for editing
        editMovieButton.setOnClickListener {

            presenter.editSelectedMovie()
        }

        // Initialise the map
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        showDefaultLocation()

        // Restore the selected movie if the activity is recreated
        val selectedMovieId = savedInstanceState
            ?.getLong("selectedMovieId", -1L)
            ?.takeIf { it != -1L }

        // Load saved cinema locations
        presenter.initialise(selectedMovieId)
    }

    // Set Waterford as the default map location
    private fun showDefaultLocation() {

        mapView.controller.setZoom(12.0)

        mapView.controller.setCenter(
            GeoPoint(52.245954, -7.139539)
        )
    }

    // Removes existing markers before refreshing
    fun clearMarkers() {

        mapView.overlays.removeAll {
            it is Marker
        }

        mapView.invalidate()
    }

    // Displays saved cinema locations
    fun showMarkers(movies: List<Movie>) {

        val locations = ArrayList<GeoPoint>()

        for (movie in movies) {

            val latitude = movie.latitude ?: continue
            val longitude = movie.longitude ?: continue

            val location = GeoPoint(
                latitude,
                longitude
            )

            val marker = Marker(mapView)

            marker.position = location
            marker.title = movie.title
            marker.snippet = movie.description

            marker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )

            // Send marker selection events to the presenter
            marker.setOnMarkerClickListener { _, _ ->

                presenter.selectMovie(movie.id)

                true
            }

            mapView.overlays.add(marker)

            locations.add(location)
        }

        zoomToLocations(locations)

        mapView.invalidate()
    }

    // Displays instructions above the map
    fun showMapInstructions(@StringRes message: Int) {

        mapInstructions.setText(message)
    }

    // Resets the movie information panel
    fun clearSelection() {

        mapTitleText.setText(R.string.no_movie_selected)

        mapDescText.setText(R.string.select_marker_message)

        mapDateText.setText(R.string.release_date)

        mapImageView.setImageResource(
            android.R.drawable.ic_menu_gallery
        )

        editMovieButton.isEnabled = false
    }

    // Displays a message when no cinema locations are saved
    fun showEmptyMap(@StringRes message: Int) {

        mapInstructions.setText(R.string.no_saved_locations)

        mapTitleText.setText(R.string.no_cinema_locations)

        mapDescText.setText(message)

        mapDateText.text = ""

        mapImageView.setImageResource(
            android.R.drawable.ic_menu_gallery
        )

        editMovieButton.isEnabled = false

        showDefaultLocation()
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

    // Formats the release date using string resources
    private fun formatReleaseDate(
        day: Int,
        month: Int
    ): String {

        val monthNames =
            resources.getStringArray(R.array.month_names)

        val monthName =
            monthNames.getOrNull(month - 1)

        return if (monthName != null && day in 1..31) {

            getString(
                R.string.map_release_date_format,
                day,
                monthName
            )

        } else {

            getString(R.string.release_date_unavailable)
        }
    }

    // Displays information supplied by the presenter
    fun showMovieDetails(
        title: String,
        description: String,
        releaseDay: Int,
        releaseMonth: Int,
        imageUri: String?
    ) {

        editMovieButton.isEnabled = true

        mapTitleText.text = title

        mapDescText.text = description.ifBlank {
            getString(R.string.no_description)
        }

        mapDateText.text = formatReleaseDate(
            releaseDay,
            releaseMonth
        )

        // Clear the previous movie poster
        mapImageView.setImageDrawable(null)

        // Display the selected movie poster
        if (!imageUri.isNullOrBlank()) {

            try {

                mapImageView.setImageURI(
                    Uri.parse(imageUri)
                )

            } catch (e: Exception) {

                Timber.e(
                    e,
                    "Unable to display movie poster"
                )
            }
        }

        // Display a placeholder if no poster is available
        if (mapImageView.drawable == null) {

            mapImageView.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }
    }

    // Opens the existing movie editing screen
    fun openEditMovie(movieId: Long) {

        val editIntent = Intent(
            this,
            AddEditView::class.java
        )

        editIntent.putExtra("id", movieId)

        editMovieLauncher.launch(editIntent)
    }

    // Closes the cinema map screen
    fun closeScreen() {

        finish()
    }

    // Save the selected movie when the activity is recreated
    override fun onSaveInstanceState(outState: Bundle) {

        outState.putLong(
            "selectedMovieId",
            presenter.selectedMovieId ?: -1L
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