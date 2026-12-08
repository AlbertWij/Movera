package com.nim2401234.movieapp.data.remote

import android.content.Context
import com.android.volley.Request.Method
import com.android.volley.RequestQueue
import com.android.volley.VolleyError
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nim2401234.movieapp.BuildConfig
import com.nim2401234.movieapp.data.model.AdminSession
import com.nim2401234.movieapp.data.model.Announcement
import com.nim2401234.movieapp.data.model.ApiResponse
import com.nim2401234.movieapp.data.model.BasicResponse
import com.nim2401234.movieapp.data.model.IdRequest
import com.nim2401234.movieapp.data.model.Show
import com.nim2401234.movieapp.data.model.User
import org.json.JSONObject

object ApiClient {

    const val ADMIN_HEADER = "X-Admin-Token"
    private const val TVMAZE_BASE_URL = "https://api.tvmaze.com/"

    private lateinit var requestQueue: RequestQueue
    private val gson = Gson()

    fun init(context: Context) {
        if (!this::requestQueue.isInitialized) {
            requestQueue = Volley.newRequestQueue(context.applicationContext)
        }
    }

    fun cancelAll(tag: Any) {
        if (this::requestQueue.isInitialized) {
            requestQueue.cancelAll(tag)
        }
    }

    inline fun <reified T : Any> postJson(
        context: Context,
        url: String,
        body: Any,
        tag: Any? = null,
        headers: Map<String, String> = emptyMap(),
        onSuccess: (T) -> Unit,
        onError: (VolleyError) -> Unit
    ) {
        init(context)
        val request = object : JsonObjectRequest(
            Method.POST,
            url,
            JSONObject(gson.toJson(body)),
            { response ->
                try {
                    val type = object : TypeToken<T>() {}.type
                    val result = gson.fromJson(response.toString(), type)
                    if (result == null) onError(VolleyError("Respons JSON tidak valid: $url"))
                    else onSuccess(result)
                } catch (e: Exception) {
                    onError(VolleyError(e))
                }
            },
            { error -> onError(error) }
        ) {
            override fun getHeaders(): Map<String, String> {
                val map = mutableMapOf("Content-Type" to "application/json")
                headers.forEach { (k, v) -> map[k] = v }
                return map
            }
        }
        tag?.let { request.tag = it }
        requestQueue.add(request)
    }

    inline fun <reified T : Any> getJson(
        context: Context,
        url: String,
        tag: Any? = null,
        headers: Map<String, String> = emptyMap(),
        onSuccess: (T) -> Unit,
        onError: (VolleyError) -> Unit
    ) {
        init(context)
        val request = object : JsonObjectRequest(
            Method.GET,
            url,
            null,
            { response ->
                try {
                    val type = object : TypeToken<T>() {}.type
                    val result = gson.fromJson(response.toString(), type)
                    if (result == null) onError(VolleyError("Respons JSON tidak valid: $url"))
                    else onSuccess(result)
                } catch (e: Exception) {
                    onError(VolleyError(e))
                }
            },
            { error -> onError(error) }
        ) {
            override fun getHeaders(): Map<String, String> {
                val map = mutableMapOf("Accept" to "application/json")
                headers.forEach { (k, v) -> map[k] = v }
                return map
            }
        }
        tag?.let { request.tag = it }
        requestQueue.add(request)
    }

    inline fun <reified T : Any> getArrayJson(
        context: Context,
        url: String,
        tag: Any? = null,
        onSuccess: (List<T>) -> Unit,
        onError: (VolleyError) -> Unit
    ) {
        init(context)
        val request = object : JsonArrayRequest(
            Method.GET,
            url,
            null,
            { response ->
                try {
                    val type = object : TypeToken<List<T>>() {}.type
                    val result = gson.fromJson(response.toString(), type)
                    if (result == null) onError(VolleyError("Respons JSON Array tidak valid: $url"))
                    else onSuccess(result)
                } catch (e: Exception) {
                    onError(VolleyError(e))
                }
            },
            { error -> onError(error) }
        ) {
            override fun getHeaders(): Map<String, String> {
                val map = mutableMapOf("Accept" to "application/json")
                return map
            }
        }
        tag?.let { request.tag = it }
        requestQueue.add(request)
    }

