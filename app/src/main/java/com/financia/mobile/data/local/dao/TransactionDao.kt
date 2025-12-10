package com.financia.mobile.data.local.dao

import androidx.room.*
import com.financia.mobile.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY fecha DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    // ✅ IMPORTANTE: Función para eliminar por ID
    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: String)
}
