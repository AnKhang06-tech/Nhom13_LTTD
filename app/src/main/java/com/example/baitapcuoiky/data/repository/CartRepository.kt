package com.example.baitapcuoiky.data.repository

import androidx.lifecycle.LiveData
import com.example.baitapcuoiky.data.local.dao.CartDao
import com.example.baitapcuoiky.data.local.entity.CartItemEntity

class CartRepository(private val cartDao: CartDao) {

    val cartItems: LiveData<List<CartItemEntity>> = cartDao.getAllCartItems()

    suspend fun getAllCartItemsSync(): List<CartItemEntity> = cartDao.getAllCartItemsSync()

    suspend fun addToCart(
        dishId: String,
        dishName: String,
        dishPrice: Int,
        imageName: String,
        portion: String = "Tiêu chuẩn",
        extraPrice: Int = 0,
        date: String = "11/10/2026",
        slot: String = "11:30 – 11:45"
    ) {
        val existing = cartDao.findCartItem(dishId, portion, slot)
        if (existing != null) {
            val updated = existing.copy(quantity = existing.quantity + 1)
            cartDao.updateCartItem(updated)
        } else {
            val newItem = CartItemEntity(
                dishId = dishId,
                dishName = dishName,
                dishPrice = dishPrice,
                dishImageName = imageName,
                quantity = 1,
                portionOption = portion,
                extraPrice = extraPrice,
                deliveryDate = date,
                deliverySlot = slot
            )
            cartDao.insertCartItem(newItem)
        }
    }

    suspend fun updateCartItem(item: CartItemEntity) {
        cartDao.updateCartItem(item)
    }

    suspend fun removeFromCart(item: CartItemEntity) {
        cartDao.deleteCartItem(item)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }
}
