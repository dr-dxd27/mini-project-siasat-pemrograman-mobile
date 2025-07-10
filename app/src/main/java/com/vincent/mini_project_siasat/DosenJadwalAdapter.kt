package com.vincent.mini_project_siasat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DosenJadwalAdapter(private val list: List<DosenJadwal>) : RecyclerView.Adapter<DosenJadwalAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtDosen = view.findViewById<TextView>(R.id.txtDosen)
        val txtJadwal = view.findViewById<TextView>(R.id.txtJadwal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_jadwal_dosen, parent, false)
        return ViewHolder(v)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.txtDosen.text = "Dosen: ${item.dosen}"
        val detail = item.matkulList.joinToString("\n") { "- ${it.first}: ${it.second}" }
        holder.txtJadwal.text = detail
    }
}
