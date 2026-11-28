
package org.setu.movieapp

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import timber.log.Timber

class MapListActivity : AppCompatActivity() {

    private lateinit var mapView: MapView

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

        // Initialise the map
        mapView = findViewById(R.id.mapList)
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

    // Loads markers for movies with saved cinema locations
    private fun loadMarkers() {

        val movies = AppData.movies.findAll()

        var firstLocation: GeoPoint? = null
        var markerCount = 0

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

            mapView.overlays.add(marker)

            // Remember the first saved cinema location
            if (firstLocation == null) {
                firstLocation = location
            }

            markerCount++
        }

        // Centre the map on the first saved location
        firstLocation?.let {
            mapView.controller.setCenter(it)
        }

        // Refresh the map
        mapView.invalidate()

        Timber.i("Loaded $markerCount cinema markers")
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
