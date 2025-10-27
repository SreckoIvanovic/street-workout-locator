package com.example.streetworkoutlocator

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.streetworkoutlocator.databinding.ActivityMapBinding
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.events.MapEventsReceiver

class MapActivity : AppCompatActivity() {

    companion object {
        private const val REQ_LOCATION = 2001

        const val EXTRA_LAT = "extra_lat"
        const val EXTRA_LON = "extra_lon"
    }

    private lateinit var binding: ActivityMapBinding
    private var myLocationOverlay: MyLocationNewOverlay? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName

        binding = ActivityMapBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMap()
        setupMapLongPressAdd()
        addParkMarkers()

        requestLocationIfNeeded()
    }

    private fun setupMap() {
        binding.map.setTileSource(TileSourceFactory.MAPNIK)
        binding.map.setMultiTouchControls(true)

        val startPoint = if (ParkRepository.parks.isNotEmpty()) {
            val p = ParkRepository.parks[0]
            GeoPoint(p.latitude, p.longitude)
        } else {
            GeoPoint(46.5547, 15.6459) // Maribor fallback
        }

        binding.map.controller.setZoom(14.5)
        binding.map.controller.setCenter(startPoint)
    }

    private fun setupMapLongPressAdd() {
        val receiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                return false
            }

            override fun longPressHelper(p: GeoPoint?): Boolean {
                if (p == null) return false

                Toast.makeText(
                    this@MapActivity,
                    getString(R.string.map_longpress_add_hint),
                    Toast.LENGTH_SHORT
                ).show()

                val intent = Intent(this@MapActivity, AddEditParkActivity::class.java)
                intent.putExtra(EXTRA_LAT, p.latitude)
                intent.putExtra(EXTRA_LON, p.longitude)
                startActivity(intent)

                return true
            }
        }
        binding.map.overlays.removeAll { it is MapEventsOverlay }
        binding.map.overlays.add(MapEventsOverlay(receiver))
    }

    private fun addParkMarkers() {
        binding.map.overlays.removeAll { it is Marker }

        for (p in ParkRepository.parks) {
            val marker = Marker(binding.map)
            marker.position = GeoPoint(p.latitude, p.longitude)
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            marker.title = p.name
            marker.subDescription = getString(
                R.string.marker_desc_format,
                p.equipment,
                p.rating
            )

            marker.setOnMarkerClickListener { _, _ ->
                val intent = Intent(this, AddEditParkActivity::class.java)
                intent.putExtra(AddEditParkActivity.EXTRA_PARK_ID, p.id)
                startActivity(intent)
                true
            }

            binding.map.overlays.add(marker)
        }

        binding.map.invalidate()
    }

    private fun requestLocationIfNeeded() {
        val fine = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)

        if (fine != PackageManager.PERMISSION_GRANTED && coarse != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                REQ_LOCATION
            )
            return
        }

        enableMyLocation()
    }

    private fun enableMyLocation() {
        if (myLocationOverlay != null) return

        myLocationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(this), binding.map).apply {
            enableMyLocation()
            enableFollowLocation()

            // Kad uhvati lokaciju, centriraj mapu
            runOnFirstFix {
                val loc = myLocation
                if (loc != null) {
                    runOnUiThread {
                        binding.map.controller.animateTo(loc)
                        binding.map.controller.setZoom(16.0)
                    }
                }
            }
        }

        binding.map.overlays.add(myLocationOverlay)
        binding.map.invalidate()
    }

    override fun onResume() {
        super.onResume()
        binding.map.onResume()

        addParkMarkers()
    }

    override fun onPause() {
        super.onPause()
        binding.map.onPause()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == REQ_LOCATION &&
            grantResults.isNotEmpty() &&
            grantResults.any { it == PackageManager.PERMISSION_GRANTED }
        ) {
            enableMyLocation()
        }
    }
}