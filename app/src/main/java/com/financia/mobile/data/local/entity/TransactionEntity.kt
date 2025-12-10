package com.financia.mobile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val categoria: String,
    val monto: Float,
    val descripcion: String,
    val fecha: String,
    val userId: String = ""
)
