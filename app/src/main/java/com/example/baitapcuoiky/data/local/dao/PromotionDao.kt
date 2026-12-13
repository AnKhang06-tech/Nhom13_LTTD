package com.example.baitapcuoiky.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.baitapcuoiky.data.local.entity.PromotionEntity

@Dao
interface PromotionDao {
    @Query("SELECT * FROM promotions ORDER BY isActive DESC, code ASC")
    fun getAllPromotions(): LiveData<List<PromotionEntity>>

    @Query("SELECT * FROM promotions WHERE UPPER(code) = UPPER(:code) LIMIT 1")
    suspend fun findByCode(code: String): PromotionEntity?

    @Query("SELECT COUNT(*) FROM promotions")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPromotion(promotion: PromotionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPromotions(promotions: List<PromotionEntity>)

    @Query("UPDATE promotions SET isActive = :active WHERE code = :code")
    suspend fun updateActiveStatus(code: String, active: Boolean)

    @Delete
    suspend fun deletePromotion(promotion: PromotionEntity)
}
