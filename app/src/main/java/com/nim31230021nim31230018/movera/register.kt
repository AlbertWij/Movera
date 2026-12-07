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
import com.nim31230021nim31230018.movera.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Halaman Registrasi.
 *
 * Persyaratan yang diimplementasikan:
 *  - Isian: nama lengkap, username, password, konfirmasi password
 *  - Validasi: semua isian wajib, username unik, password >= 6 karakter,
 *    konfirmasi password sama
 *  - Jika berhasil -> notifikasi "Registrasi Berhasil" -> kembali ke Login
 */
class register : AppCompatActivity() {

    private lateinit var etNama: EditText
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirm: EditText
    private lateinit var tvValidation: TextView

    private val scope = CoroutineScope(Dispatchers.Main)
    private var job: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etNama = findViewById(R.id.etNama)
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        etConfirm = findViewById(R.id.etConfirm)
        tvValidation = findViewById(R.id.tvValidation)

        findViewById<TextView>(R.id.student_name).text = AppConfig.STUDENT_NAME
        findViewById<TextView>(R.id.student_nim).text = "NIM: ${AppConfig.STUDENT_NIM}"

        findViewById<Button>(R.id.btnRegisterSubmit).setOnClickListener { onSubmit() }
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }

    private fun showValidation(msg: String) {
        tvValidation.text = msg
        tvValidation.visibility = View.VISIBLE
    }

    private fun hideValidation() {
        tvValidation.text = ""
        tvValidation.visibility = View.GONE
    }

    /**
     * Urutan validasi sesuai soal:
     *  1) semua isian wajib diisi
     *  2) username belum dipakai
     *  3) password minimal 6 karakter
     *  4) konfirmasi password sama
     *  5) panggil Firebase untuk menyimpan
     */
    private fun onSubmit() {
        hideValidation()

        val nama = etNama.text.toString().trim()
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString()
        val confirm = etConfirm.text.toString()

        // (1) semua isian wajib
        if (nama.isEmpty() || username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            showValidation(getString(R.string.valid_all_filled))
            return
        }

        // (3) password minimal 6 karakter
        if (password.length < 6) {
            showValidation(getString(R.string.valid_password_min))
            etPassword.requestFocus()
            return
        }

        // (4) konfirmasi password harus sama
        if (password != confirm) {
            showValidation(getString(R.string.valid_password_mismatch))
            etConfirm.requestFocus()
            return
        }

        // (2) username belum dipakai (panggil Firebase di IO thread)
        val btn = findViewById<Button>(R.id.btnRegisterSubmit)
        btn.isEnabled = false
        job = scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (FirebaseRepository.usernameExists(username)) {
                        throw FirebaseException(
                            message = getString(R.string.valid_username_taken)
                        )
                    }
                }

                // (5) simpan ke Firebase
                withContext(Dispatchers.IO) {
                    val user = User(
                        username = username,
                        nama = nama,
                        password = password,
                        createdAt = System.currentTimeMillis()
                    )
                    FirebaseRepository.registerUser(user)
                }

                Snackbar.make(
                    findViewById(R.id.main),
                    getString(R.string.success_registration),
                    Snackbar.LENGTH_LONG
                ).show()

                // (d) kembali ke halaman Login
                finish()
            } catch (e: FirebaseException) {
                showValidation(e.message ?: getString(R.string.valid_generic_error))
            } finally {
                btn.isEnabled = true
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        job?.cancel()
    }
}
