package com.financia.mobile.util

import android.util.Patterns

object ValidationUtil {
    fun validateEmail(email: String) =
        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches())
            "❌ Email inválido"
        else
            null

    fun validatePassword(password: String) =
        if (password.length < 6)
            "❌ Mínimo 6 caracteres"
        else
            null
}
