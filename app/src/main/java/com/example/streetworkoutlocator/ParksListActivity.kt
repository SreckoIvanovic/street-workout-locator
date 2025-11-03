package com.example.streetworkoutlocator

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.streetworkoutlocator.databinding.ActivityParksListBinding
import com.example.streetworkoutlocator.model.WorkoutPark

class ParksListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityParksListBinding
    private lateinit var adapter: ParkAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityParksListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = ParkAdapter(
            ParkRepository.parks,
            onClick = { park -> openEdit(park) },
            onLongClick = { park -> confirmDelete(park) }
        )

        binding.rvParks.layoutManager = LinearLayoutManager(this)
        binding.rvParks.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        adapter.notifyDataSetChanged()
    }

    private fun openEdit(park: WorkoutPark) {
        val intent = Intent(this, AddEditParkActivity::class.java)
        intent.putExtra(AddEditParkActivity.EXTRA_PARK_ID, park.id)
        startActivity(intent)
    }

    private fun confirmDelete(park: WorkoutPark) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete_title))
            .setMessage(getString(R.string.delete_message, park.name))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                ParkRepository.delete(this, park.id)
                adapter.notifyDataSetChanged()
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }
}