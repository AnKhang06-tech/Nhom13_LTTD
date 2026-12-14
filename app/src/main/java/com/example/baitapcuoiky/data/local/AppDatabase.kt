package com.example.baitapcuoiky.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.baitapcuoiky.data.local.dao.CartDao
import com.example.baitapcuoiky.data.local.dao.CategoryDao
import com.example.baitapcuoiky.data.local.dao.DishDao
import com.example.baitapcuoiky.data.local.dao.MealLogDao
import com.example.baitapcuoiky.data.local.dao.OrderDao
import com.example.baitapcuoiky.data.local.dao.PromotionDao
import com.example.baitapcuoiky.data.local.dao.UserDao
import com.example.baitapcuoiky.data.local.entity.CartItemEntity
import com.example.baitapcuoiky.data.local.entity.CategoryEntity
import com.example.baitapcuoiky.data.local.entity.DishEntity
import com.example.baitapcuoiky.data.local.entity.MealLogEntity
import com.example.baitapcuoiky.data.local.entity.OrderEntity
import com.example.baitapcuoiky.data.local.entity.PromotionEntity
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
    entities = [
        DishEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
        UserEntity::class,
        CategoryEntity::class,
        PromotionEntity::class,
        MealLogEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dishDao(): DishDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun promotionDao(): PromotionDao
    abstract fun mealLogDao(): MealLogDao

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
                    val sampleCustomers = listOf(
                        "Nguyễn Quang Nhật" to "0901 234 567",
                        "Trần Thị Mai" to "0914 987 654",
                        "Nguyễn Văn An" to "0905 123 456",
                        "Lê Hoàng Long" to "0935 111 222",
                        "Nguyễn Quang Nhật" to "0901 234 567"
                    )
                    val initialOrders = CustomerStore.orders.mapIndexed { index, order ->
                        val (cName, cPhone) = sampleCustomers.getOrElse(index) {
                            CustomerStore.userName to CustomerStore.userPhone
                        }
                        order.toEntity(
                            customerName = cName,
                            customerPhone = cPhone,
                            note = if (order.orderCode == "#NM10248") "Không đậu phộng; sốt để riêng." else "Giao tại sảnh.",
                            createdAt = now - index * 600_000L
                        )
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
                            addressDetail = "28 Nguyễn Thị Minh Khai, P. Đa Kao, Quận 1, TP. Hồ Chí Minh",
                            dailyKcalTarget = 2200
                        ),
                        UserEntity(
                            email = "nhatquang123@gmail.com",
                            username = "nhatquang",
                            password = "nhatquang123",
                            name = "Cao Phạm Nhật Quang",
                            phone = "0903 567 890",
                            role = "kitchen",
                            goal = "Bếp trưởng • Ca sáng 08:00–14:00"
                        ),
                        UserEntity(
                            email = "phuhuy123@gmail.com",
                            username = "phuhuy",
                            password = "phuhuy123",
                            name = "Nguyễn Phú Huy",
                            phone = "0908 456 123",
                            role = "delivery",
                            goal = "Shipper Quận 1 & Quận 3"
                        ),
                        UserEntity(
                            email = "nguyenvanan@gmail.com",
                            username = "vanan",
                            password = "user123",
                            name = "Nguyễn Văn An",
                            phone = "0905 123 456",
                            role = "customer",
                            goal = "Giảm cân • Kiểm soát calo",
                            dailyKcalTarget = 1700
                        ),
                        UserEntity(
                            email = "tranthimai@gmail.com",
                            username = "thimai",
                            password = "user123",
                            name = "Trần Thị Mai",
                            phone = "0914 987 654",
                            role = "customer",
                            goal = "Tăng cơ • Giàu protein",
                            dailyKcalTarget = 2100
                        ),
                        UserEntity(
                            email = "lelong@gmail.com",
                            username = "hoanglong",
                            password = "user123",
                            name = "Lê Hoàng Long",
                            phone = "0935 111 222",
                            role = "customer",
                            goal = "Ăn uống cân bằng",
                            dailyKcalTarget = 2000
                        )
                    )
                    db.userDao().insertUsers(initialUsers)
                }

                if (db.categoryDao().getCount() == 0) {
                    db.categoryDao().insertCategories(
                        listOf(
                            CategoryEntity(name = "Tăng cơ", description = "Thực đơn giàu protein phục hồi cơ bắp"),
                            CategoryEntity(name = "Giảm cân", description = "Kiểm soát calo, ít tinh bột xấu"),
                            CategoryEntity(name = "Tăng cân", description = "Giàu năng lượng sạch, tinh bột phức"),
                            CategoryEntity(name = "Cân bằng", description = "Đa dạng dinh dưỡng hằng ngày"),
                            CategoryEntity(name = "Ăn chay", description = "100% đạm thực vật thanh đạm")
                        )
                    )
                }

                if (db.promotionDao().getCount() == 0) {
                    db.promotionDao().insertPromotions(
                        listOf(
                            PromotionEntity(
                                code = "CHAO20",
                                description = "Giảm 20.000 đ cho đơn hàng từ 150.000 đ",
                                discountType = "FIXED",
                                discountValue = 20000,
                                minOrderAmount = 150000,
                                expiry = "Hạn: 31/12/2026"
                            ),
                            PromotionEntity(
                                code = "NUTRI20",
                                description = "Giảm 20% cho đơn hàng từ 100.000 đ",
                                discountType = "PERCENT",
                                discountValue = 20,
                                minOrderAmount = 100000,
                                expiry = "Hạn: 30/12/2026"
                            ),
                            PromotionEntity(
                                code = "FREESHIP",
                                description = "Miễn phí vận chuyển (15.000 đ) cho đơn từ 100.000 đ",
                                discountType = "FREESHIP",
                                discountValue = 15000,
                                minOrderAmount = 100000,
                                expiry = "Hạn: 30/12/2026"
                            ),
                            PromotionEntity(
                                code = "HEALTHY50",
                                description = "Giảm 50.000 đ cho đơn từ 300.000 đ",
                                discountType = "FIXED",
                                discountValue = 50000,
                                minOrderAmount = 300000,
                                expiry = "Hạn: 31/12/2026"
                            ),
                            PromotionEntity(
                                code = "KETO10",
                                description = "Giảm 10% cho mọi đơn hàng từ 60.000 đ",
                                discountType = "PERCENT",
                                discountValue = 10,
                                minOrderAmount = 60000,
                                expiry = "Hạn: 31/12/2026"
                            )
                        )
                    )
                }

                if (db.mealLogDao().getCount() == 0) {
                    val now = System.currentTimeMillis()
                    db.mealLogDao().insertLogs(
                        listOf(
                            MealLogEntity(
                                mealType = "Bữa sáng",
                                timeLabel = "07:30",
                                dishName = "Trứng & khoai lang",
                                kcal = 380,
                                protein = 20,
                                carb = 45,
                                fat = 12,
                                createdAt = now - 300_000L
                            ),
                            MealLogEntity(
                                mealType = "Bữa trưa",
                                timeLabel = "11:35",
                                dishName = "Cơm gà sả gạo lứt",
                                kcal = 520,
                                protein = 38,
                                carb = 52,
                                fat = 18,
                                createdAt = now - 200_000L
                            ),
                            MealLogEntity(
                                mealType = "Bữa tối",
                                timeLabel = "18:30",
                                dishName = "Đậu hũ nấm gạo lứt",
                                kcal = 430,
                                protein = 22,
                                carb = 54,
                                fat = 14,
                                createdAt = now - 100_000L
                            )
                        )
                    )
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
