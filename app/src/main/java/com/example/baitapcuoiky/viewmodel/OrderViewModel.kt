package com.example.baitapcuoiky.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.baitapcuoiky.data.local.AppDatabase
import com.example.baitapcuoiky.data.local.entity.OrderEntity
import com.example.baitapcuoiky.data.repository.OrderRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class OrderViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: OrderRepository
    val allOrders: LiveData<List<OrderEntity>>

    init {
        val db = AppDatabase.getInstance(application)
        repository = OrderRepository(db.orderDao())
        allOrders = repository.allOrders
        viewModelScope.launch(Dispatchers.IO) {
            AppDatabase.ensureSeeded(application)
        }
    }

    fun getOrderByCode(orderCode: String): LiveData<OrderEntity?> {
        return repository.getOrderByCode(orderCode)
    }

    fun createOrder(order: OrderEntity) = viewModelScope.launch(Dispatchers.IO) {
        AppDatabase.ensureSeeded(getApplication())
        repository.createOrder(order)
    }

    fun updateOrderStatus(orderCode: String, newStatus: String) = viewModelScope.launch(Dispatchers.IO) {
        AppDatabase.ensureSeeded(getApplication())
        repository.updateOrderStatus(orderCode, newStatus)
    }

    fun updateOrderFail(orderCode: String, failReason: String) = viewModelScope.launch(Dispatchers.IO) {
        AppDatabase.ensureSeeded(getApplication())
        repository.updateOrderFail(orderCode, failReason)
    }

    fun deleteOrder(order: OrderEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteOrder(order)
    }
}
