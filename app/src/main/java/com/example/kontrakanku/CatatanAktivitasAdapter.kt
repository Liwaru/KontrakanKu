package com.example.kontrakanku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CatatanAktivitasAdapter(
    private val listCatatan: ArrayList<CatatanAktivitas>
) : RecyclerView.Adapter<CatatanAktivitasAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAktivitas: TextView = view.findViewById(R.id.tvAktivitas)
        val tvDetail: TextView = view.findViewById(R.id.tvDetail)
        val tvTanggal: TextView = view.findViewById(R.id.tvTanggal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_catatan_aktivitas, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = listCatatan.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val catatan = listCatatan[position]

        holder.tvAktivitas.text = catatan.aktivitas
        holder.tvDetail.text = "Tabel: ${catatan.tabel}"
        holder.tvTanggal.text = catatan.createdAt
    }
}