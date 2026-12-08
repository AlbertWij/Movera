package com.nim2401234.movieapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.nim2401234.movieapp.R
import com.nim2401234.movieapp.data.remote.ApiClient
import com.nim2401234.movieapp.databinding.ActivityRegisterBinding
import com.nim2401234.movieapp.util.hideKeyboard
import com.nim2401234.movieapp.util.snack
import com.nim2401234.movieapp.util.toFriendlyMessage
import com.nim2401234.movieapp.util.toast

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnRegister.setOnClickListener { attemptRegister() }
        binding.etConfirm.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptRegister(); true
            } else false
        }

        binding.etFullName.doAfterTextChanged { binding.tilFullName.error = null }
        binding.etUsername.doAfterTextChanged { binding.tilUsername.error = null }
        binding.etPassword.doAfterTextChanged { binding.tilPassword.error = null }
        binding.etConfirm.doAfterTextChanged { binding.tilConfirm.error = null }
    }

    override fun onDestroy() {
        super.onDestroy()
        ApiClient.cancelAll(this)
    }

    private fun attemptRegister() {
        hideKeyboard()
        val fullName = binding.etFullName.text?.toString()?.trim().orEmpty()
        val username = binding.etUsername.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()
        val confirm = binding.etConfirm.text?.toString().orEmpty()

        var valid = true

        if (fullName.isEmpty()) {
            binding.tilFullName.error = "Nama lengkap wajib diisi"; valid = false
        }
        if (username.isEmpty()) {
            binding.tilUsername.error = "Username wajib diisi"; valid = false
        } else if (username.any { it.isWhitespace() }) {
            binding.tilUsername.error = "Username tidak boleh mengandung spasi"; valid = false
        }
        if (password.isEmpty()) {
            binding.tilPassword.error = "Password wajib diisi"; valid = false
        } else if (password.length < 6) {
            binding.tilPassword.error = "Password minimal 6 karakter"; valid = false
        }
        if (confirm.isEmpty()) {
            binding.tilConfirm.error = "Konfirmasi password wajib diisi"; valid = false
        } else if (confirm != password) {
            binding.tilConfirm.error = "Konfirmasi password tidak sama dengan password"; valid = false
        }

        if (!valid) {
            binding.root.snack("Periksa kembali data yang Anda isi.")
            return
        }

        setLoading(true)
        ApiClient.register(
            this,
            fullName,
            username,
            password,
            tag = this,
            onSuccess = { res ->
                if (res.success) {
                    showSuccess(username)
                } else {
                    when (res.field) {
                        "username" -> binding.tilUsername.error = res.message
                        "password" -> binding.tilPassword.error = res.message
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

    private fun showSuccess(username: String) {
        toast("Registrasi Berhasil")
        MaterialAlertDialogBuilder(this)
            .setTitle("Registrasi Berhasil")
            .setMessage("Akun @$username berhasil dibuat. Silakan login menggunakan akun tersebut.")
            .setCancelable(false)
            .setPositiveButton("OK") { _, _ ->
                setResult(RESULT_OK, Intent().putExtra(EXTRA_USERNAME, username))
                finish()
            }
            .show()
    }

    private fun setLoading(loading: Boolean) {
        binding.progress.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled = !loading
        binding.btnRegister.text = getString(if (loading) R.string.processing else R.string.register)
    }

    companion object {
        const val EXTRA_USERNAME = "extra_username"
    }
}
