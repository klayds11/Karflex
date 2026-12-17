package com.example.karflex.ui.history

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.karflex.R
import com.example.karflex.database.DatabaseHelper
import com.example.karflex.databinding.ItemRentalHistoryBinding
import com.example.karflex.model.RentalWithVehicle

class RentalHistoryAdapter(
    private var rentalList: List<RentalWithVehicle>
) : RecyclerView.Adapter<RentalHistoryAdapter.HistoryViewHolder>() {

    fun updateData(newRentals: List<RentalWithVehicle>) {
        rentalList = newRentals
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemRentalHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(rentalList[position])
    }

    override fun getItemCount(): Int = rentalList.size

    inner class HistoryViewHolder(private val binding: ItemRentalHistoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RentalWithVehicle) {
            binding.tvModelName.text = item.vehicle.modelName
            binding.tvBrand.text = "Brand: ${item.vehicle.brand}"
            binding.tvStartDate.text = "Mulai: ${item.rental.startDate}"
            binding.tvDuration.text = "Durasi: ${item.rental.duration} Hari"

            val status = item.rental.status
            binding.tvStatus.text = status

            if (status.equals(DatabaseHelper.STATUS_ACTIVE, ignoreCase = true)) {
                // Active status -> Green color (#2E7D32)
                binding.tvStatus.setTextColor(Color.parseColor("#2E7D32"))
            } else {
                // Completed status -> Gray color (#757575)
                binding.tvStatus.setTextColor(Color.parseColor("#757575"))
            }

            if (item.vehicle.modelName.contains("Brio", ignoreCase = true) || item.vehicle.image.contains("brio", ignoreCase = true)) {
                Glide.with(itemView.context)
                    .load(R.drawable.brio)
                    .placeholder(R.drawable.brio)
                    .error(R.drawable.brio)
                    .into(binding.ivVehicleImage)
            } else {
                Glide.with(itemView.context)
                    .load(item.vehicle.image)
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(binding.ivVehicleImage)
            }
        }
    }
}
