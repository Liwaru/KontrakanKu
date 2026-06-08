package com.example.kontrakanku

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

class DataPenyewaActivity : AppCompatActivity() {

    private lateinit var btnKembali: TextView
    private lateinit var rvPenyewa: RecyclerView
    private lateinit var tvPenyewaKosong: TextView

    private lateinit var adapter: PenyewaAdapter
    private val listPenyewa = ArrayList<Penyewa>()

    private val urlGetPenyewa = "http://10.0.2.2/kontrakanku/get_penyewa.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_penyewa)

        btnKembali = findViewById(R.id.btnKembali)
        rvPenyewa = findViewById(R.id.rvPenyewa)
        tvPenyewaKosong = findViewById(R.id.tvPenyewaKosong)

        adapter = PenyewaAdapter(listPenyewa)

        rvPenyewa.layoutManager = LinearLayoutManager(this)
        rvPenyewa.adapter = adapter

        btnKembali.setOnClickListener {
            finish()
        }

        loadPenyewa()
    }

    override fun onResume() {
        super.onResume()
        loadPenyewa()
    }

    private fun loadPenyewa() {
        val request = StringRequest(
            Request.Method.GET,
            urlGetPenyewa,
            { response ->
                try {
                    val json = JSONObject(response)
                    val success = json.getBoolean("success")

                    listPenyewa.clear()

                    if (success) {
                        val data = json.getJSONArray("data")

                        for (i in 0 until data.length()) {
                            val item = data.getJSONObject(i)

                            listPenyewa.add(
                                Penyewa(
                                    id = item.getInt("id"),
                                    username = item.getString("username"),
                                    noHp = item.getString("no_hp"),
                                    namaKamar = item.optString("nama_kamar", ""),
                                    status = item.getString("status"),
                                    statusReservasi = item.optString("status_reservasi", "")
                                )
                            )
                        }

                        adapter.notifyDataSetChanged()
                        cekDataKosong()

                    } else {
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
        if (listPenyewa.isEmpty()) {
            tvPenyewaKosong.visibility = View.VISIBLE
            rvPenyewa.visibility = View.GONE
        } else {
            tvPenyewaKosong.visibility = View.GONE
            rvPenyewa.visibility = View.VISIBLE
        }
    }
}