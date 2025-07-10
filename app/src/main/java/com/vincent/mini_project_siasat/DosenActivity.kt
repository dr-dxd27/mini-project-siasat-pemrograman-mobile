package com.vincent.mini_project_siasat

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase

class DosenActivity : AppCompatActivity() {

    private lateinit var recyclerMatkul: RecyclerView
    private lateinit var adapter: MatkulDosenAdapter
    private val listMatkul = mutableListOf<String>()
    private lateinit var username: String
    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dosen)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "SIASAT - Dosen"

        // ✅ Ambil username (NIM dosen) dari SharedPreferences
        val prefs = getSharedPreferences("SIASAT_PREF", Context.MODE_PRIVATE)
        username = prefs.getString("nim", "") ?: ""

        database = FirebaseDatabase.getInstance()

        recyclerMatkul = findViewById(R.id.recyclerMatkulDosen)
        recyclerMatkul.layoutManager = LinearLayoutManager(this)
        adapter = MatkulDosenAdapter(listMatkul) { namaMatkul ->
            showMahasiswaDialog(namaMatkul)
        }
        recyclerMatkul.adapter = adapter

        loadMataKuliah()
    }

    private fun loadMataKuliah() {
        val matkulRef = database.getReference("matkul")
        matkulRef.get().addOnSuccessListener { snapshot ->
            listMatkul.clear()
            snapshot.children.forEach {
                val nama = it.key ?: return@forEach
                val dosen = it.child("dosen").getValue(String::class.java)
                if (dosen == username) {
                    listMatkul.add(nama)
                }
            }
            adapter.notifyDataSetChanged()
        }.addOnFailureListener {
            Toast.makeText(this, "Gagal mengambil data mata kuliah", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showMahasiswaDialog(namaMatkul: String) {
        val mahasiswaRef = database.getReference("mahasiswa")
        mahasiswaRef.get().addOnSuccessListener { snapshot ->
            val listMahasiswa = mutableListOf<Pair<String, String>>() // Pair<NIM, Nama>
            snapshot.children.forEach { mhs ->
                val nim = mhs.key ?: return@forEach
                val nama = mhs.child("nama").getValue(String::class.java) ?: ""
                val matkulList = mhs.child("matkulDiambil").children.mapNotNull { it.getValue(String::class.java) }
                if (matkulList.contains(namaMatkul)) {
                    listMahasiswa.add(Pair(nim, nama))
                }
            }

            val listDisplay = listMahasiswa.map { "${it.first} - ${it.second}" }

            if (listDisplay.isEmpty()) {
                Toast.makeText(this, "Belum ada mahasiswa yang mengambil $namaMatkul", Toast.LENGTH_SHORT).show()
                return@addOnSuccessListener
            }

            AlertDialog.Builder(this)
                .setTitle("Mahasiswa di $namaMatkul")
                .setItems(listDisplay.toTypedArray()) { _, which ->
                    val nim = listMahasiswa[which].first
                    showInputNilaiDialog(nim, namaMatkul)
                }
                .setNegativeButton("Tutup", null)
                .show()
        }
    }

    private fun showInputNilaiDialog(nim: String, matkul: String) {
        val edtNilai = EditText(this).apply {
            hint = "Masukkan nilai"
        }

        val nilaiRef = database.getReference("mahasiswa/$nim/nilai/$matkul")

        nilaiRef.get().addOnSuccessListener { snapshot ->
            val nilaiSebelumnya = snapshot.getValue(String::class.java)
            edtNilai.setText(nilaiSebelumnya ?: "")
        }

        AlertDialog.Builder(this)
            .setTitle("Input Nilai ($matkul)")
            .setView(edtNilai)
            .setPositiveButton("Simpan") { _, _ ->
                val nilaiBaru = edtNilai.text.toString()
                if (nilaiBaru.isNotEmpty()) {
                    nilaiRef.setValue(nilaiBaru).addOnSuccessListener {
                        Toast.makeText(this, "Nilai berhasil disimpan", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Nilai tidak boleh kosong", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_logout, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_logout -> {
                startActivity(Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
