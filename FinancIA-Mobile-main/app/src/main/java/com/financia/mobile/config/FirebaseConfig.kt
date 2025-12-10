package com.financia.mobile.config

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseConfig {

    fun initialize(context: Context) {
        val options = FirebaseOptions.Builder()
            .setProjectId("financia-d9244")
            .setApplicationId("1:671012158829:android:c553f73582c4627d0c2e64")
            .setApiKey("AIzaSyChjCqz1U28VicmeE1MmVJ4JbYYaYXRKXQ")
            .setDatabaseUrl("https://financia-d9244.firebaseio.com")
            .setStorageBucket("financia-d9244.firebasestorage.app")
            .build()

        try {
            FirebaseApp.initializeApp(context, options)
            println("✅ Firebase inicializado correctamente")
        } catch (e: Exception) {
            println("❌ Firebase error: ${e.message}")
        }
    }
}
