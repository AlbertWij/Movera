package com.nim31230021nim31230018.movera.model

/**
 * Model data admin. Akunting admin tidak memerlukan registrasi —
 * akun admin sudah tersimpan di database sejak awal (seed manual)
 * dan username + password-nya wajib dicantumkan di laporan.
 *
 * Simpan di Firebase Realtime Database:
 *  /admins/{username} = { username, nama, password, createdAt }
 */
data class Admin(
    val username: String,
    val nama: String,
    val password: String,
    val createdAt: Long = 0L
)
