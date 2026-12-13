package com.example.baitapcuoiky.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val username: String = "",
    val password: String,
    val name: String,
    val phone: String,
    val role: String, // "admin", "customer", "kitchen", "delivery"
    val goal: String = "Tăng cơ • Giàu protein",
    val addressTitle: String = "Nhà riêng",
    val addressDetail: String = "28 Nguyễn Thị Minh Khai, P. Đa Kao, Quận 1, TP. Hồ Chí Minh",
    val age: Int = 28,
    val heightCm: Int = 172,
    val weightKg: Int = 68,
    val dailyKcalTarget: Int = 2100,
    val allergyNote: String = "Đậu phộng",
    val isBlocked: Boolean = false
)
