package com.nim31230021nim31230018.movera.api

import android.app.Application
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Response
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Client HTTP untuk Firebase Realtime Database REST API berbasis
 * **Volley**.
 *
 * Firebase RTDB REST (tanpa API key; cukup URL base dari
 * console.project.com) mendukung:
 *   GET    /{path}.json   -> baca data
 *   PUT    /{path}.json   -> tulis data (body JSON)
 *   DELETE /{path}.json   -> hapus data
 *
 * Semua fungsi di kelas ini bersifat **blok** (menggunakan
 * CountDownLatch) sehingga harus dipanggil dari coroutine
 * `Dispatchers.IO` atau worker thread. Jangan dari main thread.
 *
 * Lihat dokumentasi:
 *   https://firebase.google.com/docs/database/rest
 */
object FirebaseClient {

    private var queue: com.android.volley.RequestQueue? = null

    /** Dipanggil dari [MoveraApp]. */
    fun init(app: Application) {
        queue = Volley.newRequestQueue(app)
    }

    private fun q(): com.android.volley.RequestQueue =
        queue ?: throw IllegalStateException("FirebaseClient belum diinisialisasi. Panggil MoveraApp.onCreate() dulu.")

    /** URL base Firebase (harus di-set lewat Api.kt, bukan kosong). */
    val baseUrl: String = Api.FIREBASE_URL.trimEnd('/')

    /**
     * Jalankan [block] dan kembalikan hasilnya, atau throw
     * [FirebaseException] dengan pesan yang ramah pengguna.
     */
    fun <T> safe(name: String, block: () -> T): T {
        return try {
            block()
        } catch (e: Exception) {
            val root = rootMsg(e)
            throw FirebaseException(
                cause = e,
                message = when (e) {
                    is UnknownHostException ->
                        "Tidak ada koneksi internet (server tidak ditemukan). $root"
                    is SocketTimeoutException ->
                        "Koneksi ke server lambat / timeout. $root"
                    is FirebaseException -> e.message ?: "Gagal koneksi ke server ($name)"
                    else -> "Gagal koneksi ke server ($name): $root"
                }
            )
        }
    }

    private fun rootMsg(e: Exception): String {
        var m: Throwable = e
        while (m.cause != null) m = m.cause!!
        return m.message ?: m::class.simpleName ?: "terjadi kesalahan"
    }

    // ---------- blocking primitives ----------

    /** Baca sebuah node Firebase. Mengembalikan string JSON (atau "null"). */
    fun get(path: String): String {
        val url = "$baseUrl/$path.json"
        val latch = CountDownLatch(1)
        var response: String? = null
        var errorMessage: String? = null
        var httpCode = 0

        val req = StringRequest(
            com.android.volley.Request.Method.GET,
            url,
            Response.Listener { resp ->
                response = resp
                httpCode = 200
                latch.countDown()
            },
            Response.ErrorListener { err ->
                // Firebase mengembalikan 404 + body "null" saat node kosong;
                // dianggap valid (kosong).
                httpCode = err.networkResponse?.statusCode ?: 0
                if (httpCode == 404) {
                    response = "null"
                } else {
                    errorMessage = err.message ?: "HTTP $httpCode"
                }
                latch.countDown()
            }
        ).apply {
            retryPolicy = DefaultRetryPolicy(30_000, 0, 1f)
        }
        q().add(req)

        val ok = latch.await(35, TimeUnit.SECONDS)
        if (!ok) throw SocketTimeoutException("Firebase GET timeout: $url")
        if (errorMessage != null)
            throw FirebaseException(
                message = "Server menolak ($httpCode). Cek URL Firebase di Api.kt atau aturan database. Detail: $errorMessage"
            )
        return response ?: "null"
    }

    /**
     * Tulis node Firebase. [json] harus berupa string JSON valid
     * (mis. hasil `Gson().toJson(obj)`).
     */
    fun put(path: String, json: String) {
        val url = "$baseUrl/$path.json"
        val latch = CountDownLatch(1)
        var response: String? = null
        var errorMessage: String? = null
        var httpCode = 0

        // Pakai JSONObjectRequest karena StringRequest tidak punya
        // overload dengan body byte[] di Volley 1.2.x
        val body = JSONObject(json)
        val req = JsonObjectRequest(
            com.android.volley.Request.Method.PUT,
            url,
            body,
            Response.Listener { resp ->
                response = resp.toString()
                httpCode = 200
                latch.countDown()
            },
            Response.ErrorListener { err ->
                httpCode = err.networkResponse?.statusCode ?: 0
                errorMessage = err.message ?: "HTTP $httpCode"
                latch.countDown()
            }
        ).apply {
            retryPolicy = DefaultRetryPolicy(30_000, 0, 1f)
        }
        q().add(req)

        val ok = latch.await(35, TimeUnit.SECONDS)
        if (!ok) throw SocketTimeoutException("Firebase PUT timeout: $url")
        if (httpCode != 200) {
            throw FirebaseException(
                message = "Gagal menyimpan data: ${errorMessage ?: "HTTP $httpCode"} (body: ${response?.take(160) ?: "-"})"
            )
        }
    }

    /** Hapus sebuah node Firebase. */
    fun delete(path: String) {
        val url = "$baseUrl/$path.json"
        val latch = CountDownLatch(1)
        var response: String? = null
        var errorMessage: String? = null
        var httpCode = 0

        val req = JsonObjectRequest(
            com.android.volley.Request.Method.DELETE,
            url,
            null,
            Response.Listener { resp ->
                response = resp.toString()
                httpCode = 200
                latch.countDown()
            },
            Response.ErrorListener { err ->
                httpCode = err.networkResponse?.statusCode ?: 0
                if (httpCode == 404) {
                    // Node tidak ada = sudah terhapus
                    httpCode = 200
                    response = "null"
                } else {
                    errorMessage = err.message ?: "HTTP $httpCode"
                }
                latch.countDown()
            }
        ).apply {
            retryPolicy = DefaultRetryPolicy(30_000, 0, 1f)
        }
        q().add(req)

        val ok = latch.await(35, TimeUnit.SECONDS)
        if (!ok) throw SocketTimeoutException("Firebase DELETE timeout: $url")
        if (errorMessage != null) {
            throw FirebaseException(
                message = "Gagal menghapus data: $errorMessage (body: ${response?.take(160) ?: "-"})"
            )
        }
    }
}

/** Ekspresi khusus untuk operasi Firebase yang gagal. */
class FirebaseException(cause: Throwable? = null, message: String) :
    Exception(message, cause)
