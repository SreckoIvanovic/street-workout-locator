package com.example.streetworkoutlocator

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.streetworkoutlocator.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    companion object {
        private const val KEY_NOTIFICATIONS = "settings_notifications"
        private const val REQ_NOTIF = 3001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = (application as StreetWorkoutApp).prefs

        // ucitaj
        binding.swNotifications.isChecked = prefs.getBoolean(KEY_NOTIFICATIONS, true)

        binding.swNotifications.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(KEY_NOTIFICATIONS, isChecked).apply()
            if (isChecked) ensureNotifPermissionIfNeeded()
        }

        binding.btnTestNotification.setOnClickListener {
            val enabled = prefs.getBoolean(KEY_NOTIFICATIONS, true)
            if (!enabled) return@setOnClickListener

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

                if (!granted) {
                    ActivityCompat.requestPermissions(
                        this,
                        arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                        REQ_NOTIF
                    )
                    return@setOnClickListener
                }
            }

            NotificationHelper.showTrainingReminder(this)
        }
    }

    private fun ensureNotifPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    REQ_NOTIF
                )
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == REQ_NOTIF) {
            val prefs = (application as StreetWorkoutApp).prefs
            val granted = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED

            if (granted) {
                NotificationHelper.showTrainingReminder(this)
            } else {
                binding.swNotifications.isChecked = false
                prefs.edit().putBoolean(KEY_NOTIFICATIONS, false).apply()
            }
        }
    }
}