package com.example.karflex

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.karflex.database.DatabaseHelper
import com.example.karflex.databinding.ActivityRentalHistoryBinding
import com.example.karflex.ui.history.RentalHistoryAdapter
import com.example.karflex.utils.SessionManager

class RentalHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRentalHistoryBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: RentalHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRentalHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        adapter = RentalHistoryAdapter(emptyList())
        binding.rvRentalHistory.layoutManager = LinearLayoutManager(this)
        binding.rvRentalHistory.adapter = adapter

        setupSearchFilter()
        loadRentalHistory(null)
    }

    private fun setupSearchFilter() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim()
                loadRentalHistory(query)
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadRentalHistory(query: String?) {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        val historyList = dbHelper.getRentalHistory(userId, query)

        if (historyList.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.rvRentalHistory.visibility = View.GONE
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.rvRentalHistory.visibility = View.VISIBLE
            adapter.updateData(historyList)
        }
    }
}
