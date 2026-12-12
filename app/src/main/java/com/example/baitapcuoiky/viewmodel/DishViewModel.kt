package com.example.baitapcuoiky.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.baitapcuoiky.data.local.AppDatabase
import com.example.baitapcuoiky.data.local.entity.DishEntity
import com.example.baitapcuoiky.data.repository.DishRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DishViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DishRepository
    val allDishes: LiveData<List<DishEntity>>

    init {
        val db = AppDatabase.getInstance(application)
        repository = DishRepository(db.dishDao())
        allDishes = repository.allDishes
        viewModelScope.launch(Dispatchers.IO) {
            AppDatabase.ensureSeeded(application)
        }
    }

    fun getDishById(id: String): LiveData<DishEntity?> {
        return repository.getDishById(id)
    }

    fun getDishesByGoal(goal: String): LiveData<List<DishEntity>> {
        return repository.getDishesByGoal(goal)
    }

    fun insertDish(dish: DishEntity) = viewModelScope.launch(Dispatchers.IO) {
        AppDatabase.ensureSeeded(getApplication())
        repository.insertDish(dish)
    }

    fun deleteDish(dish: DishEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteDish(dish)
    }
}
