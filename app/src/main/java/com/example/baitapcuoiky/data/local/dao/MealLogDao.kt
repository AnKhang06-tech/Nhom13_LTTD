package com.example.baitapcuoiky.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.baitapcuoiky.data.local.entity.MealLogEntity

@Dao
interface MealLogDao {
    @Query("SELECT * FROM meal_logs ORDER BY createdAt DESC")
    fun getAllLogs(): LiveData<List<MealLogEntity>>

    @Query("SELECT COUNT(*) FROM meal_logs")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: MealLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<MealLogEntity>)

    @Delete
    suspend fun deleteLog(log: MealLogEntity)
}
