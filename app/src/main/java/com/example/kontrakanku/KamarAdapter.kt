package com.example.kontrakanku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class KamarAdapter(
    private val listKamar: ArrayList<Kamar>,
    private val onEditClick: (Kamar) -> Unit,
    private val onHapusClick: (Kamar) -> Unit
) : RecyclerView.Adapter<KamarAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardKamar: CardView = view.findViewById(R.id.cardKamar)
        val tvNamaKamar: TextView = view.findViewById(R.id.tvNamaKamar)
        val tvLantai: TextView = view.findViewById(R.id.tvLantai)
        val tvHarga: TextView = view.findViewById(R.id.tvHarga)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val layoutAksi: LinearLayout = view.findViewById(R.id.layoutAksi)
        val btnEdit: Button = view.findViewById(R.id.btnEdit)
        val btnHapus: Button = view.findViewById(R.id.btnHapus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_kamar, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = listKamar.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val kamar = listKamar[position]

        holder.tvNamaKamar.text = kamar.namaKamar
        holder.tvLantai.text = "Lantai ${kamar.lantai}"
        holder.tvHarga.text = "Rp ${kamar.harga} / bulan"

        if (kamar.status == "tersedia") {
            holder.tvStatus.text = "🟢 Tersedia"
        } else {
            holder.tvStatus.text = "🔴 Terisi"
        }

        holder.layoutAksi.visibility = View.GONE

        holder.cardKamar.setOnClickListener {
            holder.layoutAksi.visibility =
                if (holder.layoutAksi.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        holder.btnEdit.setOnClickListener {
            onEditClick(kamar)
        }

        holder.btnHapus.setOnClickListener {
            onHapusClick(kamar)
        }
    }
}