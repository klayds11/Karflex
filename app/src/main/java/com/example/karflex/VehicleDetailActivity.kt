package com.example.karflex

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.karflex.database.DatabaseHelper
import com.example.karflex.databinding.ActivityVehicleDetailBinding
import com.example.karflex.model.Vehicle
import com.example.karflex.utils.SessionManager
import java.text.NumberFormat
import java.util.Locale

class VehicleDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_VEHICLE_ID = "extra_vehicle_id"
    }

    private lateinit var binding: ActivityVehicleDetailBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    private var vehicleId: Int = -1
    private var currentVehicle: Vehicle? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVehicleDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        vehicleId = intent.getIntExtra(EXTRA_VEHICLE_ID, -1)
        if (vehicleId == -1) {
            Toast.makeText(this, "Kendaraan tidak ditemukan!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadVehicleDetails()
    }

    private fun loadVehicleDetails() {
        val vehicle = dbHelper.getVehicleById(vehicleId)
        if (vehicle == null) {
            Toast.makeText(this, "Data kendaraan tidak ditemukan!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        currentVehicle = vehicle

        binding.tvModelName.text = vehicle.modelName
        binding.tvBrand.text = "Brand: ${vehicle.brand}"
        binding.tvType.text = "Type: ${vehicle.type}"
        binding.tvTransmission.text = "Transmisi: ${vehicle.transmission}"
        binding.tvDescription.text = vehicle.description.ifEmpty { "Tidak ada deskripsi." }

        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        val priceFormatted = formatRupiah.format(vehicle.pricePerDay).replace(",00", "")
        binding.tvPricePerDay.text = "$priceFormatted / hari"

        if (vehicle.modelName.contains("Brio", ignoreCase = true) || vehicle.image.contains("brio", ignoreCase = true)) {
            Glide.with(this)
                .load(R.drawable.brio)
                .placeholder(R.drawable.brio)
                .error(R.drawable.brio)
                .into(binding.ivVehicleImage)
        } else {
            Glide.with(this)
                .load(vehicle.image)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(binding.ivVehicleImage)
        }

        // Check if vehicle is currently rented out in SQLite
        val isActive = dbHelper.isVehicleActive(vehicleId)

        if (isActive) {
            // Rented -> Hide rent form, show notice
            binding.layoutRentForm.visibility = View.GONE
            binding.tvRentedStatus.visibility = View.VISIBLE
        } else {
            // Available -> Show rent form, hide notice
            binding.layoutRentForm.visibility = View.VISIBLE
            binding.tvRentedStatus.visibility = View.GONE

            binding.btnRent.setOnClickListener {
                performRental()
            }
        }
    }

    private fun performRental() {
        val durationText = binding.etDuration.text.toString().trim()

        if (durationText.isEmpty()) {
            Toast.makeText(this, "Durasi sewa tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        val duration = durationText.toIntOrNull()
        if (duration == null || duration <= 0) {
            Toast.makeText(this, "Durasi sewa harus berupa angka lebih dari 0!", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = sessionManager.getUserId()
        if (userId == -1) {
            Toast.makeText(this, "Sesi login tidak valid!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        if (dbHelper.isVehicleActive(vehicleId)) {
            Toast.makeText(this, "Kendaraan ini sedang disewa!", Toast.LENGTH_SHORT).show()
            binding.layoutRentForm.visibility = View.GONE
            binding.tvRentedStatus.visibility = View.VISIBLE
            return
        }

        binding.btnRent.isEnabled = false
        val result = dbHelper.insertRental(vehicleId, userId, duration)
        if (result != -1L) {
            Toast.makeText(this, "Transaksi sewa berhasil diproses!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            binding.btnRent.isEnabled = true
            Toast.makeText(this, "Gagal memproses transaksi sewa.", Toast.LENGTH_SHORT).show()
        }
    }
}
