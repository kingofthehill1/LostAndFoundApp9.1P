package com.tph.lostandfoundapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.Autocomplete
import com.google.android.libraries.places.widget.AutocompleteActivity
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode
import java.util.Locale

class CreateAdvertActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private lateinit var rbLost: RadioButton
    private lateinit var rbFound: RadioButton
    private lateinit var spinnerCategory: Spinner
    private lateinit var etName: EditText
    private lateinit var etPhone: EditText
    private lateinit var etDescription: EditText
    private lateinit var etItemDate: EditText
    private lateinit var etLocation: EditText
    private lateinit var btnGetCurrentLocation: Button
    private lateinit var tvCoordinates: TextView
    private lateinit var ivSelectedImage: ImageView
    private lateinit var btnChooseImage: Button
    private lateinit var btnSaveAdvert: Button

    private var selectedImageUri: Uri? = null
    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri

            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )

            ivSelectedImage.setImageURI(uri)
        }
    }

    private val autocompleteLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val place = Autocomplete.getPlaceFromIntent(result.data!!)

            val latLng = place.latLng
            if (latLng != null) {
                selectedLatitude = latLng.latitude
                selectedLongitude = latLng.longitude

                etLocation.setText(place.address ?: place.name ?: "Selected location")
                updateCoordinateText()
            }
        } else if (result.resultCode == AutocompleteActivity.RESULT_ERROR && result.data != null) {
            val status = Autocomplete.getStatusFromIntent(result.data!!)
            Toast.makeText(this, status.statusMessage ?: "Location error", Toast.LENGTH_SHORT).show()
        }
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (fineGranted || coarseGranted) {
            getCurrentLocation()
        } else {
            Toast.makeText(this, "Location permission is required", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_advert)

        databaseHelper = DatabaseHelper(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        if (!Places.isInitialized()) {
            Places.initialize(applicationContext, getString(R.string.google_maps_key))
        }

        rbLost = findViewById(R.id.rbLost)
        rbFound = findViewById(R.id.rbFound)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        etName = findViewById(R.id.etName)
        etPhone = findViewById(R.id.etPhone)
        etDescription = findViewById(R.id.etDescription)
        etItemDate = findViewById(R.id.etItemDate)
        etLocation = findViewById(R.id.etLocation)
        btnGetCurrentLocation = findViewById(R.id.btnGetCurrentLocation)
        tvCoordinates = findViewById(R.id.tvCoordinates)
        ivSelectedImage = findViewById(R.id.ivSelectedImage)
        btnChooseImage = findViewById(R.id.btnChooseImage)
        btnSaveAdvert = findViewById(R.id.btnSaveAdvert)

        setupCategorySpinner()

        etLocation.setOnClickListener {
            openLocationAutocomplete()
        }

        btnGetCurrentLocation.setOnClickListener {
            checkLocationPermissionAndFetch()
        }

        btnChooseImage.setOnClickListener {
            imagePickerLauncher.launch(arrayOf("image/*"))
        }

        btnSaveAdvert.setOnClickListener {
            saveAdvert()
        }
    }

    private fun setupCategorySpinner() {
        val categories = arrayOf(
            "Electronics",
            "Pets",
            "Wallets",
            "Keys",
            "Bags",
            "Documents",
            "Other"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            categories
        )

        spinnerCategory.adapter = adapter
    }

    private fun openLocationAutocomplete() {
        val fields = listOf(
            Place.Field.ID,
            Place.Field.NAME,
            Place.Field.ADDRESS,
            Place.Field.LAT_LNG
        )

        val intent = Autocomplete.IntentBuilder(
            AutocompleteActivityMode.FULLSCREEN,
            fields
        ).build(this)

        autocompleteLauncher.launch(intent)
    }

    private fun checkLocationPermissionAndFetch() {
        val finePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val coarsePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (finePermission == PackageManager.PERMISSION_GRANTED ||
            coarsePermission == PackageManager.PERMISSION_GRANTED
        ) {
            getCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun getCurrentLocation() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    selectedLatitude = location.latitude
                    selectedLongitude = location.longitude

                    val address = getAddressFromCoordinates(
                        location.latitude,
                        location.longitude
                    )

                    etLocation.setText(address)
                    updateCoordinateText()
                } else {
                    Toast.makeText(
                        this,
                        "Could not get current location. Try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to get current location", Toast.LENGTH_SHORT).show()
            }
    }

    private fun getAddressFromCoordinates(latitude: Double, longitude: Double): String {
        return try {
            val geocoder = Geocoder(this, Locale.getDefault())
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)

            if (!addresses.isNullOrEmpty()) {
                addresses[0].getAddressLine(0)
            } else {
                "Current Location ($latitude, $longitude)"
            }
        } catch (e: Exception) {
            "Current Location ($latitude, $longitude)"
        }
    }

    private fun updateCoordinateText() {
        val lat = selectedLatitude
        val lng = selectedLongitude

        if (lat != null && lng != null) {
            tvCoordinates.text = "Latitude: $lat\nLongitude: $lng"
        } else {
            tvCoordinates.text = "No location selected yet"
        }
    }

    private fun saveAdvert() {
        val postType = if (rbLost.isChecked) "Lost" else "Found"
        val category = spinnerCategory.selectedItem.toString()
        val name = etName.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val itemDate = etItemDate.text.toString().trim()
        val location = etLocation.text.toString().trim()
        val imageUriString = selectedImageUri?.toString() ?: ""

        val latitude = selectedLatitude
        val longitude = selectedLongitude

        if (name.isEmpty() || phone.isEmpty() || description.isEmpty() ||
            itemDate.isEmpty() || location.isEmpty()
        ) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (latitude == null || longitude == null) {
            Toast.makeText(this, "Please select a location", Toast.LENGTH_SHORT).show()
            return
        }

        if (imageUriString.isEmpty()) {
            Toast.makeText(this, "Please choose an image", Toast.LENGTH_SHORT).show()
            return
        }

        val success = databaseHelper.insertItem(
            postType = postType,
            name = name,
            phone = phone,
            description = description,
            itemDate = itemDate,
            location = location,
            category = category,
            imageUri = imageUriString,
            latitude = latitude,
            longitude = longitude
        )

        if (success) {
            Toast.makeText(this, "Advert saved successfully", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Error saving advert", Toast.LENGTH_SHORT).show()
        }
    }
}