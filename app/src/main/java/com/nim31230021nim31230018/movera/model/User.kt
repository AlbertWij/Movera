package com.nim31230021nim31230018.movera.model

/**
 * Model data pengguna terdaftar (role pengguna / user).
 *
 * Simpan di Firebase Realtime Database:
 *  /users/{username} = { username, nama, password, createdAt }
 */
data class User(
    val username: String,
    val nama: String,
    val password: String,
    val createdAt: Long = 0L
)
