package com.example.karflex.ui.browse

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.karflex.R
import com.example.karflex.database.DatabaseHelper
import com.example.karflex.databinding.ItemVehicleBinding
import com.example.karflex.model.Vehicle
import java.text.NumberFormat
import java.util.Locale

class VehicleAdapter(
    private var vehicles: List<Vehicle>,
    private val dbHelper: DatabaseHelper,
    private val onItemClick: (Vehicle) -> Unit
) : RecyclerView.Adapter<VehicleAdapter.VehicleViewHolder>() {

    fun updateData(newVehicles: List<Vehicle>) {
        vehicles = newVehicles
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VehicleViewHolder {
        val binding = ItemVehicleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VehicleViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VehicleViewHolder, position: Int) {
        holder.bind(vehicles[position])
    }

    override fun getItemCount(): Int = vehicles.size

    inner class VehicleViewHolder(private val binding: ItemVehicleBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(vehicle: Vehicle) {
            binding.tvModelName.text = vehicle.modelName
            binding.tvBrand.text = "Brand: ${vehicle.brand}"
            binding.tvTransmission.text = "Transmisi: ${vehicle.transmission}"

            val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            val priceFormatted = formatRupiah.format(vehicle.pricePerDay).replace(",00", "")
            binding.tvPricePerDay.text = "$priceFormatted / hari"

            val isActive = dbHelper.isVehicleActive(vehicle.vehicleId)

            if (isActive) {
                // Red background for rented vehicles
                binding.cardVehicle.setCardBackgroundColor(Color.parseColor("#FFCDD2"))
                binding.tvStatusBadge.text = "Sedang Disewa"
                binding.tvStatusBadge.setTextColor(Color.parseColor("#D32F2F"))
                binding.tvModelName.setTextColor(Color.parseColor("#B71C1C"))
            } else {
                // Default white background for available vehicles
                binding.cardVehicle.setCardBackgroundColor(Color.WHITE)
                binding.tvStatusBadge.text = "Tersedia"
                binding.tvStatusBadge.setTextColor(Color.parseColor("#388E3C"))
                binding.tvModelName.setTextColor(Color.BLACK)
            }

            if (vehicle.modelName.contains("Brio", ignoreCase = true) || vehicle.image.contains("brio", ignoreCase = true)) {
                Glide.with(itemView.context)
                    .load(R.drawable.brio)
                    .placeholder(R.drawable.brio)
                    .error(R.drawable.brio)
                    .into(binding.ivVehicleImage)
            } else {
                Glide.with(itemView.context)
                    .load(vehicle.image)
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(binding.ivVehicleImage)
            }

            itemView.setOnClickListener {
                onItemClick(vehicle)
            }
        }
    }
}
