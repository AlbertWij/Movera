package com.nim31230021nim31230018.movera.model

/**
 * Model data pengumuman/berita yang dibuat admin.
 * Tanggal tersimpan otomatis saat pembuatan (timestamp milidetik).
 *
 * Simpan di Firebase Realtime Database:
 *  /announcements/{pushId} = { id, judul, isi, date, createdAt }
 */
data class Announcement(
    val id: String,
    val judul: String,
    val isi: String,
    val date: String,
    val createdAt: Long
)
