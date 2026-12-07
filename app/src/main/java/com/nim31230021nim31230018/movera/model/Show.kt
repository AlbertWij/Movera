package com.nim31230021nim31230018.movera.model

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
    fun releaseYear(): String? {
        val y = premiered?.take(4)
        return y?.takeIf { it.length == 4 && it.all { c -> c.isDigit() } }
    }

    fun ratingAverage(): Double? = rating?.average

    fun imageUrl(): String? = image?.medium

    data class Rating(val average: Double? = null)
    data class Image(val medium: String? = null, val original: String? = null)
}
