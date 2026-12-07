package com.nim31230021nim31230018.movera.api

import com.android.volley.DefaultRetryPolicy
import com.android.volley.Response
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.StringRequest
import org.json.JSONObject
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

object FirebaseClient {

    private fun q() = Network.queue

    val baseUrl: String = Api.FIREBASE_URL.trimEnd('/')

    fun <T> safe(name: String, block: () -> T): T {
        return try {
            block()
        } catch (e: Exception) {
            val root = rootMsg(e)
            throw FirebaseException(
                cause = e,
                message = when (e) {
                    is UnknownHostException ->
                        "Tidak ada koneksi internet. $root"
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
                message = "Server menolak ($httpCode). Cek URL Firebase di Api.kt. Detail: $errorMessage"
            )
        return response ?: "null"
    }

    fun put(path: String, json: String) {
        val url = "$baseUrl/$path.json"
        val latch = CountDownLatch(1)
        var response: String? = null
        var errorMessage: String? = null
        var httpCode = 0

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
                message = "Gagal menyimpan data: ${errorMessage ?: "HTTP $httpCode"}"
            )
        }
    }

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
                message = "Gagal menghapus data: $errorMessage"
            )
        }
    }
}

class FirebaseException(cause: Throwable? = null, message: String) :
    Exception(message, cause)
