package com.example.kontrakanku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RiwayatReservasiAdapter(
    private val listRiwayat: ArrayList<RiwayatReservasi>
) : RecyclerView.Adapter<RiwayatReservasiAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNamaKontrakan: TextView = view.findViewById(R.id.tvNamaKontrakan)
        val tvDetailKamar: TextView = view.findViewById(R.id.tvDetailKamar)
        val tvTanggalReservasi: TextView = view.findViewById(R.id.tvTanggalReservasi)
        val tvCatatan: TextView = view.findViewById(R.id.tvCatatan)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_riwayat_reservasi, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = listRiwayat.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val riwayat = listRiwayat[position]

        holder.tvNamaKontrakan.text = riwayat.namaKontrakan
        holder.tvDetailKamar.text = "${riwayat.namaKamar} • Rp ${riwayat.harga} / bulan"
        holder.tvTanggalReservasi.text = "Tanggal Reservasi: ${riwayat.tanggalReservasi}"
        holder.tvCatatan.text = "Catatan: ${if (riwayat.catatan.isEmpty()) "-" else riwayat.catatan}"

        when (riwayat.status) {
            "menunggu" -> {
                holder.tvStatus.text = "Menunggu Konfirmasi"
                holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#F59E0B"))
                holder.tvStatus.setBackgroundColor(android.graphics.Color.parseColor("#FEF3C7"))
            }
            "diterima" -> {
                holder.tvStatus.text = "Diterima"
                holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#16A34A"))
                holder.tvStatus.setBackgroundColor(android.graphics.Color.parseColor("#DCFCE7"))
            }
            "ditolak" -> {
                holder.tvStatus.text = "Ditolak"
                holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#DC2626"))
                holder.tvStatus.setBackgroundColor(android.graphics.Color.parseColor("#FEE2E2"))
            }
            else -> {
                holder.tvStatus.text = riwayat.status
            }
        }
    }
}