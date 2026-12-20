package com.example.karflex.ui.browse

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.karflex.VehicleDetailActivity
import com.example.karflex.database.DatabaseHelper
import com.example.karflex.databinding.FragmentBrowseBinding

class BrowseFragment : Fragment() {

    private var _binding: FragmentBrowseBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: VehicleAdapter
    private var requestQueue: RequestQueue? = null

    companion object {
        private const val TAG = "BrowseFragment"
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
        requestQueue = Volley.newRequestQueue(requireContext().applicationContext)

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
        if (_binding == null || !isAdded) return
        val vehicles = dbHelper.getAllVehicles()
        adapter.updateData(vehicles)
    }

    private fun fetchVehiclesFromNetwork() {
        if (_binding == null || !isAdded) return
        binding.progressBar.visibility = View.VISIBLE

        // Try JSONArray request first
        val jsonArrayRequest = JsonArrayRequest(
            Request.Method.GET, JSON_URL, null,
            { response ->
                if (_binding == null || !isAdded) return@JsonArrayRequest
                binding.progressBar.visibility = View.GONE
                dbHelper.insertVehiclesFromJsonArray(response)
                loadVehiclesFromDb()
            },
            {
                if (_binding == null || !isAdded) return@JsonArrayRequest
                // Fallback to JsonObjectRequest in case top-level element is JSONObject
                fetchJsonObjectFallback()
            }
        ).apply {
            tag = TAG
        }

        requestQueue?.add(jsonArrayRequest)
    }

    private fun fetchJsonObjectFallback() {
        if (_binding == null || !isAdded) return

        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.GET, JSON_URL, null,
            { response ->
                if (_binding == null || !isAdded) return@JsonObjectRequest
                binding.progressBar.visibility = View.GONE
                val array = response.optJSONArray("vehicles") ?: response.optJSONArray("data")
                if (array != null) {
                    dbHelper.insertVehiclesFromJsonArray(array)
                } else {
                    dbHelper.insertVehicleFromJson(response)
                }
                loadVehiclesFromDb()
            },
            {
                if (_binding == null || !isAdded) return@JsonObjectRequest
                binding.progressBar.visibility = View.GONE
                // Even if network fails, display cached DB vehicles
                loadVehiclesFromDb()
            }
        ).apply {
            tag = TAG
        }

        requestQueue?.add(jsonObjectRequest)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        requestQueue?.cancelAll(TAG)
        _binding = null
    }
}
