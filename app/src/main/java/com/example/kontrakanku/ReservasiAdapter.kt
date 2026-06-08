package com.example.kontrakanku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class ReservasiAdapter(
    private val listReservasi: ArrayList<Reservasi>,
    private val onTerimaClick: (Reservasi) -> Unit,
    private val onTolakClick: (Reservasi) -> Unit
) : RecyclerView.Adapter<ReservasiAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardReservasi: CardView = view.findViewById(R.id.cardReservasi)
        val tvNomorReservasi: TextView = view.findViewById(R.id.tvNomorReservasi)
        val tvUsername: TextView = view.findViewById(R.id.tvUsername)
        val tvNoHp: TextView = view.findViewById(R.id.tvNoHp)
        val tvNamaKamar: TextView = view.findViewById(R.id.tvNamaKamar)
        val tvTanggal: TextView = view.findViewById(R.id.tvTanggal)
        val tvCatatan: TextView = view.findViewById(R.id.tvCatatan)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val layoutAksiReservasi: LinearLayout = view.findViewById(R.id.layoutAksiReservasi)
        val btnTerima: Button = view.findViewById(R.id.btnTerima)
        val btnTolak: Button = view.findViewById(R.id.btnTolak)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reservasi, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = listReservasi.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val reservasi = listReservasi[position]

        holder.tvNomorReservasi.text = "Reservasi #${reservasi.id}"
        holder.tvUsername.text = "Username : ${reservasi.username}"
        holder.tvNoHp.text = "No HP : ${reservasi.noHp}"
        holder.tvNamaKamar.text = "Kamar : ${reservasi.namaKamar}"
        holder.tvTanggal.text = "Tanggal : ${reservasi.tanggalReservasi}"
        holder.tvCatatan.text = "Catatan : ${if (reservasi.catatan.isEmpty()) "-" else reservasi.catatan}"

        when (reservasi.status) {
            "menunggu" -> {
                holder.tvStatus.text = "🟡 Menunggu"
                holder.layoutAksiReservasi.visibility = View.GONE
            }
            "diterima" -> {
                holder.tvStatus.text = "🟢 Diterima"
                holder.layoutAksiReservasi.visibility = View.GONE
            }
            "ditolak" -> {
                holder.tvStatus.text = "🔴 Ditolak"
                holder.layoutAksiReservasi.visibility = View.GONE
            }
            else -> {
                holder.tvStatus.text = reservasi.status
                holder.layoutAksiReservasi.visibility = View.GONE
            }
        }

        holder.cardReservasi.setOnClickListener {
            if (reservasi.status == "menunggu") {
                holder.layoutAksiReservasi.visibility =
                    if (holder.layoutAksiReservasi.visibility == View.VISIBLE) View.GONE else View.VISIBLE
            }
        }

        holder.btnTerima.setOnClickListener {
            onTerimaClick(reservasi)
        }

        holder.btnTolak.setOnClickListener {
            onTolakClick(reservasi)
        }
    }
}