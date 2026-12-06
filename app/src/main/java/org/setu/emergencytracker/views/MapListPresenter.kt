package org.setu.emergencytracker.views

import org.setu.emergencytracker.models.Service

class MapListPresenter(private val view: MapListActivity) {

    private var selectedService: Service? = null

    fun doLoad() {
        selectedService = null
        view.resetSelection()

        val services = AppData.services.findAll()

        if (services.isEmpty()) {
            view.showEmpty()
        } else {
            view.showMarkers(services)
        }
    }

    fun doSelectService(service: Service) {
        selectedService = service
        view.displayPlace(service)
    }

    fun doEdit() {
        selectedService?.let { service ->
            view.openEdit(service.id)
        }
    }

    fun doReturn() {
        view.finish()
    }
}