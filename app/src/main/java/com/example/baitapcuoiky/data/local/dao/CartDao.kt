package com.example.baitapcuoiky.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.baitapcuoiky.data.local.entity.CartItemEntity

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items")
    fun getAllCartItems(): LiveData<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items")
    suspend fun getAllCartItemsSync(): List<CartItemEntity>

    @Query("SELECT * FROM cart_items WHERE dishId = :dishId AND portionOption = :portion AND deliverySlot = :slot LIMIT 1")
    suspend fun findCartItem(dishId: String, portion: String, slot: String): CartItemEntity?

    @Query("SELECT COUNT(*) FROM cart_items")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(cartItem: CartItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItems(items: List<CartItemEntity>)

    @Update
    suspend fun updateCartItem(cartItem: CartItemEntity)

    @Delete
    suspend fun deleteCartItem(cartItem: CartItemEntity)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}
