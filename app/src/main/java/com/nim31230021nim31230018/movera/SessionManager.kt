package com.nim31230021nim31230018.movera

import android.content.Context

object SessionManager {

    private const val PREFS = "movera_session"
    private const val KEY_USER = "user"
    private const val KEY_ADMIN = "admin"

    fun saveUser(ctx: Context, nama: String, username: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .putBoolean(KEY_USER, true)
            .putString("nama", nama)
            .putString("username", username)
            .apply()
    }

    fun saveAdmin(ctx: Context, nama: String, username: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .putBoolean(KEY_ADMIN, true)
            .putString("nama", nama)
            .putString("username", username)
            .apply()
    }

    fun clear(ctx: Context) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }

    fun isUser(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_USER, false)

    fun isAdmin(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ADMIN, false)

    fun userName(ctx: Context): String? =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("nama", null)

    fun userUsername(ctx: Context): String? =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("username", null)

    fun requireUser(ctx: Context): Boolean = isUser(ctx)
}
