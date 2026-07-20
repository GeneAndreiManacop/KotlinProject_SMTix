package com.ticketeasy.app.data.local

import android.content.Context
import android.content.SharedPreferences

/** Manages lightweight persistent settings. */
class PreferenceManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("ticketeasy_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_CURRENT_USER_ID = "current_user_id"
        private const val KEY_DARK_MODE = "dark_mode"
    }

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_LOGGED_IN, value).apply()

    var currentUserId: Long
        get() = prefs.getLong(KEY_CURRENT_USER_ID, -1L)
        set(value) = prefs.edit().putLong(KEY_CURRENT_USER_ID, value).apply()

    var isDarkMode: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()

    fun saveSession(userId: Long) {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putLong(KEY_CURRENT_USER_ID, userId)
            .apply() // Saves login session.
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_IS_LOGGED_IN)
            .remove(KEY_CURRENT_USER_ID)
            .apply() // Clears user session.
    }
}
