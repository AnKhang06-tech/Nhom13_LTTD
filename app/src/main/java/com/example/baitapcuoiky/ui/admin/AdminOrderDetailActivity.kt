package com.example.baitapcuoiky.ui.admin

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.databinding.ActivityAdminOrderDetailBinding
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.OrderViewModel

class AdminOrderDetailActivity : AppCompatActivity() {

    private var _binding: ActivityAdminOrderDetailBinding? = null
    private val binding get() = _binding!!
    private val orderViewModel: OrderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAdminOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarOrderDetail)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarOrderDetail.setNavigationOnClickListener { finish() }

        val orderId = intent.getStringExtra("ORDER_ID") ?: "#NM10248"
        val fallbackCustomer = intent.getStringExtra("CUSTOMER") ?: "Nguyễn Văn An"
        val fallbackPkg = intent.getStringExtra("PACKAGE") ?: "Suất ăn Eat Clean"
        val fallbackPrice = intent.getStringExtra("PRICE") ?: "85.000 đ"

        binding.tvDetailOrderId.text = "Mã đơn: $orderId"
        binding.tvDetailCustomer.text = "Khách hàng: $fallbackCustomer"
        binding.tvDetailPackage.text = "Gói: $fallbackPkg"
        binding.tvDetailPrice.text = "Tổng tiền: $fallbackPrice"

        orderViewModel.getOrderByCode(orderId).observe(this) { order ->
            if (order != null) {
                binding.tvDetailOrderId.text = "Mã đơn: ${order.orderCode} (${order.status})"
                binding.tvDetailCustomer.text = "Khách hàng: ${order.customerName} • ${order.customerPhone}"
                binding.tvDetailPackage.text = "Gói: ${order.itemsSummary.replace("\n", " • ")}"
                binding.tvDetailPrice.text = "Tổng tiền: ${CustomerStore.formatMoney(order.totalAmount)}"
            }
        }

        binding.btnUpdateStatus.setOnClickListener {
            val statuses = arrayOf("Đang chế biến", "Chờ giao hàng", "Đang giao", "Đã giao thành công", "Đã hủy")
            AlertDialog.Builder(this)
                .setTitle("Cập nhật trạng thái đơn $orderId")
                .setItems(statuses) { _, which ->
                    val newStatus = statuses[which]
                    orderViewModel.updateOrderStatus(orderId, newStatus)
                    Toast.makeText(this, "Đã cập nhật: $newStatus", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
