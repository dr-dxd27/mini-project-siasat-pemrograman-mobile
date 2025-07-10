package com.vincent.mini_project_siasat

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class KaprodiActivity : AppCompatActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var spinnerDosen: Spinner
    private lateinit var recyclerMahasiswa: RecyclerView
    private lateinit var recyclerJadwal: RecyclerView
    private lateinit var mahasiswaAdapter: MahasiswaAdapter
    private val listMahasiswa = mutableListOf<Mahasiswa>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kaprodi)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "SIASAT - Kaprodi"

        database = FirebaseDatabase.getInstance()

        val edtNIM = findViewById<EditText>(R.id.edtNIMBaru)
        val edtNama = findViewById<EditText>(R.id.edtNamaBaru)
        val edtPassword = findViewById<EditText>(R.id.edtPasswordBaru)
        val btnTambah = findViewById<Button>(R.id.btnTambahMahasiswa)

        btnTambah.setOnClickListener {
            val nim = edtNIM.text.toString()
            val nama = edtNama.text.toString()
            val password = edtPassword.text.toString()

            if (nim.isNotEmpty() && nama.isNotEmpty() && password.isNotEmpty()) {
                val dbMahasiswa = database.getReference("mahasiswa")
                val dbUsers = database.getReference("users")

                val dataMahasiswa = mapOf(
                    "nim" to nim,
                    "nama" to nama,
                    "jadwal" to "",
                    "nilai" to mapOf<String, String>(),
                    "matkulDiambil" to listOf<String>()
                )
                val dataUser = mapOf(
                    "password" to password,
                    "role" to "mahasiswa",
                    "nim" to nim
                )

                dbMahasiswa.child(nim).setValue(dataMahasiswa).addOnSuccessListener {
                    dbUsers.child(nim).setValue(dataUser).addOnSuccessListener {
                        Toast.makeText(this, "Mahasiswa berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                        edtNIM.text.clear()
                        edtNama.text.clear()
                        edtPassword.text.clear()
                        loadMahasiswa()
                    }
                }.addOnFailureListener {
                    Toast.makeText(this, "Gagal menambahkan mahasiswa", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Field tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        }

        val edtNamaMatkul = findViewById<EditText>(R.id.edtNamaMatkul)
        val edtJam = findViewById<EditText>(R.id.edtJam)
        val btnTambahMatkul = findViewById<Button>(R.id.btnTambahMatkul)
        spinnerDosen = findViewById(R.id.spinnerDosen)

        loadDosenToSpinner()

        btnTambahMatkul.setOnClickListener {
            val namaMatkul = edtNamaMatkul.text.toString()
            val dosen = spinnerDosen.selectedItem?.toString() ?: ""
            val jadwal = edtJam.text.toString()

            if (namaMatkul.isNotEmpty() && dosen.isNotEmpty() && jadwal.isNotEmpty()) {
                val matkulRef = database.getReference("matkul")
                val data = mapOf(
                    "dosen" to dosen,
                    "jadwal" to jadwal
                )
                matkulRef.child(namaMatkul).setValue(data)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Mata kuliah berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                        edtNamaMatkul.text.clear()
                        edtJam.text.clear()
                        loadJadwalMatkul()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Gagal menambahkan matkul", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(this, "Field tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        }

        recyclerMahasiswa = findViewById(R.id.recyclerMahasiswa)
        recyclerMahasiswa.layoutManager = LinearLayoutManager(this)
        mahasiswaAdapter = MahasiswaAdapter(listMahasiswa)
        recyclerMahasiswa.adapter = mahasiswaAdapter

        recyclerJadwal = findViewById(R.id.recyclerJadwal)
        recyclerJadwal.layoutManager = LinearLayoutManager(this)

        loadMahasiswa()
        loadJadwalMatkul()
    }

    private fun loadMahasiswa() {
        val mahasiswaRef = database.getReference("mahasiswa")
        mahasiswaRef.get().addOnSuccessListener { snapshot ->
            listMahasiswa.clear()
            snapshot.children.forEach {
                val nim = it.key ?: return@forEach
                val nama = it.child("nama").getValue(String::class.java) ?: ""
                listMahasiswa.add(Mahasiswa(nim, nama))
            }
            mahasiswaAdapter.notifyDataSetChanged()
        }
    }

    private fun loadJadwalMatkul() {
        val jadwalRef = database.getReference("matkul")
        jadwalRef.get().addOnSuccessListener { snapshot ->
            val mapDosen = mutableMapOf<String, MutableList<Pair<String, String>>>()

            snapshot.children.forEach { matkulSnap ->
                val namaMatkul = matkulSnap.key ?: return@forEach
                val dosen = matkulSnap.child("dosen").getValue(String::class.java) ?: ""
                val jadwal = matkulSnap.child("jadwal").getValue(String::class.java) ?: ""

                if (!mapDosen.containsKey(dosen)) {
                    mapDosen[dosen] = mutableListOf()
                }
                mapDosen[dosen]?.add(Pair(namaMatkul, jadwal))
            }

            val listDosenJadwal = mapDosen.map { (dosen, listMatkul) ->
                DosenJadwal(dosen, listMatkul)
            }

            recyclerJadwal.adapter = DosenJadwalAdapter(listDosenJadwal)
        }
    }

    private fun loadDosenToSpinner() {
        val usersRef = database.getReference("users")
        usersRef.get().addOnSuccessListener { snapshot ->
            val dosenList = snapshot.children
                .filter { it.child("role").value == "dosen" }
                .map { it.key.toString() }

            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, dosenList)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerDosen.adapter = adapter
        }
    }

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
            .setMessage("Yakin ingin keluar dari akun?")
            .setPositiveButton("Ya") { _, _ ->
                startActivity(Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                finish()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
