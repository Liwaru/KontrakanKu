package com.example.kontrakanku

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class ReservasiActivity : AppCompatActivity() {

    private lateinit var tvNamaKontrakan: TextView
    private lateinit var tvHargaSewa: TextView
    private lateinit var tvFasilitas: TextView
    private lateinit var rvKamarTersedia: RecyclerView
    private lateinit var tvKosong: TextView
    private lateinit var etCatatan: EditText
    private lateinit var btnKirimReservasi: Button
    private lateinit var btnKembali: Button

    private lateinit var adapter: KamarReservasiAdapter
    private val listKamar = ArrayList<Kamar>()

    private var kamarDipilih: Kamar? = null

    private val urlGetKamarTersedia = "http://10.0.2.2/kontrakanku/get_kamar_tersedia.php"
    private val urlBuatReservasi = "http://10.0.2.2/kontrakanku/buat_reservasi.php"
    private val urlPengaturan = "http://10.0.2.2/kontrakanku/get_pengaturan.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reservasi)

        tvNamaKontrakan = findViewById(R.id.tvNamaKontrakan)
        tvHargaSewa = findViewById(R.id.tvHargaSewa)
        tvFasilitas = findViewById(R.id.tvFasilitas)
        rvKamarTersedia = findViewById(R.id.rvKamarTersedia)
        tvKosong = findViewById(R.id.tvKosong)
        etCatatan = findViewById(R.id.etCatatan)
        btnKirimReservasi = findViewById(R.id.btnKirimReservasi)
        btnKembali = findViewById(R.id.btnKembali)

        adapter = KamarReservasiAdapter(listKamar) { kamar ->
            kamarDipilih = kamar
        }

        rvKamarTersedia.layoutManager = LinearLayoutManager(this)
        rvKamarTersedia.adapter = adapter

        btnKembali.setOnClickListener {
            finish()
        }

        btnKirimReservasi.setOnClickListener {
            kirimReservasi()
        }

        loadPengaturan()
        loadKamarTersedia()
    }

    override fun onResume() {
        super.onResume()
        loadKamarTersedia()
    }

    private fun loadPengaturan() {
        val request = StringRequest(
            Request.Method.GET,
            urlPengaturan,
            { response ->
                try {
                    val json = JSONObject(response)
                    val success = json.getBoolean("success")

                    if (success) {
                        val data = json.getJSONObject("data")

                        tvNamaKontrakan.text = data.getString("nama_kontrakan")
                        tvHargaSewa.text = "Rp ${data.getString("harga_default")} / bulan"
                        tvFasilitas.text = data.getString("deskripsi")
                    } else {
                        Toast.makeText(this, json.getString("message"), Toast.LENGTH_SHORT).show()
                    }

                } catch (e: Exception) {
                    Toast.makeText(this, "Response pengaturan error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Koneksi pengaturan gagal: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )

        Volley.newRequestQueue(this).add(request)
    }

    private fun loadKamarTersedia() {
        val request = StringRequest(
            Request.Method.GET,
            urlGetKamarTersedia,
            { response ->
                try {
                    val json = JSONObject(response)
                    val success = json.getBoolean("success")

                    listKamar.clear()
                    kamarDipilih = null

                    if (success) {
                        val data = json.getJSONArray("data")

                        for (i in 0 until data.length()) {
                            val item = data.getJSONObject(i)

                            listKamar.add(
                                Kamar(
                                    id = item.getInt("id"),
                                    namaKamar = item.getString("nama_kamar"),
                                    lantai = item.getString("lantai"),
                                    harga = item.getString("harga"),
                                    status = item.getString("status")
                                )
                            )
                        }
                    }

                    adapter.notifyDataSetChanged()
                    cekKamarKosong()

                } catch (e: Exception) {
                    Toast.makeText(this, "Response kamar error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Koneksi kamar gagal: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )

        Volley.newRequestQueue(this).add(request)
    }

    private fun cekKamarKosong() {
        if (listKamar.isEmpty()) {
            tvKosong.visibility = View.VISIBLE
            rvKamarTersedia.visibility = View.GONE
        } else {
            tvKosong.visibility = View.GONE
            rvKamarTersedia.visibility = View.VISIBLE
        }
    }

    private fun kirimReservasi() {
        val sharedPref = getSharedPreferences("session", MODE_PRIVATE)
        val userId = sharedPref.getInt("id", 0)
        val catatan = etCatatan.text.toString().trim()

        if (userId == 0) {
            Toast.makeText(this, "Session login tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }

        if (kamarDipilih == null) {
            Toast.makeText(this, "Pilih kamar terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        val request = object : StringRequest(
            Request.Method.POST,
            urlBuatReservasi,
            { response ->
                try {
                    val json = JSONObject(response)
                    Toast.makeText(this, json.getString("message"), Toast.LENGTH_SHORT).show()

                    if (json.getBoolean("success")) {
                        startActivity(Intent(this, StatusReservasiActivity::class.java))
                        finish()
                    }

                } catch (e: Exception) {
                    Toast.makeText(this, "Response reservasi error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Koneksi reservasi gagal: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "user_id" to userId.toString(),
                    "kamar_id" to kamarDipilih!!.id.toString(),
                    "catatan" to catatan
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }
}