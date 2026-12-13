package com.example.baitapcuoiky.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.baitapcuoiky.data.local.entity.OrderEntity

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun getAllOrders(): LiveData<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE orderCode = :orderCode")
    fun getOrderByCode(orderCode: String): LiveData<OrderEntity?>

    @Query("SELECT * FROM orders WHERE orderCode = :orderCode LIMIT 1")
    suspend fun getOrderByCodeSync(orderCode: String): OrderEntity?

    @Query("SELECT COUNT(*) FROM orders")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(orders: List<OrderEntity>)

    @Query("UPDATE orders SET status = :status WHERE orderCode = :orderCode")
    suspend fun updateOrderStatus(orderCode: String, status: String)

    @Query("UPDATE orders SET status = :status, failReason = :failReason WHERE orderCode = :orderCode")
    suspend fun updateOrderFail(orderCode: String, status: String, failReason: String)

    @Delete
    suspend fun deleteOrder(order: OrderEntity)
}
