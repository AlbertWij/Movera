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
 * Halaman Login Admin.
 *
 * Persyaratan yang diimplementasikan:
 *  - Isian username & password admin + validasi
 *  - Akun admin tidak memerlukan registrasi (sudah disimpan di DB sejak awal)
 *  - Setelah sukses -> [adminDashboard]
 *
 * Kredensial admin (wajib dicantumkan di laporan):
 *  username = "admin"
 *  password = "admin123"
 *  (seed manual ke Firebase, lihat Api.kt)
 */
class loginAdmin : AppCompatActivity() {

    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var tvValidation: TextView
    private var job: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login_admin)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        tvValidation = findViewById(R.id.tvValidation)

        findViewById<TextView>(R.id.student_name).text = AppConfig.STUDENT_NAME
        findViewById<TextView>(R.id.student_nim).text = "NIM: ${AppConfig.STUDENT_NIM}"

        findViewById<Button>(R.id.btnLogin).setOnClickListener { onLogin() }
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

    private fun onLogin() {
        hideValidation()

        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString()

        if (username.isEmpty() || password.isEmpty()) {
            showValidation(getString(R.string.valid_all_filled))
            return
        }

        val btn = findViewById<Button>(R.id.btnLogin)
        btn.isEnabled = false
        job = CoroutineScope(Dispatchers.Main).launch {
            try {
                val admin = withContext(Dispatchers.IO) {
                    FirebaseRepository.loginAdmin(username, password)
                }
                Snackbar.make(
                    findViewById(R.id.main),
                    getString(R.string.success_login, admin.nama),
                    Snackbar.LENGTH_SHORT
                ).show()
                SessionManager.saveAdmin(this@loginAdmin, admin.nama, admin.username)
                val intent = Intent(this@loginAdmin, adminDashboard::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            } catch (e: FirebaseException) {
                showValidation(e.message ?: getString(R.string.valid_generic_error))
                Snackbar.make(
                    findViewById(R.id.main),
                    e.message ?: "Gagal login admin",
                    Snackbar.LENGTH_LONG
                ).show()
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
