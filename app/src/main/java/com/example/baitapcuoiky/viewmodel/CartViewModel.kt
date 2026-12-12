package com.example.baitapcuoiky.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.baitapcuoiky.data.local.AppDatabase
import com.example.baitapcuoiky.data.local.entity.CartItemEntity
import com.example.baitapcuoiky.data.local.entity.DishEntity
import com.example.baitapcuoiky.data.repository.CartRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CartViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CartRepository
    val cartItems: LiveData<List<CartItemEntity>>

    init {
        val db = AppDatabase.getInstance(application)
        repository = CartRepository(db.cartDao())
        cartItems = repository.cartItems
        viewModelScope.launch(Dispatchers.IO) {
            AppDatabase.ensureSeeded(application)
        }
    }

    fun addDishToCart(
        dish: DishEntity,
        portion: String = "Tiêu chuẩn",
        extraPrice: Int = 0,
        date: String = "11/10/2026",
        slot: String = "11:30 – 11:45"
    ) = addToCart(
        dishId = dish.id,
        dishName = dish.name,
        dishPrice = dish.price,
        imageName = dish.imageName,
        portion = portion,
        extraPrice = extraPrice,
        date = date,
        slot = slot
    )

    fun addToCart(
        dishId: String,
        dishName: String,
        dishPrice: Int,
        imageName: String,
        portion: String = "Tiêu chuẩn",
        extraPrice: Int = 0,
        date: String = "11/10/2026",
        slot: String = "11:30 – 11:45"
    ) = viewModelScope.launch(Dispatchers.IO) {
        AppDatabase.ensureSeeded(getApplication())
        repository.addToCart(dishId, dishName, dishPrice, imageName, portion, extraPrice, date, slot)
    }

    fun updateCartItem(item: CartItemEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.updateCartItem(item)
    }

    fun removeFromCart(item: CartItemEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.removeFromCart(item)
    }

    fun clearCart() = viewModelScope.launch(Dispatchers.IO) {
        repository.clearCart()
    }
}
