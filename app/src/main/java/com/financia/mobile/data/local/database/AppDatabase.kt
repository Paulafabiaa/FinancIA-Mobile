package com.financia.mobile.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.financia.mobile.data.local.dao.UserDao
import com.financia.mobile.data.local.dao.TransactionDao
import com.financia.mobile.data.local.dao.GoalDao
import com.financia.mobile.data.local.dao.BancoDao
import com.financia.mobile.data.local.entity.UserEntity
import com.financia.mobile.data.local.entity.TransactionEntity
import com.financia.mobile.data.local.entity.GoalEntity
import com.financia.mobile.data.local.entity.BancoEntity

@Database(
    entities = [
        UserEntity::class,
        TransactionEntity::class,
        GoalEntity::class,
        BancoEntity::class
    ],

    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun transactionDao(): TransactionDao
    abstract fun goalDao(): GoalDao
    abstract fun bancoDao(): BancoDao
}
