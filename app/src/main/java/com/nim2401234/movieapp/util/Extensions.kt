package com.nim2401234.movieapp.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import com.android.volley.NoConnectionError
import com.android.volley.ParseError
import com.android.volley.ServerError
import com.android.volley.TimeoutError
import com.android.volley.VolleyError
import com.google.android.material.snackbar.Snackbar
import com.google.gson.JsonParseException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Locale

fun Context.toast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

fun View.snack(message: String) {
    Snackbar.make(this, message, Snackbar.LENGTH_LONG).show()
}

fun Activity.hideKeyboard() {
    val view = currentFocus ?: return
    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.hideSoftInputFromWindow(view.windowToken, 0)
}

fun Activity.startFresh(target: Class<out Activity>) {
    startActivity(Intent(this, target).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    })
    finish()
}

fun Context.isOnline(): Boolean {
    val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

fun Throwable.toFriendlyMessage(isBackend: Boolean = false): String = when (this) {
    is NoConnectionError ->
        if (isBackend) "Tidak dapat terhubung ke server. Pastikan Apache & MySQL (XAMPP) aktif dan BASE_URL sudah benar."
        else "Tidak ada koneksi internet. Periksa koneksi Anda lalu coba lagi."
    is TimeoutError, is SocketTimeoutException ->
        "Koneksi terlalu lama (timeout). Silakan coba lagi."
    is ServerError ->
        "Server mengembalikan kesalahan. Silakan coba lagi."
    is ParseError ->
        if (isBackend) "Respons web service tidak valid. Periksa file PHP dan koneksi database."
        else "Format data dari server tidak valid."
    is VolleyError ->
        cause?.toFriendlyMessage(isBackend) ?: (localizedMessage ?: "Terjadi kesalahan jaringan Volley.")
    is UnknownHostException ->
        "Tidak ada koneksi internet. Periksa koneksi Anda lalu coba lagi."
    is ConnectException ->
        if (isBackend) "Tidak dapat terhubung ke server. Pastikan Apache & MySQL (XAMPP) aktif dan BASE_URL sudah benar."
        else "Tidak dapat terhubung. Periksa koneksi internet Anda."
    is JsonParseException ->
        if (isBackend) "Respons web service tidak valid. Periksa file PHP dan koneksi database."
        else "Format data dari server tidak valid."
    else -> "Terjadi kesalahan: ${localizedMessage ?: javaClass.simpleName}"
}

object DateUtil {
    private val input = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    private val output = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))

    fun pretty(raw: String?): String {
        if (raw.isNullOrBlank()) return "-"
        return try {
            val date = input.parse(raw) ?: return raw
            output.format(date) + " WIB"
        } catch (e: Exception) {
            raw
        }
    }
}
