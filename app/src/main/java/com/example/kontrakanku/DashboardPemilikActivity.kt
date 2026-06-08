package com.example.kontrakanku

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class DashboardPemilikActivity : AppCompatActivity() {

    private lateinit var tvHaloPemilik: TextView
    private lateinit var tvTotalKamar: TextView
    private lateinit var tvKamarTersedia: TextView
    private lateinit var tvKamarTerisi: TextView
    private lateinit var tvReservasiMenunggu: TextView

    private lateinit var cardDataKamar: CardView
    private lateinit var cardDataReservasi: CardView
    private lateinit var cardDataPenyewa: CardView
    private lateinit var cardCatatanAktivitas: CardView
    private lateinit var btnLogout: Button

    private val urlDashboardPemilik = "http://10.0.2.2/kontrakanku/get_dashboard_pemilik.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_pemilik)

        tvHaloPemilik = findViewById(R.id.tvHaloPemilik)
        tvTotalKamar = findViewById(R.id.tvTotalKamar)
        tvKamarTersedia = findViewById(R.id.tvKamarTersedia)
        tvKamarTerisi = findViewById(R.id.tvKamarTerisi)
        tvReservasiMenunggu = findViewById(R.id.tvReservasiMenunggu)

        cardDataKamar = findViewById(R.id.cardDataKamar)
        cardDataReservasi = findViewById(R.id.cardDataReservasi)
        cardDataPenyewa = findViewById(R.id.cardDataPenyewa)
        cardCatatanAktivitas = findViewById(R.id.cardCatatanAktivitas)
        btnLogout = findViewById(R.id.btnLogout)

        val sharedPref = getSharedPreferences("session", MODE_PRIVATE)
        val username = sharedPref.getString("username", "Pemilik")
        tvHaloPemilik.text = "Halo, $username"

        loadDashboardPemilik()

        cardDataKamar.setOnClickListener {
            startActivity(Intent(this, DataKamarActivity::class.java))
        }

        cardDataReservasi.setOnClickListener {
            startActivity(Intent(this, DataReservasiActivity::class.java))
        }

        cardDataPenyewa.setOnClickListener {
            startActivity(Intent(this, DataPenyewaActivity::class.java))
        }

        cardCatatanAktivitas.setOnClickListener {
            startActivity(Intent(this, CatatanAktivitasActivity::class.java))
        }

        btnLogout.setOnClickListener {
            sharedPref.edit().clear().apply()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadDashboardPemilik()
    }

    private fun loadDashboardPemilik() {
        val request = StringRequest(
            Request.Method.GET,
            urlDashboardPemilik,
            { response ->
                try {
                    val json = JSONObject(response)
                    val success = json.getBoolean("success")

                    if (success) {
                        val data = json.getJSONObject("data")

                        val totalKamar = data.getInt("total_kamar")
                        val kamarTersedia = data.getInt("kamar_tersedia")
                        val kamarTerisi = data.getInt("kamar_terisi")
                        val reservasiMenunggu = data.getInt("reservasi_menunggu")

                        tvTotalKamar.text = "Total Kamar\n$totalKamar"
                        tvKamarTersedia.text = "Tersedia\n$kamarTersedia"
                        tvKamarTerisi.text = "Terisi\n$kamarTerisi"
                        tvReservasiMenunggu.text = "Menunggu\n$reservasiMenunggu"
                    } else {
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
}