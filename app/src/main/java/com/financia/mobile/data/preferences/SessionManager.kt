package com.financia.mobile.data.preferences

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SessionManager(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "FinancIA_Secure_Session",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveUserId(userId: String) {
        if (userId.isNotEmpty() && userId != "null") {
            prefs.edit().putString("user_id", userId).apply()
        }
    }

    fun getUserId(): String? = prefs.getString("user_id", null)?.takeIf { it.isNotEmpty() }

    // Biometría
    fun saveCredentials(email: String, pass: String) {
        prefs.edit()
            .putString("saved_email", email)
            .putString("saved_pass", pass)
            .putBoolean("biometric_enabled", true)
            .apply()
    }

    fun getSavedCredentials(): Pair<String, String>? {
        val email = prefs.getString("saved_email", null)
        val pass = prefs.getString("saved_pass", null)
        return if (email != null && pass != null) Pair(email, pass) else null
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("biometric_enabled", enabled).apply()
    }

    fun isBiometricEnabled(): Boolean = prefs.getBoolean("biometric_enabled", false)

    // Onboarding
    fun saveOnboardingCompleted() {
        prefs.edit().putBoolean("onboarding_completed", true).apply()
    }

    fun isOnboardingCompleted(): Boolean = prefs.getBoolean("onboarding_completed", false)

    // ✅ NUEVO: Control de Tema (Modo Oscuro)
    fun setDarkMode(isDark: Boolean) {
        prefs.edit().putBoolean("dark_mode", isDark).apply()
    }

    fun isDarkMode(): Boolean = prefs.getBoolean("dark_mode", false)

    fun clearSession() {
        prefs.edit().remove("user_id").apply()
    }

    fun isLoggedIn(): Boolean = !getUserId().isNullOrEmpty()
}
