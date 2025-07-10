package com.vincent.mini_project_siasat

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth

class MahasiswaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mahasiswa)

        // Setup Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "SIASAT - Mahasiswa"

        // Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)

        // Default Fragment: Nilai
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, NilaiFragment())
            .commit()

        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_nilai -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, NilaiFragment())
                        .commit()
                    true
                }
                R.id.nav_matkul -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, CariMatkulFragment())
                        .commit()
                    true
                }
                R.id.nav_jadwal -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, JadwalFragment())
                        .commit()
                    true
                }
                else -> false
            }
        }
    }

    // Menu Logout
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_logout, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_logout -> {
                showLogoutDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Apakah Anda yakin ingin keluar?")
            .setPositiveButton("Ya") { _, _ ->
                FirebaseAuth.getInstance().signOut()

                // Hapus NIM dari SharedPreferences
                getSharedPreferences("SIASAT_PREF", Context.MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply()

                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
