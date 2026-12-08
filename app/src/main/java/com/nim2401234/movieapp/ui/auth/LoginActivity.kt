package com.nim2401234.movieapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.nim2401234.movieapp.R
import com.nim2401234.movieapp.data.SessionManager
import com.nim2401234.movieapp.data.remote.ApiClient
import com.nim2401234.movieapp.databinding.ActivityLoginBinding
import com.nim2401234.movieapp.ui.admin.AdminActivity
import com.nim2401234.movieapp.ui.main.MainActivity
import com.nim2401234.movieapp.util.hideKeyboard
import com.nim2401234.movieapp.util.snack
import com.nim2401234.movieapp.util.startFresh
import com.nim2401234.movieapp.util.toFriendlyMessage
import com.nim2401234.movieapp.util.toast

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var session: SessionManager

    private val registerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val username = result.data?.getStringExtra(RegisterActivity.EXTRA_USERNAME)
                if (!username.isNullOrBlank()) {
                    binding.etUsername.setText(username)
                    binding.etPassword.text?.clear()
                    binding.etPassword.requestFocus()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)

        if (session.isUserLoggedIn) {
            startFresh(MainActivity::class.java); return
        }
        if (session.isAdminLoggedIn) {
            startFresh(AdminActivity::class.java); return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.etUsername.doAfterTextChanged { binding.tilUsername.error = null }
        binding.etPassword.doAfterTextChanged { binding.tilPassword.error = null }
        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin(); true
            } else false
        }

        binding.btnLogin.setOnClickListener { attemptLogin() }
        binding.btnRegister.setOnClickListener {
            registerLauncher.launch(Intent(this, RegisterActivity::class.java))
        }
        binding.btnAdmin.setOnClickListener {
            startActivity(Intent(this, AdminLoginActivity::class.java))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ApiClient.cancelAll(this)
    }

    private fun attemptLogin() {
        hideKeyboard()
        val username = binding.etUsername.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()

        binding.tilUsername.error = null
        binding.tilPassword.error = null

        if (username.isEmpty() || password.isEmpty()) {
            if (username.isEmpty()) binding.tilUsername.error = "Username wajib diisi"
            if (password.isEmpty()) binding.tilPassword.error = "Password wajib diisi"
            binding.root.snack(
                if (username.isEmpty() && password.isEmpty()) "Username dan password belum diisi."
                else "Isian belum lengkap. Lengkapi semua kolom terlebih dahulu."
            )
            return
        }

        setLoading(true)
        ApiClient.login(
            this,
            username,
            password,
            tag = this,
            onSuccess = { res ->
                val user = res.data
                if (res.success && user != null) {
                    session.saveUser(user)
                    toast("Selamat datang, ${user.fullName}!")
                    startFresh(MainActivity::class.java)
                } else {
                    when (res.code) {
                        "USER_NOT_FOUND" -> binding.tilUsername.error = res.message
                        "WRONG_PASSWORD" -> binding.tilPassword.error = res.message
                    }
                    binding.root.snack(res.message)
                }
                setLoading(false)
            },
            onError = { e ->
                binding.root.snack(e.toFriendlyMessage(isBackend = true))
                setLoading(false)
            }
        )
    }

    private fun setLoading(loading: Boolean) {
        binding.progress.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !loading
        binding.btnLogin.text = getString(if (loading) R.string.processing else R.string.login)
    }
}
