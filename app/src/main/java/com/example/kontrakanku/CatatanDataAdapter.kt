package com.example.kontrakanku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CatatanDataAdapter(
    private val listCatatan: ArrayList<CatatanAktivitas>,
    private val onPulihkanClick: (CatatanAktivitas) -> Unit
) : RecyclerView.Adapter<CatatanDataAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAktivitas: TextView = view.findViewById(R.id.tvAktivitas)
        val tvDetailData: TextView = view.findViewById(R.id.tvDetailData)
        val tvTanggal: TextView = view.findViewById(R.id.tvTanggal)
        val btnPulihkan: Button = view.findViewById(R.id.btnPulihkan)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_catatan_data, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = listCatatan.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val catatan = listCatatan[position]

        holder.tvAktivitas.text = catatan.aktivitas
        holder.tvDetailData.text = "Data dari tabel ${catatan.tabel} dapat dipulihkan."
        holder.tvTanggal.text = catatan.createdAt

        holder.btnPulihkan.setOnClickListener {
            onPulihkanClick(catatan)
        }
    }
}