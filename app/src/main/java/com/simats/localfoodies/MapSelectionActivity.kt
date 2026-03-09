package com.simats.localfoodies

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.preference.PreferenceManager
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.floatingactionbutton.FloatingActionButton
import org.osmdroid.config.Configuration
import org.osmdroid.events.DelayedMapListener
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import java.util.Locale

class MapSelectionActivity : AppCompatActivity() {

    private lateinit var map: MapView
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var tvSelectedAddress: TextView
    private lateinit var tvSelectedSubAddress: TextView
    private lateinit var btnConfirm: AppCompatButton
    
    private var selectedGeoPoint: GeoPoint? = null
    private var selectedAddressString: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize osmdroid configuration
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this))
        
        setContentView(R.layout.activity_map_selection)

        map = findViewById(R.id.map)
        tvSelectedAddress = findViewById(R.id.tvSelectedAddress)
        tvSelectedSubAddress = findViewById(R.id.tvSelectedSubAddress)
        btnConfirm = findViewById(R.id.btnConfirmLocation)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val fabLocate = findViewById<FloatingActionButton>(R.id.fabCurrentLocation)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setupMap()

        btnBack.setOnClickListener { finish() }
        
        fabLocate.setOnClickListener {
            checkPermissionAndGetLocation()
        }

        btnConfirm.setOnClickListener {
            if (selectedGeoPoint != null) {
                val resultIntent = Intent().apply {
                    putExtra("lat", selectedGeoPoint!!.latitude)
                    putExtra("lng", selectedGeoPoint!!.longitude)
                    putExtra("address", selectedAddressString)
                    
                    // Add granular details
                    val addressParts = selectedAddressString.split(",")
                    if (addressParts.isNotEmpty()) {
                        putExtra("area", addressParts[0].trim())
                        if (addressParts.size > 1) {
                            putExtra("city", addressParts[1].trim())
                        }
                    }
                }
                setResult(RESULT_OK, resultIntent)
                finish()
            }
        }
    }

    private fun setupMap() {
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setBuiltInZoomControls(false)
        map.setMultiTouchControls(true)
        
        val mapController = map.controller
        mapController.setZoom(17.0)
        
        // Default location (Chennai)
        val startPoint = GeoPoint(13.0827, 80.2707)
        mapController.setCenter(startPoint)

        map.addMapListener(DelayedMapListener(object : MapListener {
            override fun onScroll(event: ScrollEvent?): Boolean {
                updatePosition()
                return true
            }

            override fun onZoom(event: ZoomEvent?): Boolean {
                updatePosition()
                return true
            }
        }, 500)) // Delay reverse geocoding by 500ms to avoid spamming

        checkPermissionAndGetLocation()
    }

    private fun updatePosition() {
        val center = map.mapCenter as GeoPoint
        selectedGeoPoint = center
        reverseGeocode(center)
    }

    private fun checkPermissionAndGetLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1001)
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val current = GeoPoint(location.latitude, location.longitude)
                map.controller.animateTo(current)
            }
        }
    }

    private fun reverseGeocode(geoPoint: GeoPoint) {
        android.util.Log.d("MapSelection", "Reverse geocoding for: ${geoPoint.latitude}, ${geoPoint.longitude}")
        
        runOnUiThread {
            btnConfirm.isEnabled = false
            btnConfirm.alpha = 0.5f
            tvSelectedAddress.text = "Locating..."
        }

        // Use a background thread for Geocoding to avoid blocking UI
        kotlin.concurrent.thread {
            try {
                val geocoder = Geocoder(this, Locale.getDefault())
                // Use synchronous call but on background thread
                val addresses = geocoder.getFromLocation(geoPoint.latitude, geoPoint.longitude, 1)
                
                runOnUiThread {
                    btnConfirm.isEnabled = true
                    btnConfirm.alpha = 1.0f
                    if (!addresses.isNullOrEmpty()) {
                        val address = addresses[0]
                        val village = address.subLocality ?: address.locality ?: address.featureName ?: "Unknown Place"
                        val city = address.subAdminArea ?: address.adminArea ?: address.locality ?: ""
                        
                        android.util.Log.d("MapSelection", "Found address: $village, $city")
                        
                        selectedAddressString = if (city.isNotEmpty()) "$village, $city" else village
                        tvSelectedAddress.text = village
                        tvSelectedSubAddress.text = address.getAddressLine(0)
                    } else {
                        android.util.Log.w("MapSelection", "No address found for these coordinates")
                        tvSelectedAddress.text = "Unknown Location"
                        tvSelectedSubAddress.text = "Unable to fetch address details"
                        selectedAddressString = "Unknown Location"
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("MapSelection", "Geocoder error: ${e.message}")
                runOnUiThread {
                    btnConfirm.isEnabled = true
                    btnConfirm.alpha = 1.0f
                    tvSelectedAddress.text = "Geocoder Error"
                    tvSelectedSubAddress.text = e.message ?: "Network error"
                    selectedAddressString = "Unknown Location"
                }
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            checkPermissionAndGetLocation()
        }
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        super.onPause()
        map.onPause()
    }
}
