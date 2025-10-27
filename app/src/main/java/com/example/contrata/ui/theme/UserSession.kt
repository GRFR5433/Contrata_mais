package com.example.contrata.data

import android.content.Context
import android.content.SharedPreferences

class UserSession(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    @Synchronized
    fun saveUserId(id: Int) {
        prefs.edit().putInt("user_id", id).apply()
    }

    fun getUserId(): Int? {
        val id = prefs.getInt("user_id", -1)
        return if (id == -1) null else id
    }

    @Synchronized
    fun clearUserId() {
        prefs.edit().remove("user_id").apply()
    }
}
