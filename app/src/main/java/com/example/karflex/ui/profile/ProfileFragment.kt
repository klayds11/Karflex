package com.example.karflex.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.karflex.LocationActivity
import com.example.karflex.LoginActivity
import com.example.karflex.RentalHistoryActivity
import com.example.karflex.databinding.FragmentProfileBinding
import com.example.karflex.utils.SessionManager

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        val username = sessionManager.getUsername() ?: "User"
        val phoneNumber = sessionManager.getPhoneNumber() ?: ""

        binding.tvUsername.text = username
        binding.tvPhoneNumber.text = phoneNumber.ifEmpty { "No phone number" }

        binding.btnRentalHistory.setOnClickListener {
            val intent = Intent(requireContext(), RentalHistoryActivity::class.java)
            startActivity(intent)
        }

        binding.btnStoreLocation.setOnClickListener {
            val intent = Intent(requireContext(), LocationActivity::class.java)
            startActivity(intent)
        }

        binding.btnLogout.setOnClickListener {
            sessionManager.clearSession()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finishAffinity()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
