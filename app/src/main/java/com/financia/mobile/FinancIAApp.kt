package com.financia.mobile

import android.app.Application
import com.financia.mobile.config.FirebaseConfig
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class FinancIAApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // ✅ Inicializar Firebase
        FirebaseConfig.initialize(this)
        println("✅ FinancIAApp inicializado")
    }
}
