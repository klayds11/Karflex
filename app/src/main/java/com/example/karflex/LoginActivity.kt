package com.example.karflex

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.telephony.SmsManager
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.karflex.database.DatabaseHelper
import com.example.karflex.databinding.ActivityLoginBinding
import com.example.karflex.model.User
import com.example.karflex.utils.SessionManager

class LoginActivity : AppCompatActivity() {

    companion object {
        private const val SMS_PERMISSION_REQUEST_CODE = 101
        private const val TAG = "LoginActivity"
    }

    private lateinit var binding: ActivityLoginBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    private var pendingUser: User? = null
    private var pendingOtp: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)
        if (sessionManager.isLoggedIn()) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        dbHelper.ensureDefaultUser()

        binding.btnLogin.setOnClickListener {
            performLogin()
        }

        binding.tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun performLogin() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (username.isEmpty()) {
            Toast.makeText(this, "Username tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.isEmpty()) {
            Toast.makeText(this, "Password tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        val user = dbHelper.loginUser(username, password)
        if (user == null) {
            Toast.makeText(this, "Username atau password salah!", Toast.LENGTH_SHORT).show()
            return
        }

        // Generate 4-digit OTP code (1000 - 9999)
        val otpCode = (1000..9999).random().toString()
        pendingUser = user
        pendingOtp = otpCode

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            sendOtpAndNavigate(user, otpCode, isSmsPermissionGranted = true)
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.SEND_SMS),
                SMS_PERMISSION_REQUEST_CODE
            )
        }
    }

    private fun sendOtpAndNavigate(user: User, otpCode: String, isSmsPermissionGranted: Boolean) {
        if (isSmsPermissionGranted && user.phoneNumber.isNotEmpty()) {
            sendOtpSms(user.phoneNumber, otpCode)
        }

        // Display Toast & Log fallback for testing on emulator
        Log.d(TAG, "Generated OTP Code for ${user.username}: $otpCode")
        val toastMessage = if (isSmsPermissionGranted) {
            "OTP dikirim ke ${user.phoneNumber}\n(Kode OTP Demo: $otpCode)"
        } else {
            "Izin SMS ditolak. Gunakan kode OTP demo: $otpCode"
        }
        Toast.makeText(this, toastMessage, Toast.LENGTH_LONG).show()

        val intent = Intent(this, OtpActivity::class.java).apply {
            putExtra(OtpActivity.EXTRA_OTP, otpCode)
            putExtra(OtpActivity.EXTRA_USER_ID, user.userId)
            putExtra(OtpActivity.EXTRA_USERNAME, user.username)
            putExtra(OtpActivity.EXTRA_PHONE_NUMBER, user.phoneNumber)
        }
        startActivity(intent)
    }

    private fun sendOtpSms(phoneNumber: String, otpCode: String) {
        try {
            val message = "Kode OTP KarFlex Anda adalah: $otpCode"
            getSystemService(SmsManager::class.java)
                ?.sendTextMessage(phoneNumber, null, message, null, null)
                ?.also { Log.d(TAG, "SMS successfully sent to $phoneNumber") }
                ?: Log.w(TAG, "SmsManager tidak tersedia pada perangkat ini")
        } catch (e: Exception) {
            Log.e(TAG, "Gagal mengirim SMS: ${e.message}")
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == SMS_PERMISSION_REQUEST_CODE) {
            val user = pendingUser
            val otp = pendingOtp
            if (user != null && otp.isNotEmpty()) {
                val isGranted = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
                sendOtpAndNavigate(user, otp, isSmsPermissionGranted = isGranted)
            }
        }
    }
}
