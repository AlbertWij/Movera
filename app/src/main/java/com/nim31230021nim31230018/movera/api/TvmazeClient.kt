package com.nim31230021nim31230018.movera.api

import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.nim31230021nim31230018.movera.model.Show
import org.json.JSONArray
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

object TvmazeClient {

    private const val BASE = "https://api.tvmaze.com/shows"
    private const val MAX_PAGE = 4

    @Throws(java.io.IOException::class)
    fun fetchPageSync(page: Int = 0): List<Show> {
        val latch = CountDownLatch(1)
        var parsed: List<Show>? = null
        var errorMessage: String? = null

        val req = StringRequest(
            Request.Method.GET,
            "$BASE?page=$page",
            { raw ->
                try {
                    parsed = parseShows(raw)
                } catch (e: Exception) {
                    errorMessage = "Gagal parse JSON: ${e.message}"
                }
                latch.countDown()
            },
            { volErr ->
                errorMessage = volErr?.message ?: "Volley request error"
                latch.countDown()
            }
        ).apply {
            retryPolicy = DefaultRetryPolicy(30_000, 0, 1f)
        }
        Network.queue.add(req)

        val ok = latch.await(35, TimeUnit.SECONDS)
        if (!ok) throw java.io.IOException("TVMaze API timeout (35 detik)")
        if (errorMessage != null) throw java.io.IOException(errorMessage!!)
        return parsed ?: throw java.io.IOException("TVMaze: respons kosong")
    }

    @Throws(java.io.IOException::class)
    fun fetchShowsSync(count: Int = Api.LIST_SIZE): List<Show> {
        val result = mutableListOf<Show>()
        var page = 0
        while (result.size < count && page <= MAX_PAGE) {
            val batch = try {
                fetchPageSync(page)
            } catch (e: Exception) {
                if (page == 0) throw e else break
            }
            result += batch
            page++
            if (batch.isEmpty()) break
        }
        return result.take(count)
    }

    private fun parseShows(raw: String): List<Show> {
        val arr = JSONArray(raw)
        val out = ArrayList<Show>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(
                Show(
                    id = o.optInt("id", 0),
                    name = o.optString("name"),
                    premiered = o.optString("premiered").takeIf { it.isNotEmpty() },
                    ended = o.optString("ended").takeIf { it.isNotEmpty() },
                    rating = if (o.has("rating") && o.optJSONObject("rating") != null) {
                        val r = o.getJSONObject("rating")
                        val avg = r.optDouble("average", Double.NaN)
                        Show.Rating(if (avg.isNaN()) null else avg)
                    } else null,
                    image = if (o.has("image") && o.optJSONObject("image") != null) {
                        val img = o.getJSONObject("image")
                        Show.Image(
                            medium = img.optString("medium").takeIf { it.isNotEmpty() },
                            original = img.optString("original").takeIf { it.isNotEmpty() }
                        )
                    } else null,
                    status = o.optString("status").takeIf { it.isNotEmpty() },
                    genres = parseGenres(o.optJSONArray("genres"))
                )
            )
        }
        return out
    }

    private fun parseGenres(json: JSONArray?): List<String>? {
        if (json == null) return null
        val out = ArrayList<String>(json.length())
        for (i in 0 until json.length()) out.add(json.getString(i))
        return out
    }
}
