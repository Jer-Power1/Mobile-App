package org.setu.movieapp.views.addedit

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import org.setu.movieapp.views.mappicker.MapPickerView
import org.setu.movieapp.R
import java.util.Calendar
import java.util.Locale

class AddEditView : AppCompatActivity() {

    private lateinit var presenter: AddEditPresenter

    private lateinit var titleInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var selectedDateText: TextView
    private lateinit var imagePreview: ImageView
    private lateinit var selectedLocationText: TextView

    // Receives the selected movie poster
    private val imagePicker =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->

            if (uri != null) {

                try {

                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )

                } catch (_: SecurityException) {
                    // Some image providers do not allow this
                }

                presenter.selectImage(uri.toString())
            }
        }

    // Receives the selected cinema coordinates
    private val mapPicker =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {

                val data = result.data
                    ?: return@registerForActivityResult

                val latitude =
                    data.getDoubleExtra("latitude", Double.NaN)

                val longitude =
                    data.getDoubleExtra("longitude", Double.NaN)

                presenter.selectLocation(
                    latitude,
                    longitude
                )
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_add_edit)

        // Connect the layout elements
        titleInput = findViewById(R.id.titleInput)
        descriptionInput = findViewById(R.id.descriptionInput)
        selectedDateText = findViewById(R.id.selectedDateText)
        imagePreview = findViewById(R.id.imageViewAdd)
        selectedLocationText = findViewById(R.id.selectedLocationText)

        val datePickerButton =
            findViewById<Button>(R.id.datePickerButton)

        val imagePickButton =
            findViewById<Button>(R.id.imagePickButton)

        val locationButton =
            findViewById<Button>(R.id.buttonLoc)

        val saveButton =
            findViewById<Button>(R.id.saveButton)

        val cancelButton =
            findViewById<Button>(R.id.cancelButton)

        // Create the presenter
        presenter = AddEditPresenter(this)

        // Check if an existing movie is being edited
        val movieId = intent.getLongExtra("id", -1L)
            .takeIf { it != -1L }

        presenter.initialise(movieId)

        // Connect the button events
        datePickerButton.setOnClickListener {
            showDatePicker()
        }

        imagePickButton.setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        locationButton.setOnClickListener {

            presenter.openMapPicker(
                titleInput.text.toString()
            )
        }

        saveButton.setOnClickListener {

            presenter.saveMovie(
                titleInput.text.toString(),
                descriptionInput.text.toString()
            )
        }

        cancelButton.setOnClickListener {
            presenter.cancel()
        }
    }

    // Opens the map picker
    fun launchMapPicker(
        title: String,
        movieId: Long,
        latitude: Double?,
        longitude: Double?
    ) {

        val mapIntent = Intent(
            this,
            MapPickerView::class.java
        )

        // Pass the previously selected cinema location
        if (latitude != null && longitude != null) {

            mapIntent.putExtra("latitude", latitude)
            mapIntent.putExtra("longitude", longitude)
        }

        mapIntent.putExtra("movieTitle", title)
        mapIntent.putExtra("movieId", movieId)

        mapPicker.launch(mapIntent)
    }

    // Opens the release date picker
    private fun showDatePicker() {

        val calendar = Calendar.getInstance()

        val year = calendar.get(Calendar.YEAR)

        val month =
            (presenter.selectedMonth
                ?: (calendar.get(Calendar.MONTH) + 1)) - 1

        val day =
            presenter.selectedDay
                ?: calendar.get(Calendar.DAY_OF_MONTH)

        val datePicker = DatePickerDialog(
            this,
            { _, _, selectedMonthIndex, selectedDayOfMonth ->

                presenter.selectDate(
                    selectedDayOfMonth,
                    selectedMonthIndex + 1
                )
            },
            year,
            month,
            day
        )

        datePicker.show()
    }

    // Displays the edit screen heading
    fun showEditMode() {

        findViewById<TextView>(R.id.formTitle)
            .setText(R.string.edit_movie)
    }

    // Displays the existing movie details
    fun showMovieDetails(
        title: String,
        description: String
    ) {

        titleInput.setText(title)
        descriptionInput.setText(description)
    }

    // Displays the selected release date
    fun showReleaseDate(day: Int, month: Int) {

        val monthNames =
            resources.getStringArray(R.array.month_names)

        val monthName =
            monthNames.getOrNull(month - 1) ?: return

        selectedDateText.text = getString(
            R.string.selected_date_format,
            day,
            monthName
        )
    }

    // Displays the selected cinema location
    fun showLocation(latitude: Double?, longitude: Double?) {

        if (latitude != null && longitude != null) {

            selectedLocationText.text = String.format(
                Locale.US,
                getString(R.string.coordinates_format),
                latitude,
                longitude
            )

        } else {

            selectedLocationText.setText(
                R.string.no_cinema_location
            )
        }
    }

    // Displays the selected movie poster
    fun showMovieImage(imageUri: String?) {

        imagePreview.setImageDrawable(null)

        if (!imageUri.isNullOrBlank()) {

            try {

                imagePreview.setImageURI(
                    Uri.parse(imageUri)
                )

            } catch (_: Exception) {
                // Use the placeholder if the image is unavailable
            }
        }

        if (imagePreview.drawable == null) {

            imagePreview.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }
    }

    // Displays a title validation error
    fun showTitleError(@StringRes message: Int) {
        titleInput.error = getString(message)
    }

    // Displays a message to the user
    fun showMessage(
        @StringRes message: Int,
        longDuration: Boolean = false
    ) {

        val duration = if (longDuration) {
            Toast.LENGTH_LONG
        } else {
            Toast.LENGTH_SHORT
        }

        Toast.makeText(
            this,
            message,
            duration
        ).show()
    }

    // Closes the add or edit screen
    fun closeScreen() {
        finish()
    }
}