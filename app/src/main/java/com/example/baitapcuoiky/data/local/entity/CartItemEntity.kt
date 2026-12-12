package com.example.baitapcuoiky.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val cartItemId: Int = 0,
    val dishId: String,
    val dishName: String,
    val dishPrice: Int,
    val dishImageName: String = "dish_1",
    val quantity: Int = 1,
    val portionOption: String = "Tiêu chuẩn",
    val extraPrice: Int = 0,
    val deliveryDate: String = "11/10/2026",
    val deliverySlot: String = "11:30 – 11:45"
) {
    fun unitPrice(): Int = dishPrice + extraPrice
    fun totalPrice(): Int = unitPrice() * quantity
    fun resolvedImageRes(): Int = resolveDishImageRes(dishImageName)
}
