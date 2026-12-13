package com.example.baitapcuoiky.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.baitapcuoiky.data.local.AppDatabase
import com.example.baitapcuoiky.data.local.entity.PromotionEntity
import com.example.baitapcuoiky.data.repository.PromotionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PromotionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PromotionRepository
    val allPromotions: LiveData<List<PromotionEntity>>

    init {
        val db = AppDatabase.getInstance(application)
        repository = PromotionRepository(db.promotionDao())
        allPromotions = repository.allPromotions
        viewModelScope.launch(Dispatchers.IO) {
            AppDatabase.ensureSeeded(application)
        }
    }

    fun findByCode(code: String, onResult: (PromotionEntity?) -> Unit) {
        viewModelScope.launch {
            val promo = withContext(Dispatchers.IO) {
                AppDatabase.ensureSeeded(getApplication())
                repository.findByCode(code)
            }
            onResult(promo)
        }
    }

    fun insertPromotion(promotion: PromotionEntity) = viewModelScope.launch(Dispatchers.IO) {
        AppDatabase.ensureSeeded(getApplication())
        repository.insertPromotion(promotion)
    }

    fun updateActiveStatus(code: String, active: Boolean) = viewModelScope.launch(Dispatchers.IO) {
        repository.updateActiveStatus(code, active)
    }

    fun deletePromotion(promotion: PromotionEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.deletePromotion(promotion)
    }
}
