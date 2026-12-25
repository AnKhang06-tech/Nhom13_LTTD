package com.example.baitapcuoiky.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.baitapcuoiky.ui.customer.CustomerOrder
import com.example.baitapcuoiky.ui.customer.CustomerStore

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderCode: String = "",
    val dateTime: String = "",
    val deliverySlot: String = "",
    val status: String = "",
    val itemsSummary: String = "",
    val totalAmount: Int = 0,
    val address: String = "",
    val paymentMethod: String = "",
    val customerName: String = CustomerStore.userName,
    val customerPhone: String = CustomerStore.userPhone,
    val note: String = "",
    val shippingFee: Int = 15000,
    val discountAmount: Int = 0,
    val promoCode: String = "",
    val failReason: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

fun OrderEntity.toCustomerOrder(): CustomerOrder {
    return CustomerOrder(
        orderCode = orderCode,
        dateTime = dateTime,
        deliverySlot = deliverySlot,
        status = status,
        itemsSummary = itemsSummary,
        totalAmount = totalAmount,
        address = address,
        paymentMethod = paymentMethod
    )
}

fun CustomerOrder.toEntity(
    customerName: String = CustomerStore.userName,
    customerPhone: String = CustomerStore.userPhone,
    note: String = "",
    shippingFee: Int = 15000,
    discountAmount: Int = 0,
    promoCode: String = "",
    createdAt: Long = System.currentTimeMillis()
): OrderEntity {
    return OrderEntity(
        orderCode = orderCode,
        dateTime = dateTime,
        deliverySlot = deliverySlot,
        status = status,
        itemsSummary = itemsSummary,
        totalAmount = totalAmount,
        address = address,
        paymentMethod = paymentMethod,
        customerName = customerName,
        customerPhone = customerPhone,
        note = note,
        shippingFee = shippingFee,
        discountAmount = discountAmount,
        promoCode = promoCode,
        createdAt = createdAt
    )
}
