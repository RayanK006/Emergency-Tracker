package org.setu.emergencytracker.views

import org.osmdroid.util.GeoPoint

class MapPickerPresenter(private val view: MapPickerActivity) {

    private var selectedPoint: GeoPoint? = null
    private var selectedTitle = "Selected location"

    fun doLoad(latitude: Double, longitude: Double, title: String?) {

        selectedTitle = title?.takeIf {
            it.isNotBlank()
        } ?: "Selected location"

        val start = GeoPoint(latitude, longitude)

        view.centreMap(start)

        doSelectLocation(start)

        view.showExistingMarkers(
            AppData.services.findAll()
        )
    }

    fun doSelectLocation(point: GeoPoint) {
        selectedPoint = point

        view.showSelectedPoint(point, selectedTitle)
    }

    fun doConfirmLocation() {
        val point = selectedPoint ?: return

        view.returnLocation(
            point.latitude,
            point.longitude
        )
    }
}