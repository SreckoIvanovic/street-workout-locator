package com.example.streetworkoutlocator

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.streetworkoutlocator.databinding.ItemParkBinding
import com.example.streetworkoutlocator.model.WorkoutPark

class ParkAdapter(
    private val items: MutableList<WorkoutPark>,
    private val onClick: (WorkoutPark) -> Unit,
    private val onLongClick: (WorkoutPark) -> Unit
) : RecyclerView.Adapter<ParkAdapter.ParkViewHolder>() {

    inner class ParkViewHolder(val binding: ItemParkBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ParkViewHolder {
        val binding = ItemParkBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ParkViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ParkViewHolder, position: Int) {
        val p = items[position]
        with(holder.binding) {
            tvParkName.text = p.name
            tvParkEquipment.text = holder.itemView.context.getString(
                R.string.park_equipment_format,
                p.equipment
            )
            tvParkRating.text = holder.itemView.context.getString(
                R.string.park_rating_format,
                p.rating
            )

            root.setOnClickListener { onClick(p) }
            root.setOnLongClickListener {
                onLongClick(p)
                true
            }
        }
    }

    override fun getItemCount(): Int = items.size
}