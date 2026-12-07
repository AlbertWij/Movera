package com.nim31230021nim31230018.movera

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.snackbar.Snackbar
import com.nim31230021nim31230018.movera.api.FirebaseException
import com.nim31230021nim31230018.movera.api.FirebaseRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Halaman Login (role pengguna).
 *
 * Persyaratan yang diimplementasikan:
 *  - Menampilkan nama & NIM mahasiswa (ketentuan umum)
 *  - Mencantumkan sumber data API ("Data dari TVmaze")
 *  - Tombol "Register" -> [register]
 *  - Tombol "Admin" -> [loginAdmin]
 *  - Validasi berbeda untuk: isian kosong, username tidak terdaftar, password salah
 */
class login : AppCompatActivity() {

    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var tvValidation: TextView
    private lateinit var btnLogin: Button

    private var loginJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        fillStudentInfo()
        wireButtons()

        // Jika masih ada sesi pengguna aktif, lewati ke Activity Utama.
        if (SessionManager.isUser(this)) {
            startMainAndFinish()
        }
    }

    private fun bindViews() {
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        tvValidation = findViewById(R.id.tvValidation)
        btnLogin = findViewById(R.id.btnLogin)
    }

    private fun fillStudentInfo() {
        findViewById<TextView>(R.id.student_name).text = AppConfig.STUDENT_NAME
        findViewById<TextView>(R.id.student_nim).text = "NIM: ${AppConfig.STUDENT_NIM}"
    }

    private fun wireButtons() {
        btnLogin.setOnClickListener { onLogin() }
        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            startActivity(Intent(this, register::class.java))
        }
        findViewById<Button>(R.id.btnAdmin).setOnClickListener {
            startActivity(Intent(this, loginAdmin::class.java))
        }
    }

    private fun showValidation(message: String) {
        tvValidation.text = message
        tvValidation.visibility = View.VISIBLE
    }

    private fun hideValidation() {
        tvValidation.text = ""
        tvValidation.visibility = View.GONE
    }

    /**
     * Alur login:
     *  1) Validasi kelengkapan isian -> pesan berbeda tiap kondisi
     *  2) Panggil Firebase (dispatch di IO) -> pesan berbeda untuk
     *     username tidak terdaftar vs password salah vs koneksi gagal
     *  3) Simpan sesi lalu masuk ke Activity Utama
     */
    private fun onLogin() {
        hideValidation()

        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString()

        // (a) isian tidak lengkap -> pesan spesifik
        if (username.isEmpty()) {
            showValidation("Username tidak boleh kosong")
            etUsername.requestFocus()
            return
        }
        if (password.isEmpty()) {
            showValidation("Password tidak boleh kosong")
            etPassword.requestFocus()
            return
        }

        // (b) panggil Firebase; pesan berbeda tiap error
        val btn = btnLogin
        btn.isEnabled = false
        loginJob = CoroutineScope(Dispatchers.Main).launch {
            try {
                val user = withContext(Dispatchers.IO) {
                    FirebaseRepository.loginUser(username, password)
                }
                Snackbar.make(
                    findViewById(R.id.main),
                    getString(R.string.success_login, user.nama),
                    Snackbar.LENGTH_SHORT
                ).show()
                SessionManager.saveUser(this@login, user.nama, user.username)
                startMainAndFinish()
            } catch (e: FirebaseException) {
                showValidation(e.message ?: getString(R.string.valid_generic_error))
                Snackbar.make(
                    findViewById(R.id.main),
                    e.message ?: "Gagal login",
                    Snackbar.LENGTH_LONG
                ).show()
            } finally {
                btn.isEnabled = true
            }
        }
    }

    private fun startMainAndFinish() {
        val intent = Intent(this, main::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        loginJob?.cancel()
    }
}
