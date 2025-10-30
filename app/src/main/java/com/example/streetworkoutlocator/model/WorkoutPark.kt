package com.example.streetworkoutlocator.model

import java.util.UUID

data class WorkoutPark(
    var id: String = UUID.randomUUID().toString(),
    var name: String,
    var description: String,
    var latitude: Double,
    var longitude: Double,
    var equipment: String,
    var rating: Int
)