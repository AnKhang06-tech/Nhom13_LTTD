package com.example.baitapcuoiky.data.repository

import androidx.lifecycle.LiveData
import com.example.baitapcuoiky.data.local.dao.UserDao
import com.example.baitapcuoiky.data.local.entity.UserEntity

class UserRepository(private val userDao: UserDao) {

    val customers: LiveData<List<UserEntity>> = userDao.getCustomers()

    suspend fun login(account: String, password: String): UserEntity? =
        userDao.login(account, password)

    suspend fun findByEmail(email: String): UserEntity? = userDao.findByEmail(email)

    fun getUserByEmailLive(email: String): LiveData<UserEntity?> = userDao.getUserByEmailLive(email)

    suspend fun register(user: UserEntity): Boolean {
        if (userDao.findByEmail(user.email) != null) return false
        userDao.insertUser(user)
        return true
    }

    suspend fun updateProfile(email: String, name: String, phone: String, goal: String) {
        userDao.updateProfile(email, name, phone, goal)
    }

    suspend fun updateNutritionProfile(
        email: String,
        goal: String,
        kcalTarget: Int,
        age: Int,
        heightCm: Int,
        weightKg: Int,
        allergyNote: String
    ) {
        userDao.updateNutritionProfile(email, goal, kcalTarget, age, heightCm, weightKg, allergyNote)
    }

    suspend fun updateAddress(email: String, addressDetail: String) {
        userDao.updateAddress(email, addressDetail)
    }

    suspend fun updateBlockStatus(email: String, blocked: Boolean) {
        userDao.updateBlockStatus(email, blocked)
    }
}
