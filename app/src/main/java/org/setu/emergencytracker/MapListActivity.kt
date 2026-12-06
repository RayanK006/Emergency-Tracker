
package org.setu.emergencytracker
import android.widget.Button
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.util.BoundingBox
import android.content.Intent

class MapListActivity : AppCompatActivity() {

    private lateinit var mapView: MapView

    private lateinit var txtTitle: TextView
    private lateinit var txtDescription: TextView
    private lateinit var imgPlace: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().load(
            applicationContext,
            getSharedPreferences("osmdroid", MODE_PRIVATE)
        )

        Configuration.getInstance().userAgentValue = packageName

        setContentView(R.layout.activity_map_list)

        // Initialise views
        mapView = findViewById(R.id.mapList)
        txtTitle = findViewById(R.id.mapTitleText)
        txtDescription = findViewById(R.id.mapDescText)
        imgPlace = findViewById(R.id.mapImageView)

        // Configure OpenStreetMap
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        // Show map attribution
        mapView.overlays.add(CopyrightOverlay(this))

        editButton = findViewById(R.id.mapEditButton)

        editButton.setOnClickListener {
            selectedService?.let { service ->
                val intent = Intent(this, AddEditActivity::class.java)
                intent.putExtra("id", service.id)
                startActivity(intent)
            }
        }

        findViewById<Button>(R.id.mapReturnButton).setOnClickListener {
            finish()
        }
    }

    private var selectedService: Service? = null
    private lateinit var editButton: Button
    private fun loadMarkers() {

        val services = AppData.services.findAll()


        if (services.isEmpty()) {
            txtTitle.text = "No services available"
            txtDescription.text = "Add an emergency service first."

            imgPlace.setImageResource(
                android.R.drawable.ic_menu_gallery
            )

            mapView.controller.setZoom(12.0)
            mapView.controller.setCenter(
                GeoPoint(52.245954, -7.139539)
            )

            mapView.invalidate()
            return
        }

        services.forEach { service ->

            val position = GeoPoint(
                service.x,
                service.y
            )

            val marker = Marker(mapView)

            marker.position = position
            marker.title = service.title
            marker.snippet = service.desc

            marker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )

            // Handle marker selection
            marker.setOnMarkerClickListener { _, _ ->
                displayPlace(service)
                true
            }
            mapView.overlays.add(marker)
        }

        val points = services.map {
            GeoPoint(it.x, it.y)
        }

        if (points.size == 1) {
            mapView.controller.setZoom(16.0)
            mapView.controller.setCenter(points.first())
        } else {
            val boundingBox = BoundingBox.fromGeoPoints(points)

            mapView.post {
                mapView.zoomToBoundingBox(
                    boundingBox, false, 80, 18.0, null
                )
            }
        }

        mapView.invalidate()
    }

    private fun displayPlace(service: Service) {

        selectedService = service
        editButton.isEnabled = true

        txtTitle.text = service.title
        txtDescription.text = service.desc

        if (service.imageUri != null) {
            imgPlace.setImageURI(
                Uri.parse(service.imageUri)
            )
        } else {
            imgPlace.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()

        selectedService = null
        editButton.isEnabled = false

        txtTitle.text = "Select a Service"
        txtDescription.text = "Tap a marker to view service details"
        imgPlace.setImageResource(
            android.R.drawable.ic_menu_gallery
        )

        mapView.overlays.clear()
        mapView.overlays.add(CopyrightOverlay(this))

        loadMarkers()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    override fun onDestroy() {
        mapView.onDetach()
        super.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()

        mapView.tileProvider.clearTileCache()
        mapView.invalidate()
    }
}
