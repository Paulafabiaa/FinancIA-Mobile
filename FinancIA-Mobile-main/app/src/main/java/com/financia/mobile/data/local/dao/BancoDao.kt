package com.financia.mobile.data.local.dao

import androidx.room.*
import com.financia.mobile.data.local.entity.BancoEntity

@Dao
interface BancoDao {
    @Query("SELECT * FROM banco_data LIMIT 1")
    suspend fun getBancoData(): BancoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBancoData(banco: BancoEntity)

    @Update
    suspend fun updateBancoData(banco: BancoEntity)
}
