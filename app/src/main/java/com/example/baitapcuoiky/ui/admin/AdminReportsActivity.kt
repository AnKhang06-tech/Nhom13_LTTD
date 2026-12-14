package com.example.baitapcuoiky.ui.admin

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.OrderEntity
import com.example.baitapcuoiky.databinding.ActivityAdminReportsBinding
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.OrderViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AdminReportsActivity : AppCompatActivity() {

    private var _binding: ActivityAdminReportsBinding? = null
    private val binding get() = _binding!!
    private val orderViewModel: OrderViewModel by viewModels()

    private var validOrdersList: List<OrderEntity> = emptyList()
    private var completedOrdersList: List<OrderEntity> = emptyList()
    private var inProgressOrdersList: List<OrderEntity> = emptyList()
    private var failedOrCanceledList: List<OrderEntity> = emptyList()
    private var selectedDayIndex: Int = 5 // Default T7

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAdminReportsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarReports)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarReports.setNavigationOnClickListener { finish() }

        setupChartBarClicks()
        setupStatusRowClicks()

        orderViewModel.allOrders.observe(this) { orders ->
            val validOrders = orders.filter { it.status !in listOf("Đã hủy", "Giao thất bại") }
            val completedOrders = orders.filter { it.status == "Đã giao thành công" }
            val inProgressOrders = orders.filter {
                it.status in listOf("Chờ chế biến", "Đang chế biến", "Chờ giao hàng", "Đang giao")
            }
            val failedOrCanceled = orders.filter { it.status in listOf("Đã hủy", "Giao thất bại") }

            validOrdersList = validOrders
            completedOrdersList = completedOrders
            inProgressOrdersList = inProgressOrders
            failedOrCanceledList = failedOrCanceled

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

            updateChartSelection(selectedDayIndex)
            updateTopDishes(validOrders)
        }
    }

    private fun setupChartBarClicks() {
        val columns = listOf(
            binding.colMon,
            binding.colTue,
            binding.colWed,
            binding.colThu,
            binding.colFri,
            binding.colSat,
            binding.colSun
        )
        columns.forEachIndexed { index, col ->
            col.setOnClickListener {
                selectedDayIndex = index
                updateChartSelection(index)
            }
        }
        updateChartSelection(selectedDayIndex)
    }

    private fun updateChartSelection(selectedIndex: Int) {
        val bars = listOf(
            binding.barMon,
            binding.barTue,
            binding.barWed,
            binding.barThu,
            binding.barFri,
            binding.barSat,
            binding.barSun
        )
        val dayLabels = listOf(
            binding.tvDayMon,
            binding.tvDayTue,
            binding.tvDayWed,
            binding.tvDayThu,
            binding.tvDayFri,
            binding.tvDaySat,
            binding.tvDaySun
        )
        val darkGreen = ContextCompat.getColor(this, R.color.dark_green)

        bars.forEachIndexed { index, bar ->
            val isSelected = index == selectedIndex
            bar.setBackgroundResource(
                if (isSelected) R.drawable.bg_chart_bar_active else R.drawable.bg_chart_bar_soft
            )
            dayLabels[index].setTextColor(if (isSelected) darkGreen else Color.DKGRAY)
            dayLabels[index].setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
        }

        val dayNames = listOf(
            "Thứ 2 (T2)",
            "Thứ 3 (T3)",
            "Thứ 4 (T4)",
            "Thứ 5 (T5)",
            "Thứ 6 (T6)",
            "Thứ 7 (T7)",
            "Chủ nhật (CN)"
        )
        val calendarDays = listOf(
            Calendar.MONDAY,
            Calendar.TUESDAY,
            Calendar.WEDNESDAY,
            Calendar.THURSDAY,
            Calendar.FRIDAY,
            Calendar.SATURDAY,
            Calendar.SUNDAY
        )
        val targetCalDay = calendarDays[selectedIndex]
        val dayOrders = validOrdersList.filter { parseDayOfWeek(it.dateTime) == targetCalDay }
        val dayRevenue = dayOrders.sumOf { it.totalAmount }
        binding.tvChartDayDetail.text =
            "${dayNames[selectedIndex]}: ${dayOrders.size} đơn • ${CustomerStore.formatMoney(dayRevenue)}"
    }

    private fun parseDayOfWeek(dateTime: String): Int? {
        val datePart = dateTime.substringBefore("•").trim()
        return try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val date = sdf.parse(datePart) ?: return null
            Calendar.getInstance().apply { time = date }.get(Calendar.DAY_OF_WEEK)
        } catch (_: Exception) {
            null
        }
    }

    private fun setupStatusRowClicks() {
        binding.tvReportStat1.setOnClickListener {
            showOrdersDialog("Đơn đã giao thành công", completedOrdersList)
        }
        binding.tvReportStat2.setOnClickListener {
            showOrdersDialog("Đơn đang xử lý / giao", inProgressOrdersList)
        }
        binding.tvReportStat3.setOnClickListener {
            showOrdersDialog("Đơn hủy / giao thất bại", failedOrCanceledList)
        }
    }

    private fun showOrdersDialog(title: String, orders: List<OrderEntity>) {
        if (orders.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage("Không có đơn hàng nào trong nhóm này.")
                .setPositiveButton("Đóng", null)
                .show()
            return
        }

        val labels = orders.map { order ->
            "${order.orderCode} • ${order.customerName} (${CustomerStore.formatMoney(order.totalAmount)})"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle(title)
            .setItems(labels) { _, which ->
                val selected = orders[which]
                val intent = Intent(this, AdminOrderDetailActivity::class.java).apply {
                    putExtra("ORDER_ID", selected.orderCode)
                    putExtra("CUSTOMER", selected.customerName)
                    putExtra("PACKAGE", selected.itemsSummary.replace("\n", " • "))
                    putExtra("PRICE", CustomerStore.formatMoney(selected.totalAmount))
                }
                startActivity(intent)
            }
            .setNegativeButton("Đóng", null)
            .show()
    }

    private fun updateTopDishes(validOrders: List<OrderEntity>) {
        val counts = linkedMapOf<String, Int>()
        val lineRegex = Regex("^(\\d+)\\s*[×xX]\\s*(.+)$")

        validOrders.forEach { order ->
            order.itemsSummary.lines().forEach { rawLine ->
                val line = rawLine.trim()
                if (line.isNotEmpty()) {
                    val match = lineRegex.find(line)
                    if (match != null) {
                        val qty = match.groupValues[1].toIntOrNull() ?: 1
                        val dishName = match.groupValues[2].trim()
                        counts[dishName] = (counts[dishName] ?: 0) + qty
                    } else {
                        counts[line] = (counts[line] ?: 0) + 1
                    }
                }
            }
        }

        if (counts.isEmpty()) {
            binding.tvTopDishes.text = "Chưa có dữ liệu món bán chạy."
            return
        }

        val topList = counts.entries
            .sortedByDescending { it.value }
            .take(5)
            .mapIndexed { index, entry ->
                "${index + 1}. ${entry.key} — ${entry.value} phần"
            }
        binding.tvTopDishes.text = topList.joinToString("\n")
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
