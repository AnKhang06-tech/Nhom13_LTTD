package com.example.baitapcuoiky.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meal_logs")
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mealType: String,   // "Bữa sáng", "Bữa trưa", "Bữa tối", "Bữa phụ"
    val timeLabel: String,  // "07:30"
    val dishName: String,
    val kcal: Int,
    val protein: Int,
    val carb: Int,
    val fat: Int,
    val createdAt: Long = System.currentTimeMillis()
)
