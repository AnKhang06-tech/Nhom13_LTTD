package com.example.baitapcuoiky.data.repository

import androidx.lifecycle.LiveData
import com.example.baitapcuoiky.data.local.dao.MealLogDao
import com.example.baitapcuoiky.data.local.entity.MealLogEntity

class MealLogRepository(private val mealLogDao: MealLogDao) {

    val allLogs: LiveData<List<MealLogEntity>> = mealLogDao.getAllLogs()

    suspend fun insertLog(log: MealLogEntity) {
        mealLogDao.insertLog(log)
    }

    suspend fun deleteLog(log: MealLogEntity) {
        mealLogDao.deleteLog(log)
    }
}
