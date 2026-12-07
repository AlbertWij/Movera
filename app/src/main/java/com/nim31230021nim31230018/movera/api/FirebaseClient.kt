package com.nim31230021nim31230018.movera.api

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

/**
 * Singleton OkHttpClient untuk Firebase Realtime Database REST API.
 *
 * Firebase RTDB REST (tanpa API key; cukup URL base dari
 * console.project.com) mendukung:
 *   GET  /{path}.json              -> baca data
 *   PUT  /{path}.json             -> tulis data (body JSON)
 *   POST /{path}.json             -> push data baru
 *   DELETE /{path}.json           -> hapus data
 *
 * Lihat dokumentasi:
 *   https://firebase.google.com/docs/database/rest
 */
object FirebaseClient {

    val client: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val JSON = "application/json; charset=utf-8".toMediaType()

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
            throw FirebaseException(e, "Gagal koneksi ke server ($name): ${rootMsg(e)}")
        }
    }

    private fun rootMsg(e: Exception): String {
        var m: Throwable = e
        while (m.cause != null) m = m.cause!!
        return m.message ?: m::class.simpleName ?: "terjadi kesalahan"
    }

    // ---------- primitive operations ----------

    fun get(path: String): String {
        val url = "$baseUrl/$path.json"
        val req = okhttp3.Request.Builder().url(url).get().build()
        val resp = client.newCall(req).execute()
        val body = resp.body?.string() ?: ""
        if (!resp.isSuccessful) throw FirebaseException(
            IllegalStateException("HTTP ${resp.code} $url"),
            "Server menolak ($resp.code). Cek URL Firebase di Api.kt atau aturan database."
        )
        return body
    }

    fun put(path: String, json: String) {
        val url = "$baseUrl/$path.json"
        val body = json.toRequestBody(JSON)
        val req = okhttp3.Request.Builder().url(url).put(body).build()
        val resp = client.newCall(req).execute()
        if (!resp.isSuccessful) {
            val err = resp.body?.string() ?: ""
            throw FirebaseException(
                IllegalStateException("HTTP ${resp.code}: $err"),
                "Gagal menyimpan data: ${err.take(160)}"
            )
        }
    }

    fun delete(path: String) {
        val url = "$baseUrl/$path.json"
        val req = okhttp3.Request.Builder().url(url).delete().build()
        val resp = client.newCall(req).execute()
        if (!resp.isSuccessful) {
            val err = resp.body?.string() ?: ""
            throw FirebaseException(
                IllegalStateException("HTTP ${resp.code}: $err"),
                "Gagal menghapus data: ${err.take(160)}"
            )
        }
    }
}

/** Ekspresi khusus untuk operasi Firebase yang gagal. */
class FirebaseException(cause: Throwable? = null, message: String) :
    Exception(message, cause)
