package com.financia.mobile.data.model

import com.financia.mobile.data.local.entity.UserEntity
import com.financia.mobile.data.local.entity.TransactionEntity

data class User(val id: String, val email: String, val nombre: String)

// ✅ ACTUALIZADO: Agregamos 'descripcion'
data class Transaction(
    val id: String,
    val categoria: String,
    val monto: Float,
    val descripcion: String, // Campo nuevo
    val fecha: String,
    val userId: String = ""
)

fun User.toEntity() = UserEntity(id, email, nombre)
fun UserEntity.toModel() = User(id, email, nombre)

// ✅ ACTUALIZADO: Mapeo correcto
fun Transaction.toEntity(userId: String) = TransactionEntity(id, categoria, monto, descripcion, fecha, userId)
fun TransactionEntity.toModel() = Transaction(id, categoria, monto, descripcion, fecha, userId)

sealed class Resource<out T> {
    object Loading : Resource<Nothing>()
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
}
