package com.example.kontrakanku

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class StatusReservasiActivity : AppCompatActivity() {

    private lateinit var tvIconStatus: TextView
    private lateinit var tvJudulStatus: TextView
    private lateinit var tvStatusReservasi: TextView
    private lateinit var tvNamaKontrakan: TextView
    private lateinit var tvNamaKamar: TextView
    private lateinit var tvHargaSewa: TextView
    private lateinit var tvTanggalReservasi: TextView
    private lateinit var tvCatatanReservasi: TextView
    private lateinit var tvPesanStatus: TextView
    private lateinit var btnHubungiPemilik: Button
    private lateinit var btnDashboard: Button

    private var noHpPemilik: String = ""

    private val urlStatusReservasi = "http://10.0.2.2/kontrakanku/get_status_reservasi.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_status_reservasi)

        tvIconStatus = findViewById(R.id.tvIconStatus)
        tvJudulStatus = findViewById(R.id.tvJudulStatus)
        tvStatusReservasi = findViewById(R.id.tvStatusReservasi)
        tvNamaKontrakan = findViewById(R.id.tvNamaKontrakan)
        tvNamaKamar = findViewById(R.id.tvNamaKamar)
        tvHargaSewa = findViewById(R.id.tvHargaSewa)
        tvTanggalReservasi = findViewById(R.id.tvTanggalReservasi)
        tvCatatanReservasi = findViewById(R.id.tvCatatanReservasi)
        tvPesanStatus = findViewById(R.id.tvPesanStatus)
        btnHubungiPemilik = findViewById(R.id.btnHubungiPemilik)
        btnDashboard = findViewById(R.id.btnDashboard)

        btnDashboard.setOnClickListener {
            startActivity(Intent(this, DashboardPenyewaActivity::class.java))
            finish()
        }

        btnHubungiPemilik.setOnClickListener {
            hubungiPemilik()
        }

        loadStatusReservasi()
    }

    override fun onResume() {
        super.onResume()
        loadStatusReservasi()
    }

    private fun loadStatusReservasi() {
        val sharedPref = getSharedPreferences("session", MODE_PRIVATE)
        val userId = sharedPref.getInt("id", 0)

        if (userId == 0) {
            Toast.makeText(this, "Session login tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }

        val request = object : StringRequest(
            Request.Method.POST,
            urlStatusReservasi,
            { response ->
                try {
                    val json = JSONObject(response)
                    val success = json.getBoolean("success")

                    if (success) {
                        val data = json.getJSONObject("data")

                        val namaKontrakan = data.optString("nama_kontrakan", "KontrakanKu")
                        val namaKamar = data.optString("nama_kamar", "-")
                        val harga = data.optString("harga", "0")
                        val tanggal = data.optString("tanggal_reservasi", "-")
                        val catatan = data.optString("catatan", "-")
                        val status = data.optString("status", "menunggu")

                        noHpPemilik = data.optString("no_hp_pemilik", "")

                        tvNamaKontrakan.text = "🏠 $namaKontrakan"
                        tvNamaKamar.text = "🛏️ $namaKamar"
                        tvHargaSewa.text = "💰 Rp $harga / bulan"
                        tvTanggalReservasi.text = "📅 $tanggal"
                        tvCatatanReservasi.text = "📝 Catatan: ${if (catatan.isEmpty()) "-" else catatan}"

                        tampilkanStatus(status)
                    } else {
                        tvIconStatus.text = "📭"
                        tvJudulStatus.text = "Belum Ada Reservasi"
                        tvStatusReservasi.text = "Status: -"
                        tvNamaKontrakan.text = "🏠 -"
                        tvNamaKamar.text = "🛏️ -"
                        tvHargaSewa.text = "💰 -"
                        tvTanggalReservasi.text = "📅 -"
                        tvCatatanReservasi.text = "📝 Catatan: -"
                        tvPesanStatus.text = json.optString("message", "Kamu belum memiliki reservasi.")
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
                    "user_id" to userId.toString()
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun tampilkanStatus(status: String) {
        when (status) {
            "menunggu" -> {
                tvIconStatus.text = "⏳"
                tvJudulStatus.text = "Reservasi Menunggu"
                tvStatusReservasi.text = "Status: Menunggu"
                tvStatusReservasi.setTextColor(android.graphics.Color.parseColor("#F59E0B"))
                tvPesanStatus.text = "Reservasi kamu sedang menunggu konfirmasi dari pemilik."
            }

            "diterima" -> {
                tvIconStatus.text = "✅"
                tvJudulStatus.text = "Reservasi Diterima"
                tvStatusReservasi.text = "Status: Diterima"
                tvStatusReservasi.setTextColor(android.graphics.Color.parseColor("#16A34A"))
                tvPesanStatus.text = "Reservasi kamu telah diterima. Silakan hubungi pemilik untuk proses selanjutnya."
            }

            "ditolak" -> {
                tvIconStatus.text = "❌"
                tvJudulStatus.text = "Reservasi Ditolak"
                tvStatusReservasi.text = "Status: Ditolak"
                tvStatusReservasi.setTextColor(android.graphics.Color.parseColor("#DC2626"))
                tvPesanStatus.text = "Reservasi kamu ditolak. Silakan pilih kamar lain yang tersedia."
            }

            else -> {
                tvIconStatus.text = "ℹ️"
                tvJudulStatus.text = "Status Reservasi"
                tvStatusReservasi.text = "Status: $status"
                tvPesanStatus.text = "Status reservasi kamu sedang diperbarui."
            }
        }
    }

    private fun hubungiPemilik() {
        if (noHpPemilik.isEmpty()) {
            Toast.makeText(this, "Nomor HP pemilik belum tersedia", Toast.LENGTH_SHORT).show()
            return
        }

        val nomor = noHpPemilik
            .replace(" ", "")
            .replace("-", "")
            .replace("+", "")

        val nomorWa = if (nomor.startsWith("0")) {
            "62" + nomor.substring(1)
        } else {
            nomor
        }

        val pesan = "Halo, saya ingin menanyakan reservasi kontrakan saya."
        val url = "https://wa.me/$nomorWa?text=${Uri.encode(pesan)}"

        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}