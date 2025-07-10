package com.vincent.mini_project_siasat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MatkulDosenAdapter(
    private val matkulList: List<String>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<MatkulDosenAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtMatkul: TextView = view.findViewById(R.id.txtMatkul)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_matkul_dosen, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val namaMatkul = matkulList[position]
        holder.txtMatkul.text = namaMatkul
        holder.itemView.setOnClickListener { onClick(namaMatkul) }
    }

    override fun getItemCount(): Int = matkulList.size
}
