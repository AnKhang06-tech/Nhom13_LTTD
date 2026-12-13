package com.example.baitapcuoiky.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.baitapcuoiky.data.local.AppDatabase
import com.example.baitapcuoiky.data.local.entity.UserEntity
import com.example.baitapcuoiky.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: UserRepository
    val customers: LiveData<List<UserEntity>>

    init {
        val db = AppDatabase.getInstance(application)
        repository = UserRepository(db.userDao())
        customers = repository.customers
        viewModelScope.launch(Dispatchers.IO) {
            AppDatabase.ensureSeeded(application)
        }
    }

    fun login(account: String, password: String, onResult: (UserEntity?) -> Unit) {
        viewModelScope.launch {
            val user = withContext(Dispatchers.IO) {
                AppDatabase.ensureSeeded(getApplication())
                repository.login(account, password)
            }
            onResult(user)
        }
    }

    fun register(user: UserEntity, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val created = withContext(Dispatchers.IO) {
                AppDatabase.ensureSeeded(getApplication())
                repository.register(user)
            }
            onResult(created)
        }
    }

    fun getUserByEmailLive(email: String): LiveData<UserEntity?> {
        return repository.getUserByEmailLive(email)
    }

    fun updateProfile(email: String, name: String, phone: String, goal: String) =
        viewModelScope.launch(Dispatchers.IO) {
            AppDatabase.ensureSeeded(getApplication())
            repository.updateProfile(email, name, phone, goal)
        }

    fun updateNutritionProfile(
        email: String,
        goal: String,
        kcalTarget: Int,
        age: Int,
        heightCm: Int,
        weightKg: Int,
        allergyNote: String
    ) = viewModelScope.launch(Dispatchers.IO) {
        AppDatabase.ensureSeeded(getApplication())
        repository.updateNutritionProfile(email, goal, kcalTarget, age, heightCm, weightKg, allergyNote)
    }

    fun updateAddress(email: String, addressDetail: String) =
        viewModelScope.launch(Dispatchers.IO) {
            AppDatabase.ensureSeeded(getApplication())
            repository.updateAddress(email, addressDetail)
        }

    fun updateBlockStatus(email: String, blocked: Boolean) =
        viewModelScope.launch(Dispatchers.IO) {
            AppDatabase.ensureSeeded(getApplication())
            repository.updateBlockStatus(email, blocked)
        }
}
