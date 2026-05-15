package com.tph.lostandfoundapp

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import java.util.Locale

class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private lateinit var etRadiusKm: EditText
    private lateinit var btnApplyRadius: Button
    private lateinit var tvMapStatus: TextView

    private var googleMap: GoogleMap? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (fineGranted || coarseGranted) {
            loadItemsUsingCurrentLocation()
        } else {
            Toast.makeText(this, "Location permission is required for radius search", Toast.LENGTH_SHORT).show()
            showAllItemsWithoutRadius()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        databaseHelper = DatabaseHelper(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        etRadiusKm = findViewById(R.id.etRadiusKm)
        btnApplyRadius = findViewById(R.id.btnApplyRadius)
        tvMapStatus = findViewById(R.id.tvMapStatus)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment

        mapFragment.getMapAsync(this)

        btnApplyRadius.setOnClickListener {
            loadItemsUsingCurrentLocation()
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        enableMyLocationIfAllowed()
        loadItemsUsingCurrentLocation()
    }

    private fun hasLocationPermission(): Boolean {
        val finePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val coarsePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        return finePermission == PackageManager.PERMISSION_GRANTED ||
                coarsePermission == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    private fun enableMyLocationIfAllowed() {
        if (hasLocationPermission()) {
            googleMap?.isMyLocationEnabled = true
        }
    }

    private fun loadItemsUsingCurrentLocation() {
        if (googleMap == null) {
            return
        }

        if (!hasLocationPermission()) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
            return
        }

        enableMyLocationIfAllowed()
        getCurrentLocationForRadiusSearch()
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocationForRadiusSearch() {
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { location ->
            if (location != null) {
                showItemsWithinRadius(location)
            } else {
                Toast.makeText(
                    this,
                    "Could not get current location. Showing all saved items.",
                    Toast.LENGTH_SHORT
                ).show()

                showAllItemsWithoutRadius()
            }
        }.addOnFailureListener {
            Toast.makeText(
                this,
                "Failed to get current location. Showing all saved items.",
                Toast.LENGTH_SHORT
            ).show()

            showAllItemsWithoutRadius()
        }
    }

    private fun getRadiusKm(): Double {
        val radiusText = etRadiusKm.text.toString().trim()
        return radiusText.toDoubleOrNull() ?: 10.0
    }

    private fun showItemsWithinRadius(userLocation: Location) {
        val map = googleMap ?: return
        val radiusKm = getRadiusKm()
        val items = databaseHelper.getAllItems()

        map.clear()

        val userLatLng = LatLng(userLocation.latitude, userLocation.longitude)

        map.addMarker(
            MarkerOptions()
                .position(userLatLng)
                .title("Your Current Location")
        )

        var shownCount = 0

        for (item in items) {
            val distanceResults = FloatArray(1)

            Location.distanceBetween(
                userLocation.latitude,
                userLocation.longitude,
                item.latitude,
                item.longitude,
                distanceResults
            )

            val distanceKm = distanceResults[0] / 1000.0

            if (distanceKm <= radiusKm) {
                val itemLatLng = LatLng(item.latitude, item.longitude)

                val distanceText = String.format(
                    Locale.getDefault(),
                    "%.2f",
                    distanceKm
                )

                map.addMarker(
                    MarkerOptions()
                        .position(itemLatLng)
                        .title("${item.postType}: ${item.category}")
                        .snippet("${item.description} - $distanceText km away")
                )

                shownCount++
            }
        }

        map.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 12f))

        tvMapStatus.text = "Showing $shownCount item(s) within $radiusKm km of your current location."
    }

    private fun showAllItemsWithoutRadius() {
        val map = googleMap ?: return
        val items = databaseHelper.getAllItems()

        map.clear()

        if (items.isEmpty()) {
            tvMapStatus.text = "No saved lost or found items to show."
            return
        }

        var firstItemPosition: LatLng? = null

        for (item in items) {
            val itemLatLng = LatLng(item.latitude, item.longitude)

            if (firstItemPosition == null) {
                firstItemPosition = itemLatLng
            }

            map.addMarker(
                MarkerOptions()
                    .position(itemLatLng)
                    .title("${item.postType}: ${item.category}")
                    .snippet(item.description)
            )
        }

        firstItemPosition?.let {
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(it, 11f))
        }

        tvMapStatus.text = "Showing all ${items.size} saved item(s). Current location was unavailable."
    }
}