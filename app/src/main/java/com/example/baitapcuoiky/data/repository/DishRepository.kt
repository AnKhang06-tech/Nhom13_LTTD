package com.example.baitapcuoiky.data.repository

import androidx.lifecycle.LiveData
import com.example.baitapcuoiky.data.local.dao.DishDao
import com.example.baitapcuoiky.data.local.entity.DishEntity

class DishRepository(private val dishDao: DishDao) {

    val allDishes: LiveData<List<DishEntity>> = dishDao.getAllDishes()

    fun getDishById(id: String): LiveData<DishEntity?> = dishDao.getDishById(id)

    fun getDishesByGoal(goal: String): LiveData<List<DishEntity>> = dishDao.getDishesByGoal(goal)

    suspend fun insertDish(dish: DishEntity) {
        dishDao.insertDish(dish)
    }

    suspend fun deleteDish(dish: DishEntity) {
        dishDao.deleteDish(dish)
    }
}
