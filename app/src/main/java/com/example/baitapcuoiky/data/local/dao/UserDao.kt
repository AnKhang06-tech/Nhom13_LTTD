package com.example.baitapcuoiky.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.baitapcuoiky.data.local.entity.UserEntity

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE (LOWER(email) = LOWER(:account) OR LOWER(username) = LOWER(:account)) AND password = :password LIMIT 1")
    suspend fun login(account: String, password: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    fun getUserByEmailLive(email: String): LiveData<UserEntity?>

    @Query("SELECT * FROM users WHERE role = 'customer'")
    fun getCustomers(): LiveData<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET name = :name, phone = :phone, goal = :goal WHERE LOWER(email) = LOWER(:email)")
    suspend fun updateProfile(email: String, name: String, phone: String, goal: String)

    @Query("UPDATE users SET goal = :goal, dailyKcalTarget = :kcalTarget, age = :age, heightCm = :heightCm, weightKg = :weightKg, allergyNote = :allergyNote WHERE LOWER(email) = LOWER(:email)")
    suspend fun updateNutritionProfile(
        email: String,
        goal: String,
        kcalTarget: Int,
        age: Int,
        heightCm: Int,
        weightKg: Int,
        allergyNote: String
    )

    @Query("UPDATE users SET addressDetail = :addressDetail WHERE LOWER(email) = LOWER(:email)")
    suspend fun updateAddress(email: String, addressDetail: String)

    @Query("UPDATE users SET isBlocked = :blocked WHERE LOWER(email) = LOWER(:email)")
    suspend fun updateBlockStatus(email: String, blocked: Boolean)
}
