package com.example.baitapcuoiky.ui.admin

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.databinding.ActivityAdminOrdersBinding
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.OrderViewModel

class AdminOrdersActivity : AppCompatActivity() {

    private var _binding: ActivityAdminOrdersBinding? = null
    private val binding get() = _binding!!
    private val orderViewModel: OrderViewModel by viewModels()
    private var allOrders: List<OrderModel> = emptyList()
    private var selectedStatusFilter: String = "Tất cả"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAdminOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarOrders)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarOrders.setNavigationOnClickListener { finish() }

        binding.recyclerViewAllOrders.layoutManager = LinearLayoutManager(this)
        setupStatusFilterChips()

        orderViewModel.allOrders.observe(this) { entities ->
            allOrders = entities.map { entity ->
                OrderModel(
                    id = entity.orderCode,
                    customerName = entity.customerName,
                    mealPackage = entity.itemsSummary.replace("\n", " • "),
                    price = CustomerStore.formatMoney(entity.totalAmount),
                    status = entity.status
                )
            }
            applyOrderFilter()
        }
    }

    private fun setupStatusFilterChips() {
        binding.chipGroupOrderStatus.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedStatusFilter = when (checkedIds.firstOrNull()) {
                R.id.chipPending -> "Chờ chế biến"
                R.id.chipDelivering -> "Đang giao"
                R.id.chipCompleted -> "Hoàn thành"
                R.id.chipCancelled -> "Đã hủy"
                else -> "Tất cả"
            }
            applyOrderFilter()
        }
    }

    private fun applyOrderFilter() {
        val filtered = when (selectedStatusFilter) {
            "Chờ chế biến" -> allOrders.filter {
                it.status in listOf("Chờ chế biến", "Đang chế biến", "Đang chuẩn bị", "Chờ xử lý")
            }
            "Đang giao" -> allOrders.filter {
                it.status in listOf("Đang giao", "Chờ giao hàng")
            }
            "Hoàn thành" -> allOrders.filter {
                it.status in listOf("Hoàn thành", "Đã giao thành công", "Đã hoàn tất")
            }
            "Đã hủy" -> allOrders.filter {
                it.status in listOf("Đã hủy", "Giao thất bại")
            }
            else -> allOrders
        }
        binding.recyclerViewAllOrders.adapter = RecentOrderAdapter(filtered) { order ->
            val intent = Intent(this, AdminOrderDetailActivity::class.java).apply {
                putExtra("ORDER_ID", order.id)
                putExtra("CUSTOMER", order.customerName)
                putExtra("PACKAGE", order.mealPackage)
                putExtra("PRICE", order.price)
            }
            startActivity(intent)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
