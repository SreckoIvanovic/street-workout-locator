package com.example.streetworkoutlocator

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.streetworkoutlocator.databinding.ActivityAddEditParkBinding
import com.example.streetworkoutlocator.model.WorkoutPark

class AddEditParkActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PARK_ID = "park_id"
        const val EXTRA_LAT = "extra_lat"
        const val EXTRA_LON = "extra_lon"
        private const val KEY_NOTIFICATIONS = "settings_notifications"
    }

    private lateinit var binding: ActivityAddEditParkBinding
    private var editingParkId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditParkBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editingParkId = intent.getStringExtra(EXTRA_PARK_ID)

        if (editingParkId != null) {
            val park = ParkRepository.getById(editingParkId!!)
            if (park != null) fillFields(park)
        } else {
            if (intent.hasExtra(EXTRA_LAT) && intent.hasExtra(EXTRA_LON)) {
                val lat = intent.getDoubleExtra(EXTRA_LAT, 0.0)
                val lon = intent.getDoubleExtra(EXTRA_LON, 0.0)
                binding.etLatitude.setText(lat.toString())
                binding.etLongitude.setText(lon.toString())
            }
        }

        binding.btnSave.setOnClickListener { savePark() }
    }

    private fun fillFields(park: WorkoutPark) {
        binding.etName.setText(park.name)
        binding.etDescription.setText(park.description)
        binding.etLatitude.setText(park.latitude.toString())
        binding.etLongitude.setText(park.longitude.toString())
        binding.etEquipment.setText(park.equipment)
        binding.etRating.setText(park.rating.toString())
    }

    private fun savePark() {
        val name = binding.etName.text.toString().trim()
        val desc = binding.etDescription.text.toString().trim()
        val equip = binding.etEquipment.text.toString().trim()

        val lat = binding.etLatitude.text.toString().trim().toDoubleOrNull()
        val lon = binding.etLongitude.text.toString().trim().toDoubleOrNull()
        val rating = binding.etRating.text.toString().trim().toIntOrNull()

        if (name.isEmpty() || desc.isEmpty() || equip.isEmpty() || lat == null || lon == null || rating == null) {
            Toast.makeText(this, getString(R.string.error_fill_all_fields), Toast.LENGTH_SHORT).show()
            return
        }

        if (rating !in 1..5) {
            Toast.makeText(this, getString(R.string.error_rating_range), Toast.LENGTH_SHORT).show()
            return
        }

        val id = editingParkId

        if (id == null) {
            val newPark = WorkoutPark(
                name = name,
                description = desc,
                latitude = lat,
                longitude = lon,
                equipment = equip,
                rating = rating
            )
            ParkRepository.add(this, newPark)

            val prefs = (application as StreetWorkoutApp).prefs
            val enabled = prefs.getBoolean(KEY_NOTIFICATIONS, true)
            if (enabled) {
                NotificationHelper.showNewParkNotification(this, newPark.name)
            }
        } else {
            val updated = WorkoutPark(
                id = id,
                name = name,
                description = desc,
                latitude = lat,
                longitude = lon,
                equipment = equip,
                rating = rating
            )
            ParkRepository.update(this, updated)
        }

        finish()
    }
}