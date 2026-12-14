package com.example.baitapcuoiky.ui.delivery

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.OrderEntity
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.OrderViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.widget.ProgressBar
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController

class DeliveryHistoryFragment : Fragment() {

    private lateinit var orderViewModel: OrderViewModel
    private lateinit var rvHistory: RecyclerView
    private var tvEmptyHistory: TextView? = null
    private var tabSuccess: TextView? = null
    private var tabFail: TextView? = null
    private var tvHistoryDateLabel: TextView? = null
    private var tvHistorySummaryTitle: TextView? = null
    private var tvHistorySummarySub: TextView? = null

    private var historyEntities: List<OrderEntity> = emptyList()
    private var currentTab = "SUCCESS"
    private var selectedSlot: String? = null
    private var todayStr: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_delivery_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        orderViewModel = ViewModelProvider(requireActivity())[OrderViewModel::class.java]

        view.findViewById<ImageView>(R.id.ivBack)?.setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.deliveryBottomNav)?.selectedItemId =
                R.id.deliveryWorkFragment
        }

        rvHistory = view.findViewById<RecyclerView>(R.id.rvDeliveryHistory)
        rvHistory.layoutManager = LinearLayoutManager(requireContext())
        tvEmptyHistory = view.findViewById<TextView>(R.id.tvEmptyDeliveryHistory)

        tabSuccess = view.findViewById<TextView>(R.id.tabDeliverySuccess)
        tabFail = view.findViewById<TextView>(R.id.tabDeliveryFail)
        tvHistoryDateLabel = view.findViewById<TextView>(R.id.tvHistoryDateLabel)
        tvHistorySummaryTitle = view.findViewById<TextView>(R.id.tvHistorySummaryTitle)
        tvHistorySummarySub = view.findViewById<TextView>(R.id.tvHistorySummarySub)

        todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        tvHistoryDateLabel?.text = "$todayStr • Tất cả khung giờ"

        view.findViewById<CardView>(R.id.cvDeliveryDateFilter)?.setOnClickListener {
            showSlotFilterDialog()
        }

        tabSuccess?.setOnClickListener {
            currentTab = "SUCCESS"
            updateTabStyles()
            renderHistory()
        }

        tabFail?.setOnClickListener {
            currentTab = "FAIL"
            updateTabStyles()
            renderHistory()
        }

        orderViewModel.allOrders.observe(viewLifecycleOwner) { entities ->
            historyEntities = entities.filter {
                it.status in listOf("Đã giao thành công", "Giao thất bại")
            }

            val successOrders = historyEntities.filter { it.status == "Đã giao thành công" }
            val failCount = historyEntities.count { it.status == "Giao thất bại" }
            val finishedTotal = historyEntities.size
            val successRate = if (finishedTotal > 0) (successOrders.size * 100) / finishedTotal else 0

            tabSuccess?.text = "Thành công (${successOrders.size})"
            tabFail?.text = "Thất bại ($failCount)"

            val totalCod = successOrders
                .filter { it.paymentMethod.contains("Tiền mặt", ignoreCase = true) }
                .sumOf { it.totalAmount }

            tvHistorySummaryTitle?.text = if (finishedTotal > 0) {
                "${successOrders.size}/$finishedTotal chuyến thành công ($successRate%)"
            } else {
                "0 chuyến giao hoàn tất"
            }
            tvHistorySummarySub?.text =
                "Thu hộ đã ghi nhận: ${CustomerStore.formatMoney(totalCod)} • Đối soát cuối ca tại quầy."
            view.findViewById<ProgressBar>(R.id.pbDeliverySuccessRate)?.progress = successRate

            renderHistory()
        }
    }

    private fun updateTabStyles() {
        val activeText = Color.parseColor("#186744")
        val inactiveText = Color.parseColor("#757575")
        val activeBg = Color.parseColor("#E6F4EA")

        if (currentTab == "SUCCESS") {
            tabSuccess?.setTextColor(activeText)
            tabSuccess?.setTypeface(null, Typeface.BOLD)
            tabSuccess?.setBackgroundColor(activeBg)

            tabFail?.setTextColor(inactiveText)
            tabFail?.setTypeface(null, Typeface.NORMAL)
            tabFail?.setBackgroundColor(Color.TRANSPARENT)
        } else {
            tabFail?.setTextColor(activeText)
            tabFail?.setTypeface(null, Typeface.BOLD)
            tabFail?.setBackgroundColor(activeBg)

            tabSuccess?.setTextColor(inactiveText)
            tabSuccess?.setTypeface(null, Typeface.NORMAL)
            tabSuccess?.setBackgroundColor(Color.TRANSPARENT)
        }
    }

    private fun renderHistory() {
        val targetStatus = if (currentTab == "SUCCESS") "Đã giao thành công" else "Giao thất bại"

        val filtered = historyEntities.filter { entity ->
            entity.status == targetStatus &&
                    (selectedSlot == null || entity.deliverySlot == selectedSlot)
        }.map { entity ->
            DeliveryOrder(
                id = entity.orderCode,
                status = entity.status,
                customerName = entity.customerName,
                address = entity.address,
                time = "Nhận ${entity.deliverySlot}",
                cod = if (entity.paymentMethod.contains("Tiền mặt", ignoreCase = true)) {
                    "Thu hộ ${CustomerStore.formatMoney(entity.totalAmount)}"
                } else {
                    "Đã thanh toán"
                },
                distance = "2,4 km • Khoảng 12 phút"
            )
        }

        if (filtered.isEmpty()) {
            tvEmptyHistory?.visibility = View.VISIBLE
            rvHistory.visibility = View.GONE
        } else {
            tvEmptyHistory?.visibility = View.GONE
            rvHistory.visibility = View.VISIBLE
        }

        rvHistory.adapter = DeliveryOrderAdapter(filtered) { order ->
            findNavController().navigate(
                R.id.deliveryOrderDetailFragment,
                bundleOf("ORDER_CODE" to order.id)
            )
        }
    }

    private fun showSlotFilterDialog() {
        val slots = historyEntities.map { it.deliverySlot }.distinct().filter { it.isNotBlank() }
        val options = arrayOf("Tất cả khung giờ") + slots.toTypedArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Lọc theo khung giờ giao")
            .setItems(options) { _, which ->
                if (which == 0) {
                    selectedSlot = null
                    tvHistoryDateLabel?.text = "$todayStr • Tất cả khung giờ"
                } else {
                    selectedSlot = options[which]
                    tvHistoryDateLabel?.text = "$todayStr • ${options[which]}"
                }
                renderHistory()
            }
            .show()
    }
}
