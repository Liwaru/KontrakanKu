package com.example.kontrakanku

import android.app.AlertDialog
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

class CatatanAktivitasActivity : AppCompatActivity() {

    private lateinit var btnKembali: TextView
    private lateinit var btnTabAktivitas: Button
    private lateinit var btnTabData: Button
    private lateinit var rvCatatanAktivitas: RecyclerView
    private lateinit var tvCatatanKosong: TextView

    private val listCatatan = ArrayList<CatatanAktivitas>()

    private lateinit var aktivitasAdapter: CatatanAktivitasAdapter
    private lateinit var dataAdapter: CatatanDataAdapter

    private var tipeAktif = "aktivitas"

    private val urlGetAktivitas = "http://10.0.2.2/kontrakanku/get_aktivitas.php"
    private val urlPulihkanData = "http://10.0.2.2/kontrakanku/pulihkan_data.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_catatan_aktivitas)

        btnKembali = findViewById(R.id.btnKembali)
        btnTabAktivitas = findViewById(R.id.btnTabAktivitas)
        btnTabData = findViewById(R.id.btnTabData)
        rvCatatanAktivitas = findViewById(R.id.rvCatatanAktivitas)
        tvCatatanKosong = findViewById(R.id.tvCatatanKosong)

        aktivitasAdapter = CatatanAktivitasAdapter(listCatatan)

        dataAdapter = CatatanDataAdapter(listCatatan) { catatan ->
            konfirmasiPulihkan(catatan)
        }

        rvCatatanAktivitas.layoutManager = LinearLayoutManager(this)

        btnKembali.setOnClickListener {
            finish()
        }

        btnTabAktivitas.setOnClickListener {
            tipeAktif = "aktivitas"
            ubahTab()
            loadCatatan()
        }

        btnTabData.setOnClickListener {
            tipeAktif = "data"
            ubahTab()
            loadCatatan()
        }

        ubahTab()
        loadCatatan()
    }

    override fun onResume() {
        super.onResume()
        loadCatatan()
    }

    private fun ubahTab() {
        if (tipeAktif == "aktivitas") {
            btnTabAktivitas.setBackgroundColor(android.graphics.Color.parseColor("#2563EB"))
            btnTabAktivitas.setTextColor(android.graphics.Color.WHITE)

            btnTabData.setBackgroundColor(android.graphics.Color.WHITE)
            btnTabData.setTextColor(android.graphics.Color.parseColor("#2563EB"))

            rvCatatanAktivitas.adapter = aktivitasAdapter
        } else {
            btnTabData.setBackgroundColor(android.graphics.Color.parseColor("#2563EB"))
            btnTabData.setTextColor(android.graphics.Color.WHITE)

            btnTabAktivitas.setBackgroundColor(android.graphics.Color.WHITE)
            btnTabAktivitas.setTextColor(android.graphics.Color.parseColor("#2563EB"))

            rvCatatanAktivitas.adapter = dataAdapter
        }
    }

    private fun loadCatatan() {
        val request = object : StringRequest(
            Request.Method.POST,
            urlGetAktivitas,
            { response ->
                try {
                    val json = JSONObject(response)
                    val success = json.getBoolean("success")

                    listCatatan.clear()

                    if (success) {
                        val data = json.getJSONArray("data")

                        for (i in 0 until data.length()) {
                            val item = data.getJSONObject(i)

                            listCatatan.add(
                                CatatanAktivitas(
                                    id = item.getInt("id"),
                                    aktivitas = item.getString("aktivitas"),
                                    tipe = item.getString("tipe"),
                                    tabel = item.optString("tabel", "-"),
                                    dataId = item.optInt("data_id", 0),
                                    status = item.optString("status", ""),
                                    createdAt = item.getString("created_at")
                                )
                            )
                        }
                    }

                    aktivitasAdapter.notifyDataSetChanged()
                    dataAdapter.notifyDataSetChanged()
                    cekDataKosong()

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
                    "tipe" to tipeAktif
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun cekDataKosong() {
        if (listCatatan.isEmpty()) {
            tvCatatanKosong.visibility = View.VISIBLE
            rvCatatanAktivitas.visibility = View.GONE
        } else {
            tvCatatanKosong.visibility = View.GONE
            rvCatatanAktivitas.visibility = View.VISIBLE
        }
    }

    private fun konfirmasiPulihkan(catatan: CatatanAktivitas) {
        AlertDialog.Builder(this)
            .setTitle("Pulihkan Data")
            .setMessage("Yakin ingin memulihkan data dari tabel ${catatan.tabel}?")
            .setPositiveButton("Pulihkan") { _, _ ->
                pulihkanData(catatan.id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun pulihkanData(idAktivitas: Int) {
        val sharedPref = getSharedPreferences("session", MODE_PRIVATE)
        val userId = sharedPref.getInt("id", 0)

        val request = object : StringRequest(
            Request.Method.POST,
            urlPulihkanData,
            { response ->
                try {
                    val json = JSONObject(response)
                    Toast.makeText(this, json.getString("message"), Toast.LENGTH_SHORT).show()

                    if (json.getBoolean("success")) {
                        loadCatatan()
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
                    "id" to idAktivitas.toString(),
                    "user_id" to userId.toString()
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }
}