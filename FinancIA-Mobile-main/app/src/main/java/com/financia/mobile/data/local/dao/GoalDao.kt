package com.financia.mobile.data.local.dao

import androidx.room.*
import com.financia.mobile.data.local.entity.GoalEntity

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals WHERE userId=:userId AND month=:month AND year=:year LIMIT 1")
    suspend fun getGoal(userId: String, month: Int, year: Int): GoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity)

    @Update
    suspend fun updateGoal(goal: GoalEntity)
}
