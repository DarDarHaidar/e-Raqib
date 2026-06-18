package com.example.e_raqib

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.e_raqib.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    lateinit var binding: ActivityMainBinding
    var isAdmin = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        isAdmin = intent.getBooleanExtra("IS_ADMIN", false)

        // Load Home Fragment pertama kali
        loadFragment(HomeFragment())

        // FAB untuk tambah transaksi (hanya Admin)
        if (!isAdmin) {
            binding.fabAdd.visibility = View.GONE
        }

        binding.fabAdd.setOnClickListener {
            if (isAdmin) {
                loadFragment(AddTransactionFragment())
            } else {
                Toast.makeText(this, "Guest tidak bisa menambah transaksi", Toast.LENGTH_SHORT).show()
            }
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { loadFragment(HomeFragment()); true }
                R.id.nav_history -> { loadFragment(HistoryFragment()); true }
                else -> false
            }
        }
    }

    fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    // Fungsi untuk navigasi ke Home dari fragment lain
    fun navigateToHome() {
        binding.bottomNav.selectedItemId = R.id.nav_home
    }

    fun navigateToHistory() {
        binding.bottomNav.selectedItemId = R.id.nav_history
    }
}

