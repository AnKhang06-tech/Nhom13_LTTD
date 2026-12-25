package com.example.baitapcuoiky.data.repository

import android.util.Log
import androidx.lifecycle.LiveData
import com.example.baitapcuoiky.data.local.dao.OrderDao
import com.example.baitapcuoiky.data.local.entity.OrderEntity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

class OrderRepository(private val orderDao: OrderDao) {

    private val ordersRef = Firebase.database.reference.child("orders")

    val allOrders: LiveData<List<OrderEntity>> = orderDao.getAllOrders()

    init {
        startListeningToFirebase()
    }

    private fun startListeningToFirebase() {
        if (!isListenerRegistered.compareAndSet(false, true)) return

        ordersRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val firebaseOrders = mutableListOf<OrderEntity>()
                for (child in snapshot.children) {
                    val order = child.getValue(OrderEntity::class.java)
                    if (order != null && order.orderCode.isNotBlank()) {
                        firebaseOrders.add(order)
                    }
                }
                if (firebaseOrders.isNotEmpty()) {
                    syncScope.launch {
                        orderDao.insertOrders(firebaseOrders)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Firebase orders listener cancelled: ${error.message}")
            }
        })
    }

    private fun firebaseKey(orderCode: String): String = orderCode.replace("#", "")

    fun getOrderByCode(orderCode: String): LiveData<OrderEntity?> = orderDao.getOrderByCode(orderCode)

    suspend fun getOrderByCodeSync(orderCode: String): OrderEntity? = orderDao.getOrderByCodeSync(orderCode)

    suspend fun createOrder(order: OrderEntity) {
        orderDao.insertOrder(order)
        ordersRef.child(firebaseKey(order.orderCode)).setValue(order)
    }

    suspend fun updateOrderStatus(orderCode: String, newStatus: String) {
        orderDao.updateOrderStatus(orderCode, newStatus)
        ordersRef.child(firebaseKey(orderCode)).child("status").setValue(newStatus)
    }

    suspend fun updateOrderFail(orderCode: String, failReason: String) {
        val failStatus = "Giao thất bại"
        orderDao.updateOrderFail(orderCode, failStatus, failReason)
        ordersRef.child(firebaseKey(orderCode)).updateChildren(
            mapOf(
                "status" to failStatus,
                "failReason" to failReason
            )
        )
    }

    suspend fun deleteOrder(order: OrderEntity) {
        orderDao.deleteOrder(order)
        ordersRef.child(firebaseKey(order.orderCode)).removeValue()
    }

    companion object {
        private const val TAG = "OrderRepository"
        private val isListenerRegistered = AtomicBoolean(false)
        private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}