    fun login(
        context: Context,
        username: String,
        password: String,
        tag: Any? = null,
        onSuccess: (ApiResponse<User>) -> Unit,
        onError: (VolleyError) -> Unit
    ) {
        postJson<ApiResponse<User>>(
            context,
            "${BuildConfig.BASE_URL}login.php",
            mapOf("username" to username, "password" to password),
            tag,
            onSuccess = onSuccess,
            onError = onError
        )
    }

    fun register(
        context: Context,
        fullName: String,
        username: String,
        password: String,
        tag: Any? = null,
        onSuccess: (ApiResponse<User>) -> Unit,
        onError: (VolleyError) -> Unit
    ) {
        postJson<ApiResponse<User>>(
            context,
            "${BuildConfig.BASE_URL}register.php",
            mapOf("full_name" to fullName, "username" to username, "password" to password),
            tag,
            onSuccess = onSuccess,
            onError = onError
        )
    }

    fun adminLogin(
        context: Context,
        username: String,
        password: String,
        tag: Any? = null,
        onSuccess: (ApiResponse<AdminSession>) -> Unit,
        onError: (VolleyError) -> Unit
    ) {
        postJson<ApiResponse<AdminSession>>(
            context,
            "${BuildConfig.BASE_URL}admin_login.php",
            mapOf("username" to username, "password" to password),
            tag,
            onSuccess = onSuccess,
            onError = onError
        )
    }

    fun announcements(
        context: Context,
        tag: Any? = null,
        onSuccess: (ApiResponse<List<Announcement>>) -> Unit,
        onError: (VolleyError) -> Unit
    ) {
        getJson<ApiResponse<List<Announcement>>>(
            context,
            "${BuildConfig.BASE_URL}announcements.php",
            tag,
            onSuccess = onSuccess,
            onError = onError
        )
    }

    fun users(
        context: Context,
        token: String,
        tag: Any? = null,
        onSuccess: (ApiResponse<List<User>>) -> Unit,
        onError: (VolleyError) -> Unit
    ) {
        getJson<ApiResponse<List<User>>>(
            context,
            "${BuildConfig.BASE_URL}users.php",
            tag,
            headers = mapOf(ADMIN_HEADER to token),
            onSuccess = onSuccess,
            onError = onError
        )
    }

    fun deleteUser(
        context: Context,
        token: String,
        id: Int,
        tag: Any? = null,
        onSuccess: (BasicResponse) -> Unit,
        onError: (VolleyError) -> Unit
    ) {
        postJson<BasicResponse>(
            context,
            "${BuildConfig.BASE_URL}user_delete.php",
            IdRequest(id),
            tag,
            headers = mapOf(ADMIN_HEADER to token),
            onSuccess = onSuccess,
            onError = onError
        )
    }

    fun createAnnouncement(
        context: Context,
        token: String,
        title: String,
        content: String,
        tag: Any? = null,
        onSuccess: (ApiResponse<Announcement>) -> Unit,
        onError: (VolleyError) -> Unit
    ) {
        postJson<ApiResponse<Announcement>>(
            context,
            "${BuildConfig.BASE_URL}announcement_create.php",
            mapOf("title" to title, "content" to content),
            tag,
            headers = mapOf(ADMIN_HEADER to token),
            onSuccess = onSuccess,
            onError = onError
        )
    }

    fun deleteAnnouncement(
        context: Context,
        token: String,
        id: Int,
        tag: Any? = null,
        onSuccess: (BasicResponse) -> Unit,
        onError: (VolleyError) -> Unit
    ) {
        postJson<BasicResponse>(
            context,
            "${BuildConfig.BASE_URL}announcement_delete.php",
            IdRequest(id),
            tag,
            headers = mapOf(ADMIN_HEADER to token),
            onSuccess = onSuccess,
            onError = onError
        )
    }

    fun tvMazeShows(
        context: Context,
        page: Int,
        tag: Any? = null,
        onSuccess: (List<Show>) -> Unit,
        onError: (VolleyError) -> Unit
    ) {
        getArrayJson<Show>(
            context,
            "$TVMAZE_BASE_URLshows?page=$page",
            tag,
            onSuccess,
            onError
        )
    }
}
