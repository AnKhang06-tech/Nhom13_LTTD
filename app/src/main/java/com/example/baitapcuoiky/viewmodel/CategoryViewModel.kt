package com.example.baitapcuoiky.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.baitapcuoiky.data.local.AppDatabase
import com.example.baitapcuoiky.data.local.entity.CategoryEntity
import com.example.baitapcuoiky.data.repository.CategoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CategoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CategoryRepository
    val allCategories: LiveData<List<CategoryEntity>>

    init {
        val db = AppDatabase.getInstance(application)
        repository = CategoryRepository(db.categoryDao())
        allCategories = repository.allCategories
        viewModelScope.launch(Dispatchers.IO) {
            AppDatabase.ensureSeeded(application)
        }
    }

    fun insertCategory(category: CategoryEntity) = viewModelScope.launch(Dispatchers.IO) {
        AppDatabase.ensureSeeded(getApplication())
        repository.insertCategory(category)
    }

    fun deleteCategory(category: CategoryEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteCategory(category)
    }
}
