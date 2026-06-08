package com.example.kontrakanku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class KamarReservasiAdapter(
    private val listKamar: ArrayList<Kamar>,
    private val onKamarClick: (Kamar) -> Unit
) : RecyclerView.Adapter<KamarReservasiAdapter.ViewHolder>() {

    private var selectedPosition = -1

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardKamar: CardView = view.findViewById(R.id.cardKamar)
        val tvNamaKamar: TextView = view.findViewById(R.id.tvNamaKamar)
        val tvLantai: TextView = view.findViewById(R.id.tvLantai)
        val tvHarga: TextView = view.findViewById(R.id.tvHarga)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_kamar_reservasi, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = listKamar.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val kamar = listKamar[position]

        holder.tvNamaKamar.text = kamar.namaKamar
        holder.tvLantai.text = "Lantai ${kamar.lantai}"
        holder.tvHarga.text = "Rp ${kamar.harga} / bulan"
        holder.tvStatus.text = if (position == selectedPosition) {
            "✅ Dipilih"
        } else {
            "🟢 Tersedia"
        }

        holder.cardKamar.alpha = if (position == selectedPosition) 1.0f else 0.85f

        holder.cardKamar.setOnClickListener {
            selectedPosition = holder.adapterPosition
            onKamarClick(kamar)
            notifyDataSetChanged()
        }
    }
}