package com.financia.mobile.data.repository

import com.financia.mobile.data.local.dao.UserDao
import com.financia.mobile.data.local.entity.UserEntity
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
    val sessionManager: SessionManager,
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val userDao: UserDao // ✅ Inyectado para guardar en BD local
) {

    fun registerUser(email: String, password: String): Flow<Resource<String>> = flow {
        try {
            emit(Resource.Loading)
            println("DEBUG - Registrando $email")

            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: throw Exception("No se obtuvo UID")
            val nombre = email.substringBefore("@")

            // 1. Actualizar perfil en Firebase Auth
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(nombre)
                .build()
            result.user?.updateProfile(profileUpdates)?.await()

            // 2. Guardar en Firestore (Nube)
            firestore.collection("users").document(userId).set(
                mapOf(
                    "email" to email,
                    "nombre" to nombre,
                    "createdAt" to System.currentTimeMillis()
                )
            ).await()

            // 3. ✅ GUARDAR EN BASE DE DATOS LOCAL (Room)
            val localUser = UserEntity(
                id = userId,
                email = email,
                nombre = nombre,
                password = password // Guardamos para consistencia local
            )
            userDao.insertUser(localUser)
            println("DEBUG - Usuario guardado en Room DB")

            sessionManager.saveUserId(userId)
            emit(Resource.Success(userId))

        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Error al registrar"))
        }
    }

    fun loginUser(email: String, password: String): Flow<Resource<String>> = flow {
        try {
            emit(Resource.Loading)
            println("DEBUG - Logueando $email")

            val result = auth.signInWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: throw Exception("No se obtuvo UID")

            // ✅ GUARDAR/ACTUALIZAR EN BASE DE DATOS LOCAL (Room)
            // Aunque venga de Firebase, aseguramos que exista en local para la Biometría
            val nombre = result.user?.displayName ?: email.substringBefore("@")
            val localUser = UserEntity(
                id = userId,
                email = email,
                nombre = nombre,
                password = password
            )
            userDao.insertUser(localUser)
            println("DEBUG - Usuario actualizado en Room DB")

            sessionManager.saveUserId(userId)
            emit(Resource.Success(userId))

        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Credenciales inválidas"))
        }
    }

    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    fun logout() {
        auth.signOut()
        sessionManager.clearSession()
    }
}
