package com.example.streetworkoutlocator

import android.content.Context
import com.example.streetworkoutlocator.model.WorkoutPark
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.UUID

object ParkRepository {

    private const val KEY_PARKS_JSON = "parks_json"
    private val gson = Gson()

    val parks: MutableList<WorkoutPark> = mutableListOf()

    fun init(context: Context) {
        load(context)

        if (parks.isEmpty()) {
            parks.add(
                WorkoutPark(
                    name = context.getString(R.string.sample_park_ljubljana_name),
                    description = context.getString(R.string.sample_park_ljubljana_desc),
                    latitude = 46.0511,
                    longitude = 14.5051,
                    equipment = context.getString(R.string.sample_park_ljubljana_equipment),
                    rating = 5
                )
            )
            save(context)
        }
    }

    fun add(context: Context, park: WorkoutPark) {
        parks.add(park)
        save(context)
    }

    fun update(context: Context, updated: WorkoutPark) {
        val idx = parks.indexOfFirst { it.id == updated.id }
        if (idx != -1) {
            parks[idx] = updated
            save(context)
        }
    }

    fun delete(context: Context, id: String) {
        val it = parks.iterator()
        while (it.hasNext()) {
            if (it.next().id == id) {
                it.remove()
                break
            }
        }
        save(context)
    }

    fun getById(id: String): WorkoutPark? = parks.firstOrNull { it.id == id }

    fun save(context: Context) {
        val prefs = (context.applicationContext as StreetWorkoutApp).prefs
        val json = gson.toJson(parks)
        prefs.edit().putString(KEY_PARKS_JSON, json).apply()
    }

    private fun load(context: Context) {
        val prefs = (context.applicationContext as StreetWorkoutApp).prefs
        val json = prefs.getString(KEY_PARKS_JSON, null) ?: return

        val type = object : TypeToken<MutableList<WorkoutPark>>() {}.type
        val loaded: MutableList<WorkoutPark>? = gson.fromJson(json, type)

        parks.clear()
        if (loaded != null) parks.addAll(loaded)

        var changed = false
        for (p in parks) {
            if (p.id.isBlank()) {
                p.id = UUID.randomUUID().toString()
                changed = true
            }
        }
        if (changed) save(context)
    }
}