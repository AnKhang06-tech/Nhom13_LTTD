package com.example.baitapcuoiky.data.repository

import androidx.lifecycle.LiveData
import com.example.baitapcuoiky.data.local.dao.OrderDao
import com.example.baitapcuoiky.data.local.entity.OrderEntity

class OrderRepository(private val orderDao: OrderDao) {

    val allOrders: LiveData<List<OrderEntity>> = orderDao.getAllOrders()

    fun getOrderByCode(orderCode: String): LiveData<OrderEntity?> = orderDao.getOrderByCode(orderCode)

    suspend fun getOrderByCodeSync(orderCode: String): OrderEntity? = orderDao.getOrderByCodeSync(orderCode)

    suspend fun createOrder(order: OrderEntity) {
        orderDao.insertOrder(order)
    }

    suspend fun updateOrderStatus(orderCode: String, newStatus: String) {
        orderDao.updateOrderStatus(orderCode, newStatus)
    }

    suspend fun updateOrderFail(orderCode: String, failReason: String) {
        orderDao.updateOrderFail(orderCode, "Giao thất bại", failReason)
    }

    suspend fun deleteOrder(order: OrderEntity) {
        orderDao.deleteOrder(order)
    }
}
