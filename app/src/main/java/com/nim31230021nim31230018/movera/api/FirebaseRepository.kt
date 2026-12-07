package com.nim31230021nim31230018.movera.api

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nim31230021nim31230018.movera.model.Announcement
import com.nim31230021nim31230018.movera.model.Admin
import com.nim31230021nim31230018.movera.model.User

/**
 * Data layer untuk Firebase Realtime Database via REST API
 * (berbasis Volley, bukan OkHttp).
 *
 * Struktur database (dijelaskan juga di laporan):
 *
 *   /users/{username}
 *      username : String
 *      nama     : String
 *      password : String
 *      createdAt: Long
 *
 *   /admins/{username}
 *      username : String
 *      nama     : String
 *      password : String
 *      createdAt: Long
 *
 *   /announcements/{pushId}
 *      id       : String
 *      judul    : String
 *      isi      : String
 *      date     : String
 *      createdAt: Long
 *
 * Semua operasi dibungkus [FirebaseClient.safe] sehingga pesan
 * error yang kembali selalu ramah (mis. "Gagal koneksi ke server…").
 */
object FirebaseRepository {

    private val gson = Gson()

    // =========================== USERS ===========================

    /** Daftar semua pengguna terdaftar. */
    fun getUsers(): Map<String, User> = FirebaseClient.safe("users") {
        val raw = FirebaseClient.get(Api.USERS)
        if (raw.isBlank() || raw == "null") emptyMap()
        else {
            val type = object : TypeToken<Map<String, User>>() {}.type
            gson.fromJson<Map<String, User>>(raw, type) ?: emptyMap()
        }
    }

    /** Cek apakah username sudah dipakai. */
    fun usernameExists(username: String): Boolean =
        FirebaseClient.safe("cek username") {
            val raw = FirebaseClient.get("$Api.USERS/$username")
            raw.isNotBlank() && raw != "null"
        }

    /** Registrasi pengguna baru. */
    fun registerUser(user: User) {
        FirebaseClient.safe("registrasi") {
            FirebaseClient.put("$Api.USERS/${user.username}", gson.toJson(user))
        }
    }

    /** Hapus akun pengguna (admin only). */
    fun deleteUser(username: String) {
        FirebaseClient.safe("hapus user") {
            FirebaseClient.delete("$Api.USERS/$username")
        }
    }

    /** Login pengguna: verifikasi username terdaftar + password cocok. */
    fun loginUser(username: String, password: String): User {
        val users = getUsers()
        val u = users[username]
            ?: throw FirebaseException(message = "Username tidak terdaftar di database")
        if (u.password != password)
            throw FirebaseException(message = "Password salah, silakan coba lagi")
        return u
    }

    // =========================== ADMINS ===========================

    /** Daftar semua admin (umumnya hanya 1). */
    fun getAdmins(): Map<String, Admin> = FirebaseClient.safe("admins") {
        val raw = FirebaseClient.get(Api.ADMINS)
        if (raw.isBlank() || raw == "null") emptyMap()
        else {
            val type = object : TypeToken<Map<String, Admin>>() {}.type
            gson.fromJson<Map<String, Admin>>(raw, type) ?: emptyMap()
        }
    }

    /** Login admin: verifikasi username & password sudah disimpan sejak awal. */
    fun loginAdmin(username: String, password: String): Admin {
        val admins = getAdmins()
        val a = admins[username]
            ?: throw FirebaseException(message = "Username admin tidak terdaftar di database")
        if (a.password != password)
            throw FirebaseException(message = "Password admin salah")
        return a
    }

    // ====================== ANNOUNCEMENTS ======================

    /** Daftar semua pengumuman, urut dari yang terbaru (createdAt DESC). */
    fun getAnnouncements(): List<Announcement> = FirebaseClient.safe("announcements") {
        val raw = FirebaseClient.get(Api.ANNOUNCEMENTS)
        if (raw.isBlank() || raw == "null") emptyList()
        else {
            val type = object : TypeToken<Map<String, Announcement>>() {}.type
            val map = gson.fromJson<Map<String, Announcement>>(raw, type) ?: emptyMap()
            map.values.sortedByDescending { it.createdAt }
        }
    }

    /** Buat pengumuman baru (key pushId digenerate server). */
    fun createAnnouncement(announcement: Announcement) {
        FirebaseClient.safe("tambah pengumuman") {
            FirebaseClient.put("$Api.ANNOUNCEMENTS/${announcement.id}", gson.toJson(announcement))
        }
    }

    /** Hapus satu pengumuman. */
    fun deleteAnnouncement(id: String) {
        FirebaseClient.safe("hapus pengumuman") {
            FirebaseClient.delete("$Api.ANNOUNCEMENTS/$id")
        }
    }
}