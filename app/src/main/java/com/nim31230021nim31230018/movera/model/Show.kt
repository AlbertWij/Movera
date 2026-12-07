package com.nim31230021nim31230018.movera.model

/**
 * Model data serial TV/film dari TVMaze API (https://api.tvmaze.com).
 *
 * Field hanya yang dibutuhkan aplikasi; sisanya diabaikan saat parsing
 * JSON (Gson mengabaikan properti yang tidak dikenal).
 *
 * Contoh JSON satu item dari API:
 * {
 *   "id": 1,
 *   "name": "Under the Dome",
 *   "premiered": "2013-06-24",
 *   "ended": "2015-09-10",
 *   "rating": { "average": 6.6 },
 *   "image": { "medium": "https://..." , "original": "https://..." }
 * }
 */
data class Show(
    val id: Int = 0,
    val name: String = "",
    val premiered: String? = null,
    val ended: String? = null,
    val rating: Rating? = null,
    val image: Image? = null,
    val status: String? = null,
    val genres: List<String>? = null
) {
    /** Tahun rilis (dari tanggal premiere, contoh: "2013-06-24" -> "2013"). */
    fun releaseYear(): String? {
        val y = premiered?.take(4)
        return y?.takeIf { it.length == 4 && it.all { c -> c.isDigit() } }
    }

    /** Nilai rating rata-rata (contoh: 6.6) atau null jika belum ada rating. */
    fun ratingAverage(): Double? = rating?.average

    /** URL poster (medium) atau null. */
    fun imageUrl(): String? = image?.medium

    data class Rating(val average: Double? = null)
    data class Image(val medium: String? = null, val original: String? = null)
}
