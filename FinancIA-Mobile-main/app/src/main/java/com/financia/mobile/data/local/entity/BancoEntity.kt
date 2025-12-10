package com.financia.mobile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "banco_data")
data class BancoEntity(
    @PrimaryKey val id: Int = 1,
    val ufValue: Float,
    val ipcValue: Float,
    val lastUpdated: String
)
