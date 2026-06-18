package com.example.e_raqib

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.e_raqib.databinding.ActivityAdminLoginBinding

class AdminLoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminLoginBinding
    private val ADMIN_PASSWORD = "admin123"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val password = binding.etPassword.text.toString()
            if (password == ADMIN_PASSWORD) {
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("IS_ADMIN", true)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Password salah!", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnKembali.setOnClickListener {
            finish()
        }
    }
}