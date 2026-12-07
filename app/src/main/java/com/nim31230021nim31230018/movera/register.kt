package com.nim31230021nim31230018.movera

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

        findViewById<TextView>(R.id.student_name).text = AppConfig.STUDENTS
        findViewById<TextView>(R.id.student_nim).text = "NIM: ${AppConfig.NIMS}"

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

    private fun onSubmit() {
        hideValidation()

        val nama = etNama.text.toString().trim()
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString()
        val confirm = etConfirm.text.toString()

        if (nama.isEmpty() || username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            showValidation(getString(R.string.valid_all_filled))
            return
        }

        if (password.length < 6) {
            showValidation(getString(R.string.valid_password_min))
            etPassword.requestFocus()
            return
        }

        if (password != confirm) {
            showValidation(getString(R.string.valid_password_mismatch))
            etConfirm.requestFocus()
            return
        }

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
