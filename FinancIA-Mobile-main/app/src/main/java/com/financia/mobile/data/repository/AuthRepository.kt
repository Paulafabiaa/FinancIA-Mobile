package com.financia.mobile.data.repository

import com.financia.mobile.data.local.dao.UserDao
import com.financia.mobile.data.local.entity.UserEntity
import com.financia.mobile.data.preferences.SessionManager
import com.financia.mobile.data.model.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) {

    fun registerUser(email: String, password: String): Flow<Resource<String>> = flow {
        try {
            emit(Resource.Loading)

            val user = UserEntity(
                id = System.currentTimeMillis().toString(),
                email = email,
                password = password,
                nombre = email.substringBefore("@")
            )

            userDao.insertUser(user)
            println("DEBUG - AuthRepository.registerUser: ÉXITO userId=${user.id}")

            emit(Resource.Success(user.id))

        } catch (e: Exception) {
            println("DEBUG - AuthRepository.registerUser ERROR: ${e.message}")
            emit(Resource.Error(e.message ?: "Error al registrar"))
        }
    }

    fun loginUser(email: String, password: String): Flow<Resource<String>> = flow {
        try {
            emit(Resource.Loading)

            val user = userDao.getUserByEmailAndPassword(email, password)

            if (user != null) {
                println("DEBUG - AuthRepository.loginUser: ÉXITO userId=${user.id}")
                emit(Resource.Success(user.id))
            } else {
                println("DEBUG - AuthRepository.loginUser: Credenciales INCORRECTAS")
                emit(Resource.Error("Credenciales inválidas"))
            }

        } catch (e: Exception) {
            println("DEBUG - AuthRepository.loginUser ERROR: ${e.message}")
            emit(Resource.Error(e.message ?: "Error al iniciar sesión"))
        }
    }

    fun getCurrentUserId(): String? {
        return sessionManager.getUserId()
    }

    fun isLoggedIn(): Boolean {
        return sessionManager.isLoggedIn()
    }

    fun logout() {
        sessionManager.clearSession()
    }
}
