package com.example.baitapcuoiky.ui.kitchen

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
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.OrderEntity
import com.example.baitapcuoiky.viewmodel.OrderViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.widget.ProgressBar

class KitchenHistoryFragment : Fragment() {

    private lateinit var orderViewModel: OrderViewModel
    private lateinit var rvHistoryOrders: RecyclerView
    private var tvEmptyHistory: TextView? = null
    private var tvSelectedTime: TextView? = null
    private var tvTabCompleted: TextView? = null
    private var tvTabAllShifts: TextView? = null
    private var tvSummaryDetail: TextView? = null

    private var allHistoryEntities: List<OrderEntity> = emptyList()
    private var selectedSlot: String? = null
    private var todayStr: String = ""
    private var isCompletedOnlyTab = true

    companion object {
        private val COMPLETED_STATUSES = listOf(
            "Chờ giao hàng", "Đã hoàn tất", "Đang giao", "Đã giao thành công",
            "Đã xong", "Hoàn thành", "Chờ giao", "Sẵn sàng giao", "Đã giao"
        )
        private val FAILED_STATUSES = listOf(
            "Giao thất bại", "Hủy", "Đã hủy", "Thất bại"
        )
        private val ALL_HISTORY_STATUSES = COMPLETED_STATUSES + FAILED_STATUSES
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_kitchen_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        orderViewModel = ViewModelProvider(requireActivity())[OrderViewModel::class.java]

        rvHistoryOrders = view.findViewById(R.id.rvHistoryOrders)
        rvHistoryOrders.layoutManager = LinearLayoutManager(requireContext())

        tvEmptyHistory = view.findViewById(R.id.tvEmptyHistory)
        tvSelectedTime = view.findViewById(R.id.tvSelectedTime)
        tvTabCompleted = view.findViewById(R.id.tvTabCompleted)
        tvTabAllShifts = view.findViewById(R.id.tvTabAllShifts)
        tvSummaryDetail = view.findViewById(R.id.tvSummaryDetail)

        todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        tvSelectedTime?.text = "$todayStr • Tất cả ca"

        view.findViewById<ImageView>(R.id.ivBack)?.setOnClickListener {
            if (!findNavController().popBackStack()) {
                requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav)?.selectedItemId =
                    R.id.kitchenWorkFragment
            }
        }

        view.findViewById<CardView>(R.id.cvTimePicker)?.setOnClickListener { showShiftFilterDialog() }

        tvTabCompleted?.setOnClickListener {
            isCompletedOnlyTab = true
            updateTabStyle()
            renderHistory()
        }

        tvTabAllShifts?.setOnClickListener {
            isCompletedOnlyTab = false
            updateTabStyle()
            renderHistory()
        }

        orderViewModel.allOrders.observe(viewLifecycleOwner) { entities ->
            allHistoryEntities = entities.filter { it.status in ALL_HISTORY_STATUSES }

            val completedCount = allHistoryEntities.count { it.status in COMPLETED_STATUSES }
            val allCount = allHistoryEntities.size

            tvTabCompleted?.text = "Hoàn tất ($completedCount)"
            tvTabAllShifts?.text = "Tất cả đơn ($allCount)"

            updateTabStyle()
            renderHistory()

            val rate = if (allCount > 0) (completedCount * 100) / allCount else 0
            view.findViewById<TextView>(R.id.tvSummaryTitle)?.text = "$rate% hoàn tất đúng tiến độ"
            view.findViewById<ProgressBar>(R.id.pbKitchenPerformance)?.progress = rate
            view.findViewById<TextView>(R.id.tvSummaryDetail)?.text = if (allCount > 0) {
                "$completedCount/$allCount đơn giao thành công • ${if (rate >= 80) "Đạt chuẩn ca bếp" else "Có đơn giao thất bại"}"
            } else {
                "Chưa có đơn hàng nào trong ca."
            }
        }
    }

    private fun updateTabStyle() {
        val activeText = Color.parseColor("#186744")
        val inactiveText = Color.parseColor("#9E9E9E")
        val activeBg = Color.parseColor("#E8F5E9")

        if (isCompletedOnlyTab) {
            tvTabCompleted?.setTextColor(activeText)
            tvTabCompleted?.setTypeface(null, Typeface.BOLD)
            tvTabCompleted?.setBackgroundColor(activeBg)

            tvTabAllShifts?.setTextColor(inactiveText)
            tvTabAllShifts?.setTypeface(null, Typeface.NORMAL)
            tvTabAllShifts?.setBackgroundColor(Color.TRANSPARENT)
        } else {
            tvTabAllShifts?.setTextColor(activeText)
            tvTabAllShifts?.setTypeface(null, Typeface.BOLD)
            tvTabAllShifts?.setBackgroundColor(activeBg)

            tvTabCompleted?.setTextColor(inactiveText)
            tvTabCompleted?.setTypeface(null, Typeface.NORMAL)
            tvTabCompleted?.setBackgroundColor(Color.TRANSPARENT)
        }
    }

    private fun renderHistory() {
        val baseList = if (isCompletedOnlyTab) {
            allHistoryEntities.filter { it.status in COMPLETED_STATUSES }
        } else {
            allHistoryEntities
        }

        val filtered = baseList.filter {
            selectedSlot == null || it.deliverySlot == selectedSlot
        }

        tvSummaryDetail?.text = if (filtered.isEmpty()) {
            "Chưa có đơn hàng trong mục đang chọn."
        } else {
            val doneNum = filtered.count { it.status in COMPLETED_STATUSES }
            "${filtered.size} đơn trong danh sách ($doneNum hoàn tất thành công)."
        }

        if (filtered.isEmpty()) {
            tvEmptyHistory?.visibility = View.VISIBLE
            rvHistoryOrders.visibility = View.GONE
        } else {
            tvEmptyHistory?.visibility = View.GONE
            rvHistoryOrders.visibility = View.VISIBLE
        }

        val historyOrders = filtered.map { entity ->
            KitchenOrder(
                id = entity.orderCode,
                status = entity.status,
                deadline = entity.deliverySlot,
                content = entity.itemsSummary.replace("\n", " • "),
                hasNote = false
            )
        }

        rvHistoryOrders.adapter = KitchenOrderAdapter(historyOrders) { order ->
            val args = Bundle().apply { putString("ORDER_CODE", order.id) }
            findNavController().navigate(R.id.kitchenOrderDetailFragment, args)
        }
    }

    private fun showShiftFilterDialog() {
        val slots = allHistoryEntities.map { it.deliverySlot }.distinct().filter { it.isNotBlank() }
        val options = arrayOf("Tất cả ca") + slots.toTypedArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Chọn ca / khung giờ")
            .setItems(options) { _, which ->
                if (which == 0) {
                    selectedSlot = null
                    tvSelectedTime?.text = "$todayStr • Tất cả ca"
                } else {
                    selectedSlot = options[which]
                    tvSelectedTime?.text = "$todayStr • ${options[which]}"
                }
                renderHistory()
            }
            .show()
    }
}
