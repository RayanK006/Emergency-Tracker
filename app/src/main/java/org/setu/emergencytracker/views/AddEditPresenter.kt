package org.setu.emergencytracker.views
import android.net.Uri
import org.setu.emergencytracker.models.Service

class AddEditPresenter(private val view: AddEditActivity) {

    private var editingId: Long? = null

    fun doLoad(id: Long) {
        editingId = id.takeIf { it != -1L }

        if (editingId != null) {
            val service = AppData.services.findOne(editingId!!)

            if (service != null) {
                view.showService(service)
            } else {
                view.showMessage("Service not found")
                view.finish()
            }
        }
    }

    fun doLocationSelected(latitude: Double, longitude: Double) {
        view.showLocation(latitude, longitude)
    }

    fun doImageSelected(uri: Uri) {
        view.showImage(uri)
    }

    fun doSave(
        title: String,
        description: String,
        x: Double,
        y: Double,
        imageUri: String?
    ) {
        try {
            val service = Service(
                id = editingId ?: 0L,
                title = title,
                desc = description,
                x = x,
                y = y,
                imageUri = imageUri
            )

            if (editingId == null) {
                AppData.services.create(service)
                view.showMessage("Service created")
            } else {
                if (!AppData.services.update(service)) {
                    view.showMessage("Service not found")
                    return
                }

                view.showMessage("Service updated")
            }

            view.finish()

        } catch (e: IllegalArgumentException) {
            view.showMessage(e.message ?: "Invalid service")
        }
    }

    fun doCancel() {
        view.finish()
    }
}