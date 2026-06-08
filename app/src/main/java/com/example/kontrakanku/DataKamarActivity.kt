package com.example.kontrakanku

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.floatingactionbutton.FloatingActionButton
import org.json.JSONObject

class DataKamarActivity : AppCompatActivity() {

    private lateinit var btnKembali: TextView
    private lateinit var rvKamar: RecyclerView
    private lateinit var fabTambahKamar: FloatingActionButton

    private lateinit var adapter: KamarAdapter
    private val listKamar = ArrayList<Kamar>()

    private val urlGetKamar = "http://10.0.2.2/kontrakanku/get_kamar.php"
    private val urlTambahKamar = "http://10.0.2.2/kontrakanku/tambah_kamar.php"
    private val urlEditKamar = "http://10.0.2.2/kontrakanku/edit_kamar.php"
    private val urlHapusKamar = "http://10.0.2.2/kontrakanku/hapus_kamar.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_kamar)

        btnKembali = findViewById(R.id.btnKembali)
        rvKamar = findViewById(R.id.rvKamar)
        fabTambahKamar = findViewById(R.id.fabTambahKamar)

        adapter = KamarAdapter(
            listKamar,
            onEditClick = { kamar ->
                showDialogKamar(true, kamar)
            },
            onHapusClick = { kamar ->
                konfirmasiHapus(kamar)
            }
        )

        rvKamar.layoutManager = LinearLayoutManager(this)
        rvKamar.adapter = adapter

        btnKembali.setOnClickListener {
            finish()
        }

        fabTambahKamar.setOnClickListener {
            showDialogKamar(false, null)
        }

        loadKamar()
    }

    override fun onResume() {
        super.onResume()
        loadKamar()
    }

    private fun loadKamar() {
        val request = StringRequest(
            Request.Method.GET,
            urlGetKamar,
            { response ->
                try {
                    val json = JSONObject(response)
                    val success = json.getBoolean("success")

                    if (success) {
                        listKamar.clear()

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

                        adapter.notifyDataSetChanged()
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

    private fun showDialogKamar(isEdit: Boolean, kamar: Kamar?) {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_kamar, null)

        val tvJudulDialog = view.findViewById<TextView>(R.id.tvJudulDialog)
        val etNomorKamar = view.findViewById<EditText>(R.id.etNomorKamar)
        val etLantai = view.findViewById<EditText>(R.id.etLantai)
        val etHarga = view.findViewById<EditText>(R.id.etHarga)
        val rbTersedia = view.findViewById<RadioButton>(R.id.rbTersedia)
        val rbTerisi = view.findViewById<RadioButton>(R.id.rbTerisi)
        val btnBatal = view.findViewById<Button>(R.id.btnBatal)
        val btnSimpan = view.findViewById<Button>(R.id.btnSimpan)

        tvJudulDialog.text = if (isEdit) "Edit Kamar" else "Tambah Kamar"

        if (isEdit && kamar != null) {
            etNomorKamar.setText(kamar.namaKamar)
            etLantai.setText(kamar.lantai)
            etHarga.setText(kamar.harga)

            if (kamar.status == "tersedia") {
                rbTersedia.isChecked = true
            } else {
                rbTerisi.isChecked = true
            }
        }

        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .create()

        btnBatal.setOnClickListener {
            dialog.dismiss()
        }

        btnSimpan.setOnClickListener {
            val namaKamar = etNomorKamar.text.toString().trim()
            val lantai = etLantai.text.toString().trim()
            val harga = etHarga.text.toString().trim()
            val status = if (rbTersedia.isChecked) "tersedia" else "terisi"

            if (namaKamar.isEmpty()) {
                etNomorKamar.error = "Nama kamar wajib diisi"
                etNomorKamar.requestFocus()
                return@setOnClickListener
            }

            if (lantai.isEmpty()) {
                etLantai.error = "Lantai wajib diisi"
                etLantai.requestFocus()
                return@setOnClickListener
            }

            if (harga.isEmpty()) {
                etHarga.error = "Harga wajib diisi"
                etHarga.requestFocus()
                return@setOnClickListener
            }

            if (isEdit && kamar != null) {
                editKamar(kamar.id, namaKamar, lantai, harga, status, dialog)
            } else {
                tambahKamar(namaKamar, lantai, harga, status, dialog)
            }
        }

        dialog.show()
    }

    private fun tambahKamar(
        namaKamar: String,
        lantai: String,
        harga: String,
        status: String,
        dialog: AlertDialog
    ) {
        val request = object : StringRequest(
            Request.Method.POST,
            urlTambahKamar,
            { response ->
                handleResponse(response, dialog)
            },
            { error ->
                Toast.makeText(this, "Koneksi gagal: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "nama_kamar" to namaKamar,
                    "lantai" to lantai,
                    "harga" to harga,
                    "status" to status
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun editKamar(
        id: Int,
        namaKamar: String,
        lantai: String,
        harga: String,
        status: String,
        dialog: AlertDialog
    ) {
        val request = object : StringRequest(
            Request.Method.POST,
            urlEditKamar,
            { response ->
                handleResponse(response, dialog)
            },
            { error ->
                Toast.makeText(this, "Koneksi gagal: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "id" to id.toString(),
                    "nama_kamar" to namaKamar,
                    "lantai" to lantai,
                    "harga" to harga,
                    "status" to status
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun konfirmasiHapus(kamar: Kamar) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Kamar")
            .setMessage("Yakin ingin menghapus ${kamar.namaKamar}?")
            .setPositiveButton("Hapus") { _, _ ->
                hapusKamar(kamar.id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusKamar(id: Int) {
        val request = object : StringRequest(
            Request.Method.POST,
            urlHapusKamar,
            { response ->
                try {
                    val json = JSONObject(response)
                    Toast.makeText(this, json.getString("message"), Toast.LENGTH_SHORT).show()

                    if (json.getBoolean("success")) {
                        loadKamar()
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
                    "id" to id.toString()
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun handleResponse(response: String, dialog: AlertDialog) {
        try {
            val json = JSONObject(response)
            Toast.makeText(this, json.getString("message"), Toast.LENGTH_SHORT).show()

            if (json.getBoolean("success")) {
                dialog.dismiss()
                loadKamar()
            }

        } catch (e: Exception) {
            Toast.makeText(this, "Response error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}