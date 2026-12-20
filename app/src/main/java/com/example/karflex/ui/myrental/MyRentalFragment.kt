package com.example.karflex.ui.myrental

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.karflex.database.DatabaseHelper
import com.example.karflex.databinding.FragmentMyRentalBinding
import com.example.karflex.model.RentalWithVehicle
import com.example.karflex.utils.SessionManager

class MyRentalFragment : Fragment() {

    private var _binding: FragmentMyRentalBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: MyRentalAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyRentalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())

        adapter = MyRentalAdapter(
            emptyList(),
            onUpdateClick = { item -> showUpdateDurationDialog(item) },
            onCancelClick = { item -> showCancelConfirmationDialog(item) }
        )

        binding.rvActiveRentals.layoutManager = LinearLayoutManager(requireContext())
        binding.rvActiveRentals.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        // Automatic check for expired rentals and refresh list
        dbHelper.checkAndUpdateExpiredRentals()
        loadActiveRentals()
    }

    private fun loadActiveRentals() {
        val userId = sessionManager.getUserId()
        val activeRentals = dbHelper.getActiveRentals(userId)

        if (activeRentals.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.rvActiveRentals.visibility = View.GONE
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.rvActiveRentals.visibility = View.VISIBLE
            adapter.updateData(activeRentals)
        }
    }

    private fun showUpdateDurationDialog(item: RentalWithVehicle) {
        val density = resources.displayMetrics.density
        val horizontalMargin = (20 * density).toInt()
        val verticalMargin = (8 * density).toInt()

        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Masukkan durasi baru (hari)"
            setText(item.rental.duration.toString())
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(horizontalMargin, verticalMargin, horizontalMargin, verticalMargin)
            }
        }

        val container = FrameLayout(requireContext()).apply {
            addView(input)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Update Durasi Rental")
            .setMessage("Ubah durasi sewa untuk ${item.vehicle.modelName}:")
            .setView(container)
            .setPositiveButton("Simpan") { dialog, _ ->
                val newDurationText = input.text.toString().trim()
                val newDuration = newDurationText.toIntOrNull()

                if (newDuration == null || newDuration <= 0) {
                    Toast.makeText(
                        requireContext(),
                        "Durasi harus berupa angka lebih dari 0!",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    val success = dbHelper.updateRentalDuration(item.rental.rentalId, newDuration)
                    if (success) {
                        Toast.makeText(
                            requireContext(),
                            "Durasi rental berhasil diperbarui!",
                            Toast.LENGTH_SHORT
                        ).show()
                        loadActiveRentals()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Gagal memperbarui durasi.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showCancelConfirmationDialog(item: RentalWithVehicle) {
        AlertDialog.Builder(requireContext())
            .setTitle("Konfirmasi Pembatalan")
            .setMessage("Apakah Anda yakin ingin membatalkan sewa kendaraan ${item.vehicle.modelName}?")
            .setPositiveButton("Ya, Batalkan") { dialog, _ ->
                val success = dbHelper.deleteRental(item.rental.rentalId)
                if (success) {
                    Toast.makeText(
                        requireContext(),
                        "Sewa berhasil dibatalkan.",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadActiveRentals()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal membatalkan sewa.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
