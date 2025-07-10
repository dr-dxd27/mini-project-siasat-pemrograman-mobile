package com.vincent.mini_project_siasat

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.firebase.database.FirebaseDatabase

class NilaiFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_nilai, container, false)
        val txtNilai = view.findViewById<TextView>(R.id.txtNilai)

        val sharedPref = requireContext().getSharedPreferences("SIASAT_PREF", Context.MODE_PRIVATE)
        val nim = sharedPref.getString("nim", null)

        if (nim != null) {
            val dbNilai = FirebaseDatabase.getInstance()
                .getReference("mahasiswa")
                .child(nim)
                .child("nilai")

            dbNilai.get().addOnSuccessListener {
                val nilaiMap = it.value as? Map<*, *> ?: emptyMap<String, String>()
                if (nilaiMap.isNotEmpty()) {
                    txtNilai.text = nilaiMap.entries.joinToString("\n") { entry ->
                        "${entry.key}: ${entry.value}"
                    }
                } else {
                    txtNilai.text = "Belum ada nilai yang tersedia."
                }
            }.addOnFailureListener {
                txtNilai.text = "Gagal memuat nilai: ${it.message}"
            }
        } else {
            txtNilai.text = "NIM tidak ditemukan. Silakan login ulang."
        }

        return view
    }
}
