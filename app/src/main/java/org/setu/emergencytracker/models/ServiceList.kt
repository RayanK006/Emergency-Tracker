package org.setu.emergencytracker.models

import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.File
import java.util.concurrent.atomic.AtomicLong

class ServiceList(private val file: File) {

    private val services = ArrayList<Service>()
    private val lastId = AtomicLong(0L)

    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    init {
        load()
    }

    private fun load() {
        if (!file.exists()) return

        val type = object : TypeToken<ArrayList<Service>>() {}.type

        val loaded: ArrayList<Service> =
            gson.fromJson(file.readText(), type) ?: arrayListOf()

        services.clear()
        services.addAll(loaded)

        lastId.set(services.maxOfOrNull { it.id } ?: 0L)
    }

    private fun save() {
        file.parentFile?.mkdirs()
        file.writeText(gson.toJson(services))
    }

    fun findAll(): List<Service> {
        return services
    }

    fun findOne(id: Long): Service? {
        return services.find { service -> service.id == id }
    }

    fun create(service: Service) {
        service.validate()
        service.id = lastId.incrementAndGet()
        services.add(service)
        save()
    }

    fun update(service: Service): Boolean {
        service.validate()
        val existingService = findOne(service.id)

        return if (existingService != null) {
            existingService.title = service.title
            existingService.desc = service.desc
            existingService.x = service.x
            existingService.y = service.y
            existingService.imageUri = service.imageUri
            save()
            true
        } else {
            false
        }
    }

    fun delete(id: Long): Boolean {
        val existingService = findOne(id)

        return if (existingService != null) {
            services.remove(existingService)
            save()
            true
        } else {
            false
        }
    }
    fun deleteAll() {
        services.clear()
        save()
    }
}