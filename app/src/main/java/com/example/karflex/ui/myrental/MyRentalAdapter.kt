package com.example.karflex.ui.myrental

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.karflex.R
import com.example.karflex.databinding.ItemMyRentalBinding
import com.example.karflex.model.RentalWithVehicle

class MyRentalAdapter(
    private var rentalList: List<RentalWithVehicle>,
    private val onUpdateClick: (RentalWithVehicle) -> Unit,
    private val onCancelClick: (RentalWithVehicle) -> Unit
) : RecyclerView.Adapter<MyRentalAdapter.RentalViewHolder>() {

    fun updateData(newRentals: List<RentalWithVehicle>) {
        rentalList = newRentals
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RentalViewHolder {
        val binding = ItemMyRentalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RentalViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RentalViewHolder, position: Int) {
        holder.bind(rentalList[position])
    }

    override fun getItemCount(): Int = rentalList.size

    inner class RentalViewHolder(private val binding: ItemMyRentalBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RentalWithVehicle) {
            binding.tvModelName.text = item.vehicle.modelName
            binding.tvBrand.text = "Brand: ${item.vehicle.brand}"
            binding.tvStartDate.text = "Mulai: ${item.rental.startDate}"
            binding.tvDuration.text = "Durasi: ${item.rental.duration} Hari"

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

            binding.btnUpdate.setOnClickListener {
                onUpdateClick(item)
            }

            binding.btnCancel.setOnClickListener {
                onCancelClick(item)
            }
        }
    }
}
