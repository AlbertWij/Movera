package com.nim2401234.movieapp.ui.auth

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.nim2401234.movieapp.R
import com.nim2401234.movieapp.data.SessionManager
import com.nim2401234.movieapp.data.remote.ApiClient
import com.nim2401234.movieapp.databinding.ActivityAdminLoginBinding
import com.nim2401234.movieapp.ui.admin.AdminActivity
import com.nim2401234.movieapp.util.hideKeyboard
import com.nim2401234.movieapp.util.snack
import com.nim2401234.movieapp.util.startFresh
import com.nim2401234.movieapp.util.toFriendlyMessage
import com.nim2401234.movieapp.util.toast

class AdminLoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminLoginBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        session = SessionManager(this)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnLogin.setOnClickListener { attemptLogin() }
        binding.etUsername.doAfterTextChanged { binding.tilUsername.error = null }
        binding.etPassword.doAfterTextChanged { binding.tilPassword.error = null }
        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin(); true
            } else false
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
            if (username.isEmpty()) binding.tilUsername.error = "Username admin wajib diisi"
            if (password.isEmpty()) binding.tilPassword.error = "Password admin wajib diisi"
            binding.root.snack("Isian login admin belum lengkap.")
            return
        }

        setLoading(true)
        ApiClient.adminLogin(
            this,
            username,
            password,
            tag = this,
            onSuccess = { res ->
                val admin = res.data
                if (res.success && admin != null) {
                    session.clearUser()
                    session.saveAdmin(admin)
                    toast("Login admin berhasil")
                    startFresh(AdminActivity::class.java)
                } else {
                    when (res.code) {
                        "ADMIN_NOT_FOUND" -> binding.tilUsername.error = res.message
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
        binding.btnLogin.text = getString(if (loading) R.string.processing else R.string.login_as_admin)
    }
}
