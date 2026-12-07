package com.nim31230021nim31230018.movera.api

import com.nim31230021nim31230018.movera.model.Show
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Client HTTP untuk TVMaze public API.
 *
 * Dibangun di atas Retrofit + OkHttp + Gson.
 * TVMaze tidak memerlukan API key.
 *
 * Cara mengambil 100 item dari endpoint yang dibatasi 250/halaman:
 * cukup fetch page 0 (250 item) lalu ambil 100 pertama.
 * Jika kebutuhan lebih besar, loop beberapa halaman:
 * ```
 * val all = mutableListOf<Show>()
 * var page = 0
 * while (all.size < target && page < MAX_PAGES) {
 *     all += TvmazeClient.fetchPage(page)
 *     page++
 * }
 * all.take(target)
 * ```
 */
object TvmazeClient {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api: TvmazeApi = retrofit.create(TvmazeApi::class.java)

    /** Ambil satu halaman (250 item) dari /shows. */
    suspend fun fetchPage(page: Int = 0): List<Show> = api.getShows(page)

    /**
     * Ambil [count] serial pertama dari API (default 100).
     * Jika API membatasi jumlah data per halaman, ambil beberapa
     * halaman hingga mencapai [count].
     */
    suspend fun fetchShows(count: Int = Api.LIST_SIZE): List<Show> {
        val result = mutableListOf<Show>()
        var page = 0
        while (result.size < count && page <= 4) {
            result += fetchPage(page)
            page++
        }
        return result.take(count)
    }
}
