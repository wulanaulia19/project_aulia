package com.example.war_kitkat

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import androidx.appcompat.app.AppCompatActivity
import com.example.war_kitkat.databinding.ActivityAuthBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup fungsi lihat/sembunyikan password
        setupPasswordToggle()

        // Tombol menuju alur pendaftaran email Gmail
        binding.btnRegisterGmail.setOnClickListener {
            startActivity(Intent(this, GmailInputActivity::class.java))
        }

        binding.btnLogin.setOnClickListener {
            val inputUsername = binding.etUsername.text.toString().trim()
            val inputPassword = binding.etPassword.text.toString().trim()

            if (inputUsername.isEmpty() || inputPassword.isEmpty()) {
                showLoginFailed("Username dan password wajib diisi.")
                return@setOnClickListener
            }
            binding.btnLogin.isEnabled = false
            UserRepository.login(inputUsername, inputPassword) { result ->
                binding.btnLogin.isEnabled = true
                result.onSuccess { user ->
                    if (user == null) {
                        showLoginFailed("Username atau Password salah! Pastikan kredensial Anda sesuai.")
                    } else {
                        Session.save(this, user.getLong("id"), user.getString("nama"), user.getString("username"))
                        startActivity(Intent(this, BaseActivity::class.java))
                        finish()
                    }
                }.onFailure { showLoginFailed(it.message ?: "Gagal terhubung ke server.") }
            }
        }
    }

    private fun showLoginFailed(msg: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Autentikasi Gagal").setMessage(msg)
            .setPositiveButton("Coba Lagi") { d, _ -> d.dismiss() }.show()
    }

    private fun setupPasswordToggle() {
        // Pastikan di layout XML ada ImageView dengan id ivTogglePassword di samping etPassword
        binding.ivTogglePassword.setOnClickListener {
            if (isPasswordVisible) {
                // Sembunyikan kata sandi (sensor titik/bintang)
                binding.etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                binding.ivTogglePassword.setColorFilter(Color.parseColor("#757575"))
                isPasswordVisible = false
            } else {
                // Tampilkan teks kata sandi
                binding.etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                binding.ivTogglePassword.setColorFilter(Color.parseColor("#D32F2F"))
                isPasswordVisible = true
            }
            // Jaga agar kursor tetap di ujung akhir teks
            binding.etPassword.setSelection(binding.etPassword.text.length)
        }
    }
}