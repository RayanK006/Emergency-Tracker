package org.setu.emergencytracker.views

import android.content.Context
import org.setu.emergencytracker.models.ServiceList
import java.io.File

object AppData {

    lateinit var services: ServiceList
        private set

    fun initialize(context: Context) {
        val file = File(
            context.filesDir,
            "services.json"
        )

        services = ServiceList(file)
    }
}