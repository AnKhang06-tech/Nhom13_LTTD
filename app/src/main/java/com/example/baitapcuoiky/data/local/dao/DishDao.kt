package com.example.baitapcuoiky.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.baitapcuoiky.data.local.entity.DishEntity

@Dao
interface DishDao {
    @Query("SELECT * FROM dishes")
    fun getAllDishes(): LiveData<List<DishEntity>>

    @Query("SELECT * FROM dishes WHERE id = :dishId")
    fun getDishById(dishId: String): LiveData<DishEntity?>

    @Query("SELECT * FROM dishes WHERE id = :dishId LIMIT 1")
    suspend fun getDishByIdSync(dishId: String): DishEntity?

    @Query("SELECT * FROM dishes WHERE goalCategory = :goalCategory")
    fun getDishesByGoal(goalCategory: String): LiveData<List<DishEntity>>

    @Query("SELECT COUNT(*) FROM dishes")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDish(dish: DishEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDishes(dishes: List<DishEntity>)

    @Delete
    suspend fun deleteDish(dish: DishEntity)
}
