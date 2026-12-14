package com.example.baitapcuoiky.data.repository

import androidx.lifecycle.LiveData
import com.example.baitapcuoiky.data.local.dao.CategoryDao
import com.example.baitapcuoiky.data.local.entity.CategoryEntity

class CategoryRepository(private val categoryDao: CategoryDao) {

    val allCategories: LiveData<List<CategoryEntity>> = categoryDao.getAllCategories()

    suspend fun insertCategory(category: CategoryEntity) {
        categoryDao.insertCategory(category)
    }

    suspend fun deleteCategory(category: CategoryEntity) {
        categoryDao.deleteCategory(category)
    }
}
