package com.example.kontrakanku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PenyewaAdapter(
    private val listPenyewa: ArrayList<Penyewa>
) : RecyclerView.Adapter<PenyewaAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvUsername: TextView = view.findViewById(R.id.tvUsername)
        val tvNoHp: TextView = view.findViewById(R.id.tvNoHp)
        val tvKamar: TextView = view.findViewById(R.id.tvKamar)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_penyewa, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = listPenyewa.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val penyewa = listPenyewa[position]

        holder.tvUsername.text = penyewa.username
        holder.tvNoHp.text = "📞 ${penyewa.noHp}"

        holder.tvKamar.text = if (penyewa.namaKamar.isEmpty() || penyewa.namaKamar == "null") {
            "🏠 Belum menempati kamar"
        } else {
            "🏠 ${penyewa.namaKamar}"
        }

        holder.tvStatus.text = if (penyewa.status == "aktif") {
            "🟢 Aktif"
        } else {
            "🔴 Nonaktif"
        }
    }
}