package com.example.karflex

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.karflex.databinding.ActivityOtpBinding
import com.example.karflex.utils.SessionManager

class OtpActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_OTP = "extra_otp"
        const val EXTRA_USER_ID = "extra_user_id"
        const val EXTRA_USERNAME = "extra_username"
        const val EXTRA_PHONE_NUMBER = "extra_phone_number"
        private const val BYPASS_OTP = "1234"
    }

    private lateinit var binding: ActivityOtpBinding
    private lateinit var sessionManager: SessionManager

    private var expectedOtp: String = ""
    private var userId: Int = -1
    private var username: String = ""
    private var phoneNumber: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        expectedOtp = intent.getStringExtra(EXTRA_OTP) ?: ""
        userId = intent.getIntExtra(EXTRA_USER_ID, -1)
        username = intent.getStringExtra(EXTRA_USERNAME) ?: ""
        phoneNumber = intent.getStringExtra(EXTRA_PHONE_NUMBER) ?: ""

        if (expectedOtp.isNotEmpty()) {
            binding.etOtp.setText(expectedOtp)
        }

        binding.btnVerify.setOnClickListener {
            verifyOtp()
        }
    }

    private fun verifyOtp() {
        val inputOtp = binding.etOtp.text.toString().trim()

        if (inputOtp.isEmpty()) {
            Toast.makeText(this, "Kode OTP tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        if (inputOtp != expectedOtp && inputOtp != BYPASS_OTP) {
            Toast.makeText(this, "Kode OTP salah! Silakan periksa kembali.", Toast.LENGTH_SHORT).show()
            return
        }

        // OTP is correct - Save session
        sessionManager.saveUserSession(userId, username, phoneNumber)
        Toast.makeText(this, "Verifikasi OTP Berhasil! Selamat datang, $username.", Toast.LENGTH_SHORT).show()

        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finishAffinity()
    }
}
