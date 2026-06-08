package com.example.kontrakanku

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class DataReservasiActivity : AppCompatActivity() {

    private lateinit var btnKembali: TextView
    private lateinit var rvReservasi: RecyclerView
    private lateinit var tvReservasiKosong: TextView

    private lateinit var adapter: ReservasiAdapter
    private val listReservasi = ArrayList<Reservasi>()

    private val urlGetReservasi = "http://10.0.2.2/kontrakanku/get_reservasi.php"
    private val urlUpdateStatus = "http://10.0.2.2/kontrakanku/update_status_reservasi.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_reservasi)

        btnKembali = findViewById(R.id.btnKembali)
        rvReservasi = findViewById(R.id.rvReservasi)
        tvReservasiKosong = findViewById(R.id.tvReservasiKosong)

        adapter = ReservasiAdapter(
            listReservasi,
            onTerimaClick = { reservasi ->
                konfirmasiUpdate(reservasi, "diterima")
            },
            onTolakClick = { reservasi ->
                konfirmasiUpdate(reservasi, "ditolak")
            }
        )

        rvReservasi.layoutManager = LinearLayoutManager(this)
        rvReservasi.adapter = adapter

        btnKembali.setOnClickListener {
            finish()
        }

        loadReservasi()
    }

    override fun onResume() {
        super.onResume()
        loadReservasi()
    }

    private fun loadReservasi() {
        val request = StringRequest(
            Request.Method.GET,
            urlGetReservasi,
            { response ->
                try {
                    val json = JSONObject(response)
                    val success = json.getBoolean("success")

                    if (success) {
                        listReservasi.clear()

                        val data = json.getJSONArray("data")

                        for (i in 0 until data.length()) {
                            val item = data.getJSONObject(i)

                            listReservasi.add(
                                Reservasi(
                                    id = item.getInt("id"),
                                    username = item.getString("username"),
                                    noHp = item.getString("no_hp"),
                                    namaKamar = item.getString("nama_kamar"),
                                    tanggalReservasi = item.getString("tanggal_reservasi"),
                                    catatan = item.optString("catatan", "-"),
                                    status = item.getString("status")
                                )
                            )
                        }

                        adapter.notifyDataSetChanged()
                        cekDataKosong()

                    } else {
                        listReservasi.clear()
                        adapter.notifyDataSetChanged()
                        cekDataKosong()
                        Toast.makeText(this, json.getString("message"), Toast.LENGTH_SHORT).show()
                    }

                } catch (e: Exception) {
                    Toast.makeText(this, "Response error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Koneksi gagal: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )

        Volley.newRequestQueue(this).add(request)
    }

    private fun cekDataKosong() {
        if (listReservasi.isEmpty()) {
            tvReservasiKosong.visibility = View.VISIBLE
            rvReservasi.visibility = View.GONE
        } else {
            tvReservasiKosong.visibility = View.GONE
            rvReservasi.visibility = View.VISIBLE
        }
    }

    private fun konfirmasiUpdate(reservasi: Reservasi, statusBaru: String) {
        val pesan = if (statusBaru == "diterima") {
            "Yakin ingin menerima reservasi ${reservasi.username}?"
        } else {
            "Yakin ingin menolak reservasi ${reservasi.username}?"
        }

        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Reservasi")
            .setMessage(pesan)
            .setPositiveButton("Ya") { _, _ ->
                updateStatusReservasi(reservasi.id, statusBaru)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateStatusReservasi(idReservasi: Int, statusBaru: String) {
        val sharedPref = getSharedPreferences("session", MODE_PRIVATE)
        val userId = sharedPref.getInt("id", 0)

        val request = object : StringRequest(
            Request.Method.POST,
            urlUpdateStatus,
            { response ->
                try {
                    val json = JSONObject(response)
                    Toast.makeText(this, json.getString("message"), Toast.LENGTH_SHORT).show()

                    if (json.getBoolean("success")) {
                        loadReservasi()
                    }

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
                    "id" to idReservasi.toString(),
                    "status" to statusBaru,
                    "user_id" to userId.toString()
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }
}