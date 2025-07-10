package com.vincent.mini_project_siasat

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val edtNID = findViewById<EditText>(R.id.edtNIM)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnLogin.setOnClickListener {
            val nid = edtNID.text.toString()
            val password = edtPassword.text.toString()

            if (nid.isNotEmpty() && password.isNotEmpty()) {
                val db = FirebaseDatabase.getInstance().getReference("users").child(nid)
                db.get().addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        val storedPassword = snapshot.child("password").value.toString()
                        val role = snapshot.child("role").value.toString()
                        if (storedPassword == password) {
                            getSharedPreferences("SIASAT_PREF", Context.MODE_PRIVATE)
                                .edit()
                                .putString("nim", nid)
                                .apply()

                            when (role) {
                                "mahasiswa" -> startActivity(Intent(this, MahasiswaActivity::class.java))
                                "dosen" -> startActivity(Intent(this, DosenActivity::class.java))
                                "kaprodi" -> startActivity(Intent(this, KaprodiActivity::class.java))
                                else -> Toast.makeText(this, "Role tidak dikenali", Toast.LENGTH_SHORT).show()
                            }
                            finish()
                        } else {
                            Toast.makeText(this, "Password salah", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this, "Akun tidak ditemukan", Toast.LENGTH_SHORT).show()
                    }
                }.addOnFailureListener {
                    Toast.makeText(this, "Gagal login: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "NID dan password wajib diisi", Toast.LENGTH_SHORT).show()
            }
        }

        btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
