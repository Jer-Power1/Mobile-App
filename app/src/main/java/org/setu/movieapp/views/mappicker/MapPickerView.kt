package org.setu.movieapp.views.mappicker

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.setu.movieapp.R

class MapPickerView : AppCompatActivity() {

    private lateinit var presenter: MapPickerPresenter

    private lateinit var map: MapView
    private var selectedMarker: Marker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Identifies the app when requesting map data
        Configuration.getInstance().userAgentValue = packageName

        setContentView(R.layout.activity_map_picker)

        map = findViewById(R.id.map)

        // Set up the OpenStreetMap map
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)

        // Create the presenter
        presenter = MapPickerPresenter(this)

        // Receive the current movie details
        val movieTitle =
            intent.getStringExtra("movieTitle") ?: ""

        val editingMovieId =
            intent.getLongExtra("movieId", -1L)

        val latitude =
            intent.getDoubleExtra("latitude", Double.NaN)

        val longitude =
            intent.getDoubleExtra("longitude", Double.NaN)

        // Send map selection events to the presenter
        val receiver = object : MapEventsReceiver {

            override fun singleTapConfirmedHelper(
                p: GeoPoint
            ): Boolean {

                presenter.selectLocation(
                    p.latitude,
                    p.longitude
                )

                return true
            }

            override fun longPressHelper(
                p: GeoPoint
            ): Boolean {

                presenter.selectLocation(
                    p.latitude,
                    p.longitude
                )

                return true
            }
        }

        map.overlays.add(MapEventsOverlay(receiver))

        // Initialise the selected location and saved markers
        presenter.initialise(
            movieTitle,
            editingMovieId,
            latitude,
            longitude
        )

        val confirmButton =
            findViewById<Button>(R.id.confirmLocationButton)

        // Confirm the selected cinema location
        confirmButton.setOnClickListener {

            presenter.confirmLocation()
        }
    }

    // Centres the map on the selected location
    fun centreMap(
        latitude: Double,
        longitude: Double
    ) {

        map.controller.setZoom(18.0)

        map.controller.setCenter(
            GeoPoint(latitude, longitude)
        )
    }

    // Displays a previously saved movie location
    fun showExistingMarker(
        latitude: Double,
        longitude: Double,
        title: String,
        description: String
    ) {

        val marker = Marker(map)

        marker.position = GeoPoint(
            latitude,
            longitude
        )

        marker.title = title
        marker.snippet = description

        marker.setAnchor(
            Marker.ANCHOR_CENTER,
            Marker.ANCHOR_BOTTOM
        )

        // Saved movie locations use blue markers
        marker.icon?.let { icon ->

            marker.icon = icon.mutate().apply {

                setTint(Color.parseColor("#2196F3"))
            }
        }

        map.overlays.add(marker)

        map.invalidate()
    }

    // Creates or moves the selected location marker
    fun showSelectedMarker(
        latitude: Double,
        longitude: Double,
        title: String
    ) {

        if (selectedMarker == null) {

            val marker = Marker(map)

            marker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )

            // The selected location uses a purple marker
            marker.icon?.let { icon ->

                marker.icon = icon.mutate().apply {

                    setTint(Color.parseColor("#7856FF"))
                }
            }

            selectedMarker = marker

            map.overlays.add(marker)
        }

        selectedMarker?.closeInfoWindow()

        selectedMarker?.position = GeoPoint(
            latitude,
            longitude
        )

        selectedMarker?.title = title

        selectedMarker?.snippet =
            "Selected Cinema Location"

        map.invalidate()
    }

    // Returns the selected coordinates to the movie form
    fun returnLocation(
        latitude: Double,
        longitude: Double
    ) {

        val result = Intent()

        result.putExtra("latitude", latitude)
        result.putExtra("longitude", longitude)

        setResult(RESULT_OK, result)

        finish()
    }

    // Resume the map when the activity becomes visible
    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    // Pause the map when leaving the activity
    override fun onPause() {
        super.onPause()
        map.onPause()
    }

    // Release map resources when closing the activity
    override fun onDestroy() {
        map.onDetach()
        super.onDestroy()
    }
}
