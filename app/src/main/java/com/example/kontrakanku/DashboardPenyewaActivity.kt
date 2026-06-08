package com.example.kontrakanku

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class DashboardPenyewaActivity : AppCompatActivity() {

    private lateinit var tvGreeting: TextView
    private lateinit var tvNamaKontrakan: TextView
    private lateinit var tvHargaSewa: TextView
    private lateinit var tvRingkasanFasilitas: TextView
    private lateinit var tvInfoBiaya: TextView
    private lateinit var tvDetailLantai1: TextView
    private lateinit var tvDetailLantai2: TextView
    private lateinit var tvKamar1: TextView
    private lateinit var tvKamar2: TextView
    private lateinit var tvKamar3: TextView
    private lateinit var tvKamar4: TextView
    private lateinit var tvNamaPemilik: TextView
    private lateinit var tvNoHpPemilik: TextView
    private lateinit var tvJamOperasional: TextView
    private lateinit var tvKetentuan1: TextView
    private lateinit var btnReservasi: Button
    private lateinit var btnRiwayatReservasi: Button
    private lateinit var btnLogout: Button

    private val urlDashboard = "http://10.0.2.2/kontrakanku/get_dashboard_penyewa.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_penyewa)

        tvGreeting = findViewById(R.id.tvGreeting)
        tvNamaKontrakan = findViewById(R.id.tvNamaKontrakan)
        tvHargaSewa = findViewById(R.id.tvHargaSewa)
        tvRingkasanFasilitas = findViewById(R.id.tvRingkasanFasilitas)
        tvInfoBiaya = findViewById(R.id.tvInfoBiaya)
        tvDetailLantai1 = findViewById(R.id.tvDetailLantai1)
        tvDetailLantai2 = findViewById(R.id.tvDetailLantai2)
        tvKamar1 = findViewById(R.id.tvKamar1)
        tvKamar2 = findViewById(R.id.tvKamar2)
        tvKamar3 = findViewById(R.id.tvKamar3)
        tvKamar4 = findViewById(R.id.tvKamar4)
        tvNamaPemilik = findViewById(R.id.tvNamaPemilik)
        tvNoHpPemilik = findViewById(R.id.tvNoHpPemilik)
        tvJamOperasional = findViewById(R.id.tvJamOperasional)
        tvKetentuan1 = findViewById(R.id.tvKetentuan1)
        btnReservasi = findViewById(R.id.btnReservasi)
        btnRiwayatReservasi = findViewById(R.id.btnRiwayatReservasi)
        btnLogout = findViewById(R.id.btnLogout)

        val sharedPref = getSharedPreferences("session", MODE_PRIVATE)
        val username = sharedPref.getString("username", "Penyewa")
        tvGreeting.text = "Halo, $username"

        loadDashboard()

        btnReservasi.setOnClickListener {
            startActivity(Intent(this, ReservasiActivity::class.java))
        }

        btnRiwayatReservasi.setOnClickListener {
            startActivity(Intent(this, RiwayatReservasiActivity::class.java))
        }

        btnLogout.setOnClickListener {
            val editor = sharedPref.edit()
            editor.clear()
            editor.apply()

            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun loadDashboard() {
        val request = StringRequest(
            Request.Method.GET,
            urlDashboard,
            { response ->
                try {
                    val json = JSONObject(response)
                    val success = json.getBoolean("success")

                    if (success) {
                        val pengaturan = json.getJSONObject("pengaturan")
                        val kamar = json.getJSONArray("kamar")

                        tvNamaKontrakan.text = pengaturan.getString("nama_kontrakan")
                        tvHargaSewa.text = "Rp ${pengaturan.getString("harga_default")} / bulan"
                        tvRingkasanFasilitas.text = pengaturan.getString("deskripsi")
                        tvInfoBiaya.text = "Air dan listrik dibayar sendiri oleh penyewa."

                        tvNamaPemilik.text = "Nama Pemilik: ${pengaturan.getString("nama_pemilik")}"
                        tvNoHpPemilik.text = "No. HP: ${pengaturan.getString("no_hp")}"
                        tvJamOperasional.text = "Jam Operasional: ${pengaturan.getString("jam_operasional")}"
                        tvKetentuan1.text = "• ${pengaturan.getString("alamat")}"

                        var lantai1 = ""
                        var lantai2 = ""

                        for (i in 0 until kamar.length()) {
                            val item = kamar.getJSONObject(i)

                            val namaKamar = item.getString("nama_kamar")
                            val lantai = item.getString("lantai")
                            val status = item.getString("status")

                            val statusText = if (status == "tersedia") {
                                "🟢 Tersedia"
                            } else {
                                "🔴 Terisi"
                            }

                            val textKamar = "$namaKamar - $statusText"

                            when (i) {
                                0 -> tvKamar1.text = textKamar
                                1 -> tvKamar2.text = textKamar
                                2 -> tvKamar3.text = textKamar
                                3 -> tvKamar4.text = textKamar
                            }

                            if (lantai == "1" || lantai.lowercase().contains("1")) {
                                lantai1 += "$namaKamar, "
                            } else {
                                lantai2 += "$namaKamar, "
                            }
                        }

                        tvDetailLantai1.text = "Lantai 1: ${lantai1.trim().trimEnd(',')}"
                        tvDetailLantai2.text = "Lantai 2: ${lantai2.trim().trimEnd(',')}"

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