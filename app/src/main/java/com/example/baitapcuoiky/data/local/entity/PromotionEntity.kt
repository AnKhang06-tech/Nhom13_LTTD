package com.example.baitapcuoiky.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "promotions")
data class PromotionEntity(
    @PrimaryKey val code: String,
    val description: String,
    val discountType: String, // "FIXED", "PERCENT", "FREESHIP"
    val discountValue: Int,   // VNĐ hoặc %
    val minOrderAmount: Int,
    val expiry: String,
    val isActive: Boolean = true
) {
    fun calculateDiscount(subTotal: Int, baseShipping: Int = 15000): Pair<Int, Int> {
        if (!isActive || subTotal < minOrderAmount) return 0 to baseShipping
        return when (discountType) {
            "FREESHIP" -> 0 to 0
            "PERCENT" -> ((subTotal * discountValue) / 100) to baseShipping
            else -> discountValue to baseShipping
        }
    }
}
