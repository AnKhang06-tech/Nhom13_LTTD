package com.example.baitapcuoiky.ui.admin

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.databinding.ActivityAdminReportsBinding
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.OrderViewModel

class AdminReportsActivity : AppCompatActivity() {

    private var _binding: ActivityAdminReportsBinding? = null
    private val binding get() = _binding!!
    private val orderViewModel: OrderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAdminReportsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarReports)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarReports.setNavigationOnClickListener { finish() }

        orderViewModel.allOrders.observe(this) { orders ->
            val validOrders = orders.filter { it.status !in listOf("Đã hủy", "Giao thất bại") }
            val completedOrders = orders.filter { it.status == "Đã giao thành công" }
            val inProgressOrders = orders.filter {
                it.status in listOf("Chờ chế biến", "Đang chế biến", "Chờ giao hàng", "Đang giao")
            }
            val failedOrCanceled = orders.filter { it.status in listOf("Đã hủy", "Giao thất bại") }

            val totalRevenue = validOrders.sumOf { it.totalAmount }
            val completedRevenue = completedOrders.sumOf { it.totalAmount }
            val inProgressRevenue = inProgressOrders.sumOf { it.totalAmount }

            binding.tvTotalRevenue.text = CustomerStore.formatMoney(totalRevenue)
            binding.tvRevenueSubtitle.text =
                "Tổng ${orders.size} đơn hàng • ${completedOrders.size} đơn đã hoàn thành"
            binding.tvReportStat1.text =
                "• Đơn đã giao thành công: ${completedOrders.size} đơn (${CustomerStore.formatMoney(completedRevenue)})"
            binding.tvReportStat2.text =
                "• Đơn đang xử lý / giao: ${inProgressOrders.size} đơn (${CustomerStore.formatMoney(inProgressRevenue)})"
            binding.tvReportStat3.text =
                "• Đơn hủy / giao thất bại: ${failedOrCanceled.size} đơn"
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
