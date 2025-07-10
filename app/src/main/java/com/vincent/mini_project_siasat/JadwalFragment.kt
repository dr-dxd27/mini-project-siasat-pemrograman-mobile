package com.vincent.mini_project_siasat

import android.content.Context
import android.os.Bundle
import android.view.*
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.firebase.database.FirebaseDatabase

class JadwalFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_jadwal, container, false)
        val txtJadwal = view.findViewById<TextView>(R.id.txtJadwal)

        // ✅ Ambil NIM dari SharedPreferences
        val sharedPrefs = requireContext().getSharedPreferences("SIASAT_PREF", Context.MODE_PRIVATE)
        val nim = sharedPrefs.getString("nim", null) ?: return view

        val db = FirebaseDatabase.getInstance().getReference("mahasiswa").child(nim).child("matkulDiambil")

        db.get().addOnSuccessListener { matkulSnapshot ->
            val matkulList = mutableListOf<String>()
            matkulSnapshot.children.forEach {
                val nama = it.getValue(String::class.java)
                if (nama != null) matkulList.add(nama)
            }

            val dbMatkul = FirebaseDatabase.getInstance().getReference("matkul")
            val jadwalList = mutableListOf<String>()

            matkulList.forEach { matkul ->
                dbMatkul.child(matkul).child("jadwal").get().addOnSuccessListener {
                    val jadwal = it.value?.toString() ?: "-"
                    jadwalList.add("$matkul: $jadwal")
                    txtJadwal.text = jadwalList.joinToString("\n")
                }
            }
        }

        return view
    }
}
