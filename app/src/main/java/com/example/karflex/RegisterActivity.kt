package com.example.karflex

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.karflex.database.DatabaseHelper
import com.example.karflex.databinding.ActivityRegisterBinding
import com.example.karflex.model.User

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        binding.btnRegister.setOnClickListener {
            performRegister()
        }

        binding.tvLoginLink.setOnClickListener {
            finish()
        }
    }

    private fun performRegister() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val phoneNumber = binding.etPhoneNumber.text.toString().trim()

        if (username.isEmpty() || password.isEmpty() || phoneNumber.isEmpty()) {
            Toast.makeText(this, "Semua kolom harus diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        if (dbHelper.isUsernameExists(username)) {
            Toast.makeText(this, "Username '$username' sudah terdaftar!", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "Panjang password minimal 6 karakter!", Toast.LENGTH_SHORT).show()
            return
        }

        if (!phoneNumber.all { it.isDigit() }) {
            Toast.makeText(this, "Nomor telepon hanya boleh berisi angka!", Toast.LENGTH_SHORT).show()
            return
        }

        if (phoneNumber.length < 10) {
            Toast.makeText(this, "Panjang nomor telepon minimal 10 digit!", Toast.LENGTH_SHORT).show()
            return
        }

        val newUser = User(
            username = username,
            password = password,
            phoneNumber = phoneNumber
        )

        val result = dbHelper.registerUser(newUser)
        if (result != -1L) {
            Toast.makeText(this, "Registrasi berhasil! Silakan login.", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Registrasi gagal, silakan coba lagi.", Toast.LENGTH_SHORT).show()
        }
    }
}
