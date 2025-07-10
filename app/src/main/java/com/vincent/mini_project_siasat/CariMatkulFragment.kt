package com.vincent.mini_project_siasat

import android.content.Context
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.firebase.database.FirebaseDatabase

class CariMatkulFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_cari_matkul, container, false)
        val layout = view.findViewById<LinearLayout>(R.id.listMatkul)

        val dbMatkul = FirebaseDatabase.getInstance().getReference("matkul")

        dbMatkul.get().addOnSuccessListener { snapshot ->
            snapshot.children.forEach { matkul ->
                val nama = matkul.key ?: return@forEach

                val button = Button(requireContext()).apply {
                    text = "Ambil $nama"
                    setOnClickListener {
                        // ✅ Ambil NIM dari SharedPreferences
                        val sharedPrefs = requireContext().getSharedPreferences("SIASAT_PREF", Context.MODE_PRIVATE)
                        val nim = sharedPrefs.getString("nim", null)

                        if (nim != null) {
                            val mahasiswaInfo = mapOf("nim" to nim, "nama" to "Mahasiswa $nim", "nilai" to "-")

                            // Tambahkan ke data mahasiswa
                            FirebaseDatabase.getInstance().getReference("mahasiswa")
                                .child(nim)
                                .child("matkulDiambil")
                                .push()
                                .setValue(nama)

                            // Tambahkan juga ke matkul.mahasiswa
                            dbMatkul.child(nama).child("mahasiswa").push().setValue(mahasiswaInfo)

                            Toast.makeText(requireContext(), "Berhasil mengambil $nama", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(requireContext(), "NIM tidak ditemukan", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                layout.addView(button)
            }
        }

        return view
    }
}
