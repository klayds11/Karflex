package com.example.karflex.ui.browse

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.karflex.VehicleDetailActivity
import com.example.karflex.database.DatabaseHelper
import com.example.karflex.databinding.FragmentBrowseBinding
import org.json.JSONArray
import org.json.JSONObject

class BrowseFragment : Fragment() {

    private var _binding: FragmentBrowseBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: VehicleAdapter

    companion object {
        private const val JSON_URL =
            "https://gist.githubusercontent.com/axelkrnwn/01c506ac60735f553af951e550634b59/raw/08489b2ff76e1356a6df38d09948716628024195/karflex.json"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBrowseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())

        adapter = VehicleAdapter(emptyList(), dbHelper) { vehicle ->
            val intent = Intent(requireContext(), VehicleDetailActivity::class.java).apply {
                putExtra(VehicleDetailActivity.EXTRA_VEHICLE_ID, vehicle.vehicleId)
            }
            startActivity(intent)
        }

        binding.rvVehicles.layoutManager = LinearLayoutManager(requireContext())
        binding.rvVehicles.adapter = adapter

        fetchVehiclesFromNetwork()
    }

    override fun onResume() {
        super.onResume()
        loadVehiclesFromDb()
    }

    private fun loadVehiclesFromDb() {
        val vehicles = dbHelper.getAllVehicles()
        adapter.updateData(vehicles)
    }

    private fun fetchVehiclesFromNetwork() {
        binding.progressBar.visibility = View.VISIBLE
        val queue = Volley.newRequestQueue(requireContext())

        // Try JSONArray request first
        val jsonArrayRequest = JsonArrayRequest(
            Request.Method.GET, JSON_URL, null,
            { response ->
                binding.progressBar.visibility = View.GONE
                dbHelper.insertVehiclesFromJsonArray(response)
                loadVehiclesFromDb()
            },
            { error ->
                // Fallback to JsonObjectRequest in case top-level element is JSONObject
                fetchJsonObjectFallback()
            }
        )

        queue.add(jsonArrayRequest)
    }

    private fun fetchJsonObjectFallback() {
        val queue = Volley.newRequestQueue(requireContext())
        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.GET, JSON_URL, null,
            { response ->
                binding.progressBar.visibility = View.GONE
                val array = response.optJSONArray("vehicles") ?: response.optJSONArray("data")
                if (array != null) {
                    dbHelper.insertVehiclesFromJsonArray(array)
                } else {
                    dbHelper.insertVehicleFromJson(response)
                }
                loadVehiclesFromDb()
            },
            { error ->
                binding.progressBar.visibility = View.GONE
                // Even if network fails, display cached DB vehicles
                loadVehiclesFromDb()
            }
        )

        queue.add(jsonObjectRequest)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
