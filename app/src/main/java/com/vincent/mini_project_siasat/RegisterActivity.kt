package com.vincent.mini_project_siasat

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val edtNID = findViewById<EditText>(R.id.edtNID)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val spinnerRole = findViewById<Spinner>(R.id.spinnerRole)
        val btnRegister = findViewById<Button>(R.id.btnRegisterSubmit)

        val roles = arrayOf("kaprodi", "dosen")
        spinnerRole.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, roles)

        btnRegister.setOnClickListener {
            val nid = edtNID.text.toString()
            val password = edtPassword.text.toString()
            val role = spinnerRole.selectedItem.toString()

            if (nid.isNotEmpty() && password.isNotEmpty()) {
                val db = FirebaseDatabase.getInstance().getReference("users")
                db.child(nid).get().addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        Toast.makeText(this, "NID sudah terdaftar", Toast.LENGTH_SHORT).show()
                    } else {
                        val data = mapOf(
                            "password" to password,
                            "role" to role
                        )
                        db.child(nid).setValue(data).addOnSuccessListener {
                            Toast.makeText(this, "Akun $role berhasil dibuat", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this, MainActivity::class.java))
                            finish()
                        }.addOnFailureListener {
                            Toast.makeText(this, "Gagal mendaftar: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }.addOnFailureListener {
                    Toast.makeText(this, "Kesalahan database: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
