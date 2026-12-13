package com.example.baitapcuoiky.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.baitapcuoiky.data.local.AppDatabase
import com.example.baitapcuoiky.data.local.entity.MealLogEntity
import com.example.baitapcuoiky.data.repository.MealLogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NutritionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MealLogRepository
    val allLogs: LiveData<List<MealLogEntity>>

    init {
        val db = AppDatabase.getInstance(application)
        repository = MealLogRepository(db.mealLogDao())
        allLogs = repository.allLogs
        viewModelScope.launch(Dispatchers.IO) {
            AppDatabase.ensureSeeded(application)
        }
    }

    fun insertLog(log: MealLogEntity) = viewModelScope.launch(Dispatchers.IO) {
        AppDatabase.ensureSeeded(getApplication())
        repository.insertLog(log)
    }

    fun deleteLog(log: MealLogEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteLog(log)
    }
}
