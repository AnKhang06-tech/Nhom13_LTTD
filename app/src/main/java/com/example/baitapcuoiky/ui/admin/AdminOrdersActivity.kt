package com.example.baitapcuoiky.ui.admin

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.baitapcuoiky.databinding.ActivityAdminOrdersBinding
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.OrderViewModel

class AdminOrdersActivity : AppCompatActivity() {

    private var _binding: ActivityAdminOrdersBinding? = null
    private val binding get() = _binding!!
    private val orderViewModel: OrderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAdminOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarOrders)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarOrders.setNavigationOnClickListener { finish() }

        binding.recyclerViewAllOrders.layoutManager = LinearLayoutManager(this)
        orderViewModel.allOrders.observe(this) { entities ->
            val orders = entities.map { entity ->
                OrderModel(
                    id = entity.orderCode,
                    customerName = entity.customerName,
                    mealPackage = entity.itemsSummary.replace("\n", " • "),
                    price = CustomerStore.formatMoney(entity.totalAmount),
                    status = entity.status
                )
            }
            binding.recyclerViewAllOrders.adapter = RecentOrderAdapter(orders) { order ->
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

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
