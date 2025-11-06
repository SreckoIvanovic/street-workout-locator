package com.example.streetworkoutlocator

import android.app.Application
import android.content.SharedPreferences

class StreetWorkoutApp : Application() {

    lateinit var prefs: SharedPreferences
        private set

    override fun onCreate() {
        super.onCreate()
        prefs = getSharedPreferences("street_workout_locator_prefs", MODE_PRIVATE)

        // inicijalizuj podatke
        ParkRepository.init(this)
        NotificationHelper.ensureChannel(this)
    }
}