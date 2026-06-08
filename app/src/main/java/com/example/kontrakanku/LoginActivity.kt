package com.example.kontrakanku

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvRegister: TextView

    private val urlLogin = "http://10.0.2.2/kontrakanku/login.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegister = findViewById(R.id.tvRegister)

        cekSession()

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty()) {
                etUsername.error = "Username wajib diisi"
                etUsername.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                etPassword.error = "Password wajib diisi"
                etPassword.requestFocus()
                return@setOnClickListener
            }

            login(username, password)
        }

        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun login(username: String, password: String) {
        val request = object : StringRequest(
            Request.Method.POST,
            urlLogin,
            { response ->
                try {
                    val json = JSONObject(response)
                    val success = json.getBoolean("success")
                    val message = json.getString("message")

                    if (success) {
                        val user = json.getJSONObject("user")

                        val id = user.getInt("id")
                        val namaUser = user.getString("username")
                        val noHp = user.getString("no_hp")
                        val level = user.getInt("level")
                        val status = user.getString("status")

                        if (status != "aktif") {
                            Toast.makeText(this, "Akun Anda nonaktif", Toast.LENGTH_SHORT).show()
                        } else {
                            val sharedPref = getSharedPreferences("session", MODE_PRIVATE)
                            val editor = sharedPref.edit()
                            editor.putBoolean("login", true)
                            editor.putInt("id", id)
                            editor.putString("username", namaUser)
                            editor.putString("no_hp", noHp)
                            editor.putInt("level", level)
                            editor.apply()

                            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

                            if (level == 1) {
                                startActivity(Intent(this, DashboardPenyewaActivity::class.java))
                                finish()
                            } else if (level == 2) {
                                startActivity(Intent(this, DashboardPemilikActivity::class.java))
                                finish()
                            } else {
                                Toast.makeText(this, "Level tidak dikenali", Toast.LENGTH_SHORT).show()
                            }
                        }

                        val sharedPref = getSharedPreferences("session", MODE_PRIVATE)
                        val editor = sharedPref.edit()
                        editor.putBoolean("login", true)
                        editor.putInt("id", id)
                        editor.putString("username", namaUser)
                        editor.putString("no_hp", noHp)
                        editor.putInt("level", level)
                        editor.apply()

                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

                        if (level == 1) {
                            startActivity(Intent(this, DashboardPenyewaActivity::class.java))
                        } else if (level == 2) {
                            startActivity(Intent(this, DashboardPemilikActivity::class.java))
                        } else {
                            Toast.makeText(this, "Level tidak dikenali", Toast.LENGTH_SHORT).show()
                        }

                        finish()
                    } else {
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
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
                    "username" to username,
                    "password" to password
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun cekSession() {
        val sharedPref = getSharedPreferences("session", MODE_PRIVATE)
        val isLogin = sharedPref.getBoolean("login", false)
        val level = sharedPref.getInt("level", 0)

        if (isLogin) {
            if (level == 1) {
                startActivity(Intent(this, DashboardPenyewaActivity::class.java))
                finish()
            } else if (level == 2) {
                startActivity(Intent(this, DashboardPemilikActivity::class.java))
                finish()
            }
        }
    }
}