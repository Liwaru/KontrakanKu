package com.example.kontrakanku

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class RiwayatReservasiActivity : AppCompatActivity() {

    private lateinit var rvRiwayatReservasi: RecyclerView
    private lateinit var tvRiwayatKosong: TextView
    private lateinit var btnKembaliDashboard: Button

    private lateinit var adapter: RiwayatReservasiAdapter
    private val listRiwayat = ArrayList<RiwayatReservasi>()

    private val urlRiwayatReservasi = "http://10.0.2.2/kontrakanku/get_riwayat_reservasi.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_riwayat_reservasi)

        rvRiwayatReservasi = findViewById(R.id.rvRiwayatReservasi)
        tvRiwayatKosong = findViewById(R.id.tvRiwayatKosong)
        btnKembaliDashboard = findViewById(R.id.btnKembaliDashboard)

        adapter = RiwayatReservasiAdapter(listRiwayat)

        rvRiwayatReservasi.layoutManager = LinearLayoutManager(this)
        rvRiwayatReservasi.adapter = adapter

        btnKembaliDashboard.setOnClickListener {
            finish()
        }

        loadRiwayatReservasi()
    }

    override fun onResume() {
        super.onResume()
        loadRiwayatReservasi()
    }

    private fun loadRiwayatReservasi() {
        val sharedPref = getSharedPreferences("session", MODE_PRIVATE)
        val userId = sharedPref.getInt("id", 0)

        if (userId == 0) {
            Toast.makeText(this, "Session login tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }

        val request = object : StringRequest(
            Request.Method.POST,
            urlRiwayatReservasi,
            { response ->
                try {
                    val json = JSONObject(response)
                    val success = json.getBoolean("success")

                    listRiwayat.clear()

                    if (success) {
                        val data = json.getJSONArray("data")

                        for (i in 0 until data.length()) {
                            val item = data.getJSONObject(i)

                            listRiwayat.add(
                                RiwayatReservasi(
                                    id = item.getInt("id"),
                                    namaKontrakan = item.optString("nama_kontrakan", "KontrakanKu"),
                                    namaKamar = item.getString("nama_kamar"),
                                    harga = item.getString("harga"),
                                    tanggalReservasi = item.getString("tanggal_reservasi"),
                                    catatan = item.optString("catatan", "-"),
                                    status = item.getString("status")
                                )
                            )
                        }
                    }

                    adapter.notifyDataSetChanged()
                    cekRiwayatKosong()

                } catch (e: Exception) {
                    Toast.makeText(this, "Response error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Koneksi gagal: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "user_id" to userId.toString()
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun cekRiwayatKosong() {
        if (listRiwayat.isEmpty()) {
            tvRiwayatKosong.visibility = View.VISIBLE
            rvRiwayatReservasi.visibility = View.GONE
        } else {
            tvRiwayatKosong.visibility = View.GONE
            rvRiwayatReservasi.visibility = View.VISIBLE
        }
    }
}