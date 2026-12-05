package org.setu.movieapp.views.mappicker

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.LocationManager
import android.os.Bundle
import android.os.CancellationSignal
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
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

    private var locationRequest: CancellationSignal? = null

    // Receives the result of the permission request
    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) {

            if (hasLocationPermission()) {
                getCurrentLocation()
            } else {
                showMessage(R.string.location_permission_denied)
            }
        }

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

                cancelLocationRequest()

                presenter.selectLocation(
                    p.latitude,
                    p.longitude
                )

                return true
            }

            override fun longPressHelper(
                p: GeoPoint
            ): Boolean {

                cancelLocationRequest()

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

        val currentLocationButton =
            findViewById<Button>(R.id.currentLocationButton)

        // Send the button event to the presenter
        currentLocationButton.setOnClickListener {
            presenter.doCurrentLocation()
        }

        // Confirm the selected cinema location
        confirmButton.setOnClickListener {
            cancelLocationRequest()
            presenter.confirmLocation()
        }
    }

    // Checks whether location permission has been granted
    private fun hasLocationPermission(): Boolean {

        val fineLocation = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val coarseLocation = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        return fineLocation == PackageManager.PERMISSION_GRANTED ||
                coarseLocation == PackageManager.PERMISSION_GRANTED
    }

    // Requests permission if it has not already been granted
    fun requestCurrentLocation() {

        if (hasLocationPermission()) {
            getCurrentLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Retrieves the current device coordinates
    @SuppressLint("MissingPermission")
    private fun getCurrentLocation() {

        if (!hasLocationPermission()) {
            return
        }

        val locationManager =
            getSystemService(LOCATION_SERVICE) as LocationManager

        val hasFineLocation = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        cancelLocationRequest()

        // Choose an available location provider
        val provider = when {

            hasFineLocation &&
                    locationManager.isProviderEnabled(
                        LocationManager.GPS_PROVIDER
                    ) -> LocationManager.GPS_PROVIDER

            locationManager.isProviderEnabled(
                LocationManager.NETWORK_PROVIDER
            ) -> LocationManager.NETWORK_PROVIDER

            else -> {
                presenter.locationUnavailable()
                return
            }
        }

        val cancellationSignal = CancellationSignal()
        locationRequest = cancellationSignal

        showMessage(R.string.finding_location)

        try {

            LocationManagerCompat.getCurrentLocation(
                locationManager,
                provider,
                cancellationSignal,
                ContextCompat.getMainExecutor(this)
            ) { location ->

                if (!cancellationSignal.isCanceled &&
                    !isFinishing && !isDestroyed
                ) {

                    locationRequest = null

                    // Pass the location result to the presenter
                    if (location != null) {

                        presenter.selectCurrentLocation(
                            location.latitude,
                            location.longitude
                        )

                    } else {
                        presenter.locationUnavailable()
                    }
                }
            }

        } catch (e: SecurityException) {
            cancelLocationRequest()
            showMessage(R.string.location_permission_required)

        } catch (e: IllegalArgumentException) {
            cancelLocationRequest()
            presenter.locationUnavailable()
        }
    }

    // Cancels an unfinished location request
    private fun cancelLocationRequest() {
        locationRequest?.cancel()
        locationRequest = null
    }

    // Displays a short message to the user
    fun showMessage(@StringRes message: Int) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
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

        // Use the default title if no movie title was entered
        selectedMarker?.title = title.ifBlank {
            getString(R.string.selected_cinema_location)
        }

        selectedMarker?.snippet =
            getString(R.string.selected_cinema_location)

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

    // Pause the map and cancel pending location requests
    override fun onPause() {
        super.onPause()

        cancelLocationRequest()

        map.onPause()
    }

    // Release map resources when closing the activity
    override fun onDestroy() {

        cancelLocationRequest()

        map.onDetach()

        super.onDestroy()
    }
}