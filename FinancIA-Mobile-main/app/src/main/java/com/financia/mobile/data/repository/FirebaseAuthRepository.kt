package com.financia.mobile.data.repository

import com.financia.mobile.data.model.Resource
import com.financia.mobile.data.preferences.SessionManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseAuthRepository @Inject constructor(
    val sessionManager: SessionManager,  // ← CAMBIAR: private val → val
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    fun registerUser(email: String, password: String): Flow<Resource<String>> = flow {
        try {
            emit(Resource.Loading)
            println("DEBUG - FirebaseAuthRepository.registerUser: Registrando $email")

            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: throw Exception("No se obtuvo UID")

            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(email.substringBefore("@"))
                .build()
            result.user?.updateProfile(profileUpdates)?.await()

            firestore.collection("users").document(userId).set(
                mapOf(
                    "email" to email,
                    "nombre" to email.substringBefore("@"),
                    "createdAt" to System.currentTimeMillis()
                )
            ).await()

            println("DEBUG - FirebaseAuthRepository.registerUser: ÉXITO userId=$userId")
            sessionManager.saveUserId(userId)
            emit(Resource.Success(userId))

        } catch (e: Exception) {
            println("DEBUG - FirebaseAuthRepository.registerUser ERROR: ${e.message}")
            emit(Resource.Error(e.message ?: "Error al registrar"))
        }
    }

    fun loginUser(email: String, password: String): Flow<Resource<String>> = flow {
        try {
            emit(Resource.Loading)
            println("DEBUG - FirebaseAuthRepository.loginUser: Loguendo $email")

            val result = auth.signInWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: throw Exception("No se obtuvo UID")

            println("DEBUG - FirebaseAuthRepository.loginUser: ÉXITO userId=$userId")
            sessionManager.saveUserId(userId)
            emit(Resource.Success(userId))

        } catch (e: Exception) {
            println("DEBUG - FirebaseAuthRepository.loginUser ERROR: ${e.message}")
            emit(Resource.Error(e.message ?: "Credenciales inválidas"))
        }
    }

    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    fun logout() {
        auth.signOut()
        sessionManager.clearSession()
    }
}
