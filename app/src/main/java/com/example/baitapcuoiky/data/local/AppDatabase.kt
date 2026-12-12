package com.example.baitapcuoiky.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.baitapcuoiky.data.local.dao.CartDao
import com.example.baitapcuoiky.data.local.dao.DishDao
import com.example.baitapcuoiky.data.local.dao.OrderDao
import com.example.baitapcuoiky.data.local.dao.UserDao
import com.example.baitapcuoiky.data.local.entity.CartItemEntity
import com.example.baitapcuoiky.data.local.entity.DishEntity
import com.example.baitapcuoiky.data.local.entity.OrderEntity
import com.example.baitapcuoiky.data.local.entity.UserEntity
import com.example.baitapcuoiky.data.local.entity.resolveDishImageName
import com.example.baitapcuoiky.data.local.entity.toEntity
import com.example.baitapcuoiky.ui.customer.CustomerStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Database(
    entities = [DishEntity::class, CartItemEntity::class, OrderEntity::class, UserEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dishDao(): DishDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        private val seedMutex = Mutex()

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(DatabaseCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun ensureSeeded(context: Context) {
            seedMutex.withLock {
                val db = getInstance(context.applicationContext)
                var isFirstSeed = false

                if (db.dishDao().getCount() == 0) {
                    isFirstSeed = true
                    db.dishDao().insertDishes(CustomerStore.allDishes.map { it.toEntity() })
                }

                if (db.orderDao().getCount() == 0) {
                    val now = System.currentTimeMillis()
                    val initialOrders = CustomerStore.orders.mapIndexed { index, order ->
                        order.toEntity(createdAt = now - index * 60_000L)
                    }
                    db.orderDao().insertOrders(initialOrders)
                }

                if (isFirstSeed && db.cartDao().getCount() == 0) {
                    val initialCart = CustomerStore.cartItems.map { entry ->
                        CartItemEntity(
                            dishId = entry.dish.id,
                            dishName = entry.dish.name,
                            dishPrice = entry.dish.price,
                            dishImageName = resolveDishImageName(entry.dish.imageRes),
                            quantity = entry.quantity,
                            portionOption = entry.portionOption,
                            extraPrice = entry.extraPrice,
                            deliveryDate = entry.deliveryDate,
                            deliverySlot = entry.deliverySlot
                        )
                    }
                    db.cartDao().insertCartItems(initialCart)
                }

                if (db.userDao().getCount() == 0) {
                    val initialUsers = listOf(
                        UserEntity(
                            email = "ankhang123@gmail.com",
                            username = "ankhang",
                            password = "ankhang123",
                            name = "Nguyễn An Khang",
                            phone = "0909 111 222",
                            role = "admin",
                            goal = "Quản trị hệ thống"
                        ),
                        UserEntity(
                            email = "quangnhat123@gmail.com",
                            username = "quangnhat",
                            password = "quangnhat123",
                            name = "Nguyễn Quang Nhật",
                            phone = "0901 234 567",
                            role = "customer",
                            goal = "Tăng cơ • Giàu protein",
                            addressTitle = "Nhà riêng",
                            addressDetail = "28 Nguyễn Thị Minh Khai, P. Đa Kao, Quận 1, TP. Hồ Chí Minh"
                        ),
                        UserEntity(
                            email = "nhatquang123@gmail.com",
                            username = "nhatquang",
                            password = "nhatquang123",
                            name = "Cao Phạm Nhật Quang",
                            phone = "0908 333 444",
                            role = "kitchen",
                            goal = "Bếp trưởng"
                        ),
                        UserEntity(
                            email = "phuhuy123@gmail.com",
                            username = "phuhuy",
                            password = "phuhuy123",
                            name = "Nguyễn Phú Huy",
                            phone = "0907 555 666",
                            role = "delivery",
                            goal = "Nhân viên giao hàng"
                        ),
                        UserEntity(
                            email = "nguyenvanan@gmail.com",
                            username = "vanan",
                            password = "user123",
                            name = "Nguyễn Văn An",
                            phone = "0905 123 456",
                            role = "customer",
                            goal = "Giảm cân (Eat Clean)"
                        ),
                        UserEntity(
                            email = "tranthimai@gmail.com",
                            username = "thimai",
                            password = "user123",
                            name = "Trần Thị Mai",
                            phone = "0914 987 654",
                            role = "customer",
                            goal = "Tăng cơ (Keto)"
                        )
                    )
                    db.userDao().insertUsers(initialUsers)
                }
            }
        }

        private class DatabaseCallback(
            private val context: Context
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    ensureSeeded(context)
                }
            }
        }
    }
}
