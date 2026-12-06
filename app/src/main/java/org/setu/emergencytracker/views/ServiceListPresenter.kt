package org.setu.emergencytracker.views

import org.setu.emergencytracker.models.Service

class ServiceListPresenter(private val view: ServiceListActivity) {

    fun doLoad(query: String = "") {
        val filteredServices = AppData.services.findAll().filter {
            it.title.contains(query, ignoreCase = true) ||
                    it.desc.contains(query, ignoreCase = true)
        }

        view.showServices(filteredServices)
    }

    fun doEdit(service: Service) {
        view.openEdit(service.id)
    }

    fun doDelete(service: Service, query: String) {
        AppData.services.delete(service.id)
        doLoad(query)
    }

    fun doDeleteAll(query: String) {
        AppData.services.deleteAll()
        doLoad(query)
    }

    fun doReturn() {
        view.finish()
    }
}