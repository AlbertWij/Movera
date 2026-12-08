package com.nim2401234.movieapp.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val code: String? = null,
    val field: String? = null,
    val data: T? = null
)

data class BasicResponse(
    val success: Boolean,
    val message: String,
    val code: String? = null
)

data class User(
    val id: Int,
    @SerializedName("full_name") val fullName: String,
    val username: String,
    @SerializedName("created_at") val createdAt: String? = null
)

data class AdminSession(
    val id: Int,
    @SerializedName("full_name") val fullName: String?,
    val username: String,
    val token: String
)

data class Announcement(
    val id: Int,
    val title: String,
    val content: String,
    @SerializedName("created_at") val createdAt: String?
)

data class LoginRequest(val username: String, val password: String)

data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    val username: String,
    val password: String
)

data class AnnouncementRequest(val title: String, val content: String)

data class IdRequest(val id: Int)

data class Show(
    val id: Int,
    val name: String?,
    val premiered: String?,
    val language: String?,
    val genres: List<String>?,
    val rating: ShowRating?,
    val image: ShowImage?,
    val summary: String?
) {
    val year: String? get() = premiered?.take(4)

    val ratingText: String
        get() = rating?.average?.let { String.format(java.util.Locale.US, "%.1f", it) } ?: "N/A"
}

data class ShowRating(val average: Double?)

data class ShowImage(val medium: String?, val original: String?)
