package com.nim31230021nim31230018.movera.api

import com.nim31230021nim31230018.movera.model.Show
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit service untuk TVMaze public API (tanpa API key).
 *
 * Dokumentasi: https://www.tvmaze.com/documentation
 * Endpoint /shows mengembalikan array JSON serial TV.
 * Setiap halaman memuat 250 item (page 0..N).
 */
interface TvmazeApi {

    /**
     * Ambil daftar serial dari halaman tertentu.
     * @param page nomor halaman mulai dari 0
     */
    @GET("/shows")
    suspend fun getShows(@Query("page") page: Int = 0): List<Show>
}
