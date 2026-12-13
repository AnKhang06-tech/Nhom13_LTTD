package com.example.baitapcuoiky.ui.admin

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.baitapcuoiky.databinding.ActivityAdminDashboardBinding
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.DishViewModel
import com.example.baitapcuoiky.viewmodel.OrderViewModel
import com.example.baitapcuoiky.viewmodel.PromotionViewModel
import com.example.baitapcuoiky.viewmodel.UserViewModel

class AdminDashboardActivity : AppCompatActivity() {

    private var _binding: ActivityAdminDashboardBinding? = null
    private val binding get() = _binding!!
    private val orderViewModel: OrderViewModel by viewModels()
    private val dishViewModel: DishViewModel by viewModels()
    private val userViewModel: UserViewModel by viewModels()
    private val promotionViewModel: PromotionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeStats()
        setupClickListeners()
    }

    private fun observeStats() {
        dishViewModel.allDishes.observe(this) { dishes ->
            binding.tvDishCount.text = "${dishes.size} món"
        }
        userViewModel.customers.observe(this) { customers ->
            binding.tvCustomerCount.text = "${customers.size} khách"
        }
        promotionViewModel.allPromotions.observe(this) { promos ->
            val activeCount = promos.count { it.isActive }
            binding.tvPromoCount.text = "$activeCount mã đang mở"
        }
    }

    private fun setupRecyclerView() {
        binding.recyclerViewOrders.layoutManager = LinearLayoutManager(this)
        orderViewModel.allOrders.observe(this) { entities ->
            binding.tvOrderCount.text = "${entities.size} đơn"
            val recentOrders = entities.take(6).map { entity ->
                OrderModel(
                    id = entity.orderCode,
                    customerName = entity.customerName,
                    mealPackage = entity.itemsSummary.replace("\n", " • "),
                    price = CustomerStore.formatMoney(entity.totalAmount),
                    status = entity.status
                )
            }
            binding.recyclerViewOrders.adapter = RecentOrderAdapter(recentOrders) { order ->
                val intent = Intent(this, AdminOrderDetailActivity::class.java).apply {
                    putExtra("ORDER_ID", order.id)
                    putExtra("CUSTOMER", order.customerName)
                    putExtra("PACKAGE", order.mealPackage)
                    putExtra("PRICE", order.price)
                }
                startActivity(intent)
            }
        }
    }

    private fun setupClickListeners() {
        binding.cardOrders.setOnClickListener {
            startActivity(Intent(this, AdminOrdersActivity::class.java))
        }
        binding.btnViewAll.setOnClickListener {
            startActivity(Intent(this, AdminOrdersActivity::class.java))
        }
        binding.cardCustomers.setOnClickListener {
            startActivity(Intent(this, AdminCustomersActivity::class.java))
        }
        binding.cardDishes.setOnClickListener {
            startActivity(Intent(this, AdminDishesActivity::class.java))
        }
        binding.cardPromotions.setOnClickListener {
            startActivity(Intent(this, AdminPromotionsActivity::class.java))
        }
        binding.cardReports.setOnClickListener {
            startActivity(Intent(this, AdminReportsActivity::class.java))
        }
        binding.btnNotification.setOnClickListener {
            startActivity(Intent(this, AdminPromotionsActivity::class.java))
        }
        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, AdminProfileActivity::class.java))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
