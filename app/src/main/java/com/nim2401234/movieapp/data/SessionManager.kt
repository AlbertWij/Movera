package com.nim2401234.movieapp.data

import android.content.Context
import com.nim2401234.movieapp.data.model.AdminSession
import com.nim2401234.movieapp.data.model.User

class SessionManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveUser(user: User) {
        prefs.edit()
            .putInt(KEY_USER_ID, user.id)
            .putString(KEY_USER_FULL_NAME, user.fullName)
            .putString(KEY_USER_USERNAME, user.username)
            .apply()
    }

    val isUserLoggedIn: Boolean get() = prefs.getInt(KEY_USER_ID, -1) != -1
    val userFullName: String get() = prefs.getString(KEY_USER_FULL_NAME, "").orEmpty()

    fun clearUser() {
        prefs.edit()
            .remove(KEY_USER_ID)
            .remove(KEY_USER_FULL_NAME)
            .remove(KEY_USER_USERNAME)
            .apply()
    }

    fun saveAdmin(admin: AdminSession) {
        prefs.edit()
            .putString(KEY_ADMIN_TOKEN, admin.token)
            .putString(KEY_ADMIN_USERNAME, admin.username)
            .apply()
    }

    val adminToken: String? get() = prefs.getString(KEY_ADMIN_TOKEN, null)
    val adminUsername: String get() = prefs.getString(KEY_ADMIN_USERNAME, "admin").orEmpty()
    val isAdminLoggedIn: Boolean get() = !adminToken.isNullOrBlank()

    fun clearAdmin() {
        prefs.edit().remove(KEY_ADMIN_TOKEN).remove(KEY_ADMIN_USERNAME).apply()
    }

    companion object {
        private const val PREF_NAME = "movieapp_session"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_FULL_NAME = "user_full_name"
        private const val KEY_USER_USERNAME = "user_username"
        private const val KEY_ADMIN_TOKEN = "admin_token"
        private const val KEY_ADMIN_USERNAME = "admin_username"
    }
}
