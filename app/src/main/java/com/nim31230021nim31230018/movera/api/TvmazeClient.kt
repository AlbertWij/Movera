package com.nim31230021nim31230018.movera.api

import android.app.Application
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.nim31230021nim31230018.movera.model.Show
import org.json.JSONArray
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Client HTTP untuk TVMaze public API (tanpa API key) berbasis
 * **Volley** (bukan Retrofit).
 *
 * Cara mengambil 100 item dari endpoint yang dibatasi 250/halaman:
 * cukup fetch page 0 (250 item) lalu ambil 100 pertama.
 * Jika kebutuhan lebih besar, loop beberapa halaman:
 * ```
 * val all = mutableListOf<Show>()
 * var page = 0
 * while (all.size < target && page < MAX_PAGES) {
 *     all += TvmazeClient.fetchPageSync(page)
 *     page++
 * }
 * all.take(target)
 * ```
 *
 * Catatan: fungsi `fetchPageSync` / `fetchShowsSync` bersifat
 * **blok** (menggunakan `CountDownLatch`) sehingga harus dipanggil
 * dari coroutine `Dispatchers.IO` atau worker thread.
 * Jangan panggil dari main thread (akan deadlock).
 */
object TvmazeClient {

    private const val BASE = "https://api.tvmaze.com/shows"
    private const val MAX_PAGE = 4

    /** [RequestQueue] yang diinisialisasi oleh [MoveraApp]. */
    lateinit var queue: RequestQueue
        private set

    /** Dipanggil dari [MoveraApp]. */
    fun init(app: Application) {
        queue = Volley.newRequestQueue(app)
    }

    /**
     * Ambil satu halaman (250 item) dari /shows?page=N.
     * @return list [Show]
     * @throws java.io.IOException jika koneksi gagal / timeout / parse error
     */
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
        queue.add(req)

        val ok = latch.await(35, TimeUnit.SECONDS)
        if (!ok) throw java.io.IOException("TVMaze API timeout (35 detik)")
        if (errorMessage != null) throw java.io.IOException(errorMessage!!)
        @Suppress("UNCHECKED_CAST")
        return (parsed ?: throw java.io.IOException("TVMaze: respons kosong")).toList()
    }

    /**
     * Ambil [count] serial pertama dari API (default 100).
     * Jika API membatasi jumlah data per halaman, ambil beberapa
     * halaman hingga mencapai [count].
     */
    @Throws(java.io.IOException::class)
    fun fetchShowsSync(count: Int = Api.LIST_SIZE): List<Show> {
        val result = mutableListOf<Show>()
        var page = 0
        while (result.size < count && page <= MAX_PAGE) {
            val batch = try {
                fetchPageSync(page)
            } catch (e: Exception) {
                // Jika halaman pertama gagal, propagasikan;
                // jika halaman lanjutan gagal, tetap kembalikan hasil sejauh ini
                if (page == 0) throw e else break
            }
            result += batch
            page++
            if (batch.isEmpty()) break
        }
        return result.take(count)
    }

    /** Parse array JSON TVMaze menjadi List<Show>. */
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
