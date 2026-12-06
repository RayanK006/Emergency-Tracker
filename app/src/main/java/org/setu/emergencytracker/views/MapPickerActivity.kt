package org.setu.emergencytracker.views

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.setu.emergencytracker.R
import org.setu.emergencytracker.models.Service

class MapPickerActivity : AppCompatActivity() {

    private lateinit var map: MapView
    private var marker: Marker? = null

    private lateinit var presenter: MapPickerPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().load(
            applicationContext,
            getSharedPreferences("osmdroid", MODE_PRIVATE)
        )

        Configuration.getInstance().userAgentValue = packageName

        setContentView(R.layout.activity_map_picker)

        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)

        presenter = MapPickerPresenter(this)

        val lat = intent.getDoubleExtra("latitude", 52.245954)
        val lon = intent.getDoubleExtra("longitude", -7.139539)
        val title = intent.getStringExtra("title")

        presenter.doLoad(lat, lon, title)

        val receiver = object : MapEventsReceiver {

            override fun singleTapConfirmedHelper(
                point: GeoPoint
            ): Boolean {
                presenter.doSelectLocation(point)
                return true
            }

            override fun longPressHelper(
                point: GeoPoint
            ): Boolean {
                presenter.doSelectLocation(point)
                return true
            }
        }

        map.overlays.add(0, MapEventsOverlay(receiver))

        findViewById<Button>(
            R.id.confirmLocationButton
        ).setOnClickListener {
            presenter.doConfirmLocation()
        }
    }

    fun centreMap(point: GeoPoint) {
        map.controller.setZoom(18.0)
        map.controller.setCenter(point)
    }

    fun showSelectedPoint(point: GeoPoint, title: String) {

        if (marker == null) {
            marker = Marker(map).apply {

                icon = ContextCompat.getDrawable(
                    this@MapPickerActivity,
                    android.R.drawable.ic_menu_mylocation
                )

                setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
                )
            }

            map.overlays.add(marker)
        }

        marker?.position = point
        marker?.title = title

        map.invalidate()
    }

    fun returnLocation(latitude: Double, longitude: Double) {

        val result = intent
            .putExtra("latitude", latitude)
            .putExtra("longitude", longitude)

        setResult(RESULT_OK, result)
        finish()
    }

    fun showExistingMarkers(services: List<Service>) {

        services.forEach { service ->

            val point = GeoPoint(
                service.x,
                service.y
            )

            val marker = Marker(map).apply {

                position = point
                title = service.title
                snippet = service.desc

                setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
                )
            }

            map.overlays.add(marker)
        }

        map.invalidate()
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        map.onPause()
        super.onPause()
    }
}
