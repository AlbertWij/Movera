package com.nim31230021nim31230018.movera.api

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nim31230021nim31230018.movera.model.Announcement
import com.nim31230021nim31230018.movera.model.Admin
import com.nim31230021nim31230018.movera.model.User

object FirebaseRepository {

    private val gson = Gson()

    fun getUsers(): Map<String, User> = FirebaseClient.safe("users") {
        val raw = FirebaseClient.get(Api.USERS)
        if (raw.isBlank() || raw == "null") emptyMap()
        else {
            val type = object : TypeToken<Map<String, User>>() {}.type
            gson.fromJson<Map<String, User>>(raw, type) ?: emptyMap()
        }
    }

    fun usernameExists(username: String): Boolean =
        FirebaseClient.safe("cek username") {
            val raw = FirebaseClient.get("$Api.USERS/$username")
            raw.isNotBlank() && raw != "null"
        }

    fun registerUser(user: User) {
        FirebaseClient.safe("registrasi") {
            FirebaseClient.put("$Api.USERS/${user.username}", gson.toJson(user))
        }
    }

    fun deleteUser(username: String) {
        FirebaseClient.safe("hapus user") {
            FirebaseClient.delete("$Api.USERS/$username")
        }
    }

    fun loginUser(username: String, password: String): User {
        val users = getUsers()
        val u = users[username]
            ?: throw FirebaseException(message = "Username tidak terdaftar di database")
        if (u.password != password)
            throw FirebaseException(message = "Password salah, silakan coba lagi")
        return u
    }

    fun getAdmins(): Map<String, Admin> = FirebaseClient.safe("admins") {
        val raw = FirebaseClient.get(Api.ADMINS)
        if (raw.isBlank() || raw == "null") emptyMap()
        else {
            val type = object : TypeToken<Map<String, Admin>>() {}.type
            gson.fromJson<Map<String, Admin>>(raw, type) ?: emptyMap()
        }
    }

    fun loginAdmin(username: String, password: String): Admin {
        val admins = getAdmins()
        val a = admins[username]
            ?: throw FirebaseException(message = "Username admin tidak terdaftar di database")
        if (a.password != password)
            throw FirebaseException(message = "Password admin salah")
        return a
    }

    fun getAnnouncements(): List<Announcement> = FirebaseClient.safe("announcements") {
        val raw = FirebaseClient.get(Api.ANNOUNCEMENTS)
        if (raw.isBlank() || raw == "null") emptyList()
        else {
            val type = object : TypeToken<Map<String, Announcement>>() {}.type
            val map = gson.fromJson<Map<String, Announcement>>(raw, type) ?: emptyMap()
            map.values.sortedByDescending { it.createdAt }
        }
    }

    fun createAnnouncement(announcement: Announcement) {
        FirebaseClient.safe("tambah pengumuman") {
            FirebaseClient.put("$Api.ANNOUNCEMENTS/${announcement.id}", gson.toJson(announcement))
        }
    }

    fun deleteAnnouncement(id: String) {
        FirebaseClient.safe("hapus pengumuman") {
            FirebaseClient.delete("$Api.ANNOUNCEMENTS/$id")
        }
    }
}
