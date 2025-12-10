package com.financia.mobile.data.preferences

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences(
        "FinancIA_Session",
        Context.MODE_PRIVATE
    )

    fun saveUserId(userId: String) {
        if (userId.isNotEmpty() && userId != "null") {
            prefs.edit().putString("user_id", userId).apply()
            println("DEBUG - SessionManager.saveUserId: Guardado '$userId'")
        } else {
            println("DEBUG - SessionManager.saveUserId: userId VACÍO, no se guarda")
        }
    }

    fun getUserId(): String? {
        val userId = prefs.getString("user_id", null)
        println("DEBUG - SessionManager.getUserId: Recuperado '$userId'")
        return if (userId.isNullOrEmpty()) null else userId
    }

    fun clearSession() {
        prefs.edit().clear().apply()
        println("DEBUG - SessionManager.clearSession: Sesión limpiada")
    }

    fun isLoggedIn(): Boolean {
        val userId = getUserId()
        return !userId.isNullOrEmpty()
    }
}
