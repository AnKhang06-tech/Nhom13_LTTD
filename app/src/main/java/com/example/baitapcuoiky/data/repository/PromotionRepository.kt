package com.example.baitapcuoiky.data.repository

import androidx.lifecycle.LiveData
import com.example.baitapcuoiky.data.local.dao.PromotionDao
import com.example.baitapcuoiky.data.local.entity.PromotionEntity

class PromotionRepository(private val promotionDao: PromotionDao) {

    val allPromotions: LiveData<List<PromotionEntity>> = promotionDao.getAllPromotions()

    suspend fun findByCode(code: String): PromotionEntity? = promotionDao.findByCode(code)

    suspend fun insertPromotion(promotion: PromotionEntity) {
        promotionDao.insertPromotion(promotion)
    }

    suspend fun updateActiveStatus(code: String, active: Boolean) {
        promotionDao.updateActiveStatus(code, active)
    }

    suspend fun deletePromotion(promotion: PromotionEntity) {
        promotionDao.deletePromotion(promotion)
    }
}
