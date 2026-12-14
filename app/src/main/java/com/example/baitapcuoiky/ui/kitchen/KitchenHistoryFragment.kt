package com.example.baitapcuoiky.ui.kitchen

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
<<<<<<< HEAD
=======
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.os.bundleOf
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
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

class KitchenHistoryFragment : Fragment() {

    private lateinit var orderViewModel: OrderViewModel
    private lateinit var rvHistoryOrders: RecyclerView
    private lateinit var tvEmptyHistory: TextView
    private lateinit var tvSelectedTime: TextView
    private lateinit var tvTabCompleted: TextView
    private lateinit var tvTabAllShifts: TextView
    private lateinit var tvSummaryDetail: TextView

    private var completedEntities: List<OrderEntity> = emptyList()
    private var selectedSlot: String? = null
    private var todayStr: String = ""

    companion object {
        private val HISTORY_STATUSES = listOf(
            "Chờ giao hàng", "Đang giao", "Đã hoàn tất", "Đã giao thành công",
            "Đã xong", "Hoàn thành"
        )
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
        val cvTimePicker = view.findViewById<CardView>(R.id.cvTimePicker)

        todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        tvSelectedTime.text = "$todayStr • Tất cả ca"

        view.findViewById<ImageView>(R.id.ivBack)?.setOnClickListener {
            if (!findNavController().popBackStack()) {
                requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav)?.selectedItemId =
                    R.id.kitchenWorkFragment
            }
        }

        cvTimePicker.setOnClickListener { showShiftFilterDialog() }

        tvTabCompleted.setOnClickListener {
            updateTabStyle(isAllShifts = false)
            renderHistory()
        }

        tvTabAllShifts.setOnClickListener {
            selectedSlot = null
            tvSelectedTime.text = "$todayStr • Tất cả ca"
            updateTabStyle(isAllShifts = true)
            renderHistory()
        }

        orderViewModel.allOrders.observe(viewLifecycleOwner) { entities ->
<<<<<<< HEAD
            val historyOrders = entities
                .filter { it.status in listOf("Chờ giao hàng", "Đang giao", "Đã hoàn tất", "Đã giao thành công") }
                .map { entity ->
                    KitchenOrder(
                        id = entity.orderCode,
                        status = entity.status,
                        deadline = entity.deliverySlot,
                        content = "${entity.customerName} • ${entity.itemsSummary.replace("\n", " • ")}",
                        hasNote = false
                    )
                }
            rvHistoryOrders.adapter = KitchenOrderAdapter(historyOrders) { order ->
                val args = Bundle().apply { putString("ORDER_CODE", order.id) }
                findNavController().navigate(R.id.kitchenOrderDetailFragment, args)
            }
=======
            completedEntities = entities.filter { it.status in HISTORY_STATUSES }
            tvTabCompleted.text = "Hoàn tất (${completedEntities.size})"
            renderHistory()
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
        }
    }

    private fun updateTabStyle(isAllShifts: Boolean) {
        val activeText = Color.parseColor("#186744")
        val inactiveText = Color.parseColor("#9E9E9E")
        val activeBg = Color.parseColor("#E8F5E9")

        if (isAllShifts) {
            tvTabAllShifts.setTextColor(activeText)
            tvTabAllShifts.setTypeface(null, Typeface.BOLD)
            tvTabAllShifts.setBackgroundColor(activeBg)

            tvTabCompleted.setTextColor(inactiveText)
            tvTabCompleted.setTypeface(null, Typeface.NORMAL)
            tvTabCompleted.setBackgroundColor(Color.TRANSPARENT)
        } else {
            tvTabCompleted.setTextColor(activeText)
            tvTabCompleted.setTypeface(null, Typeface.BOLD)
            tvTabCompleted.setBackgroundColor(activeBg)

            tvTabAllShifts.setTextColor(inactiveText)
            tvTabAllShifts.setTypeface(null, Typeface.NORMAL)
            tvTabAllShifts.setBackgroundColor(Color.TRANSPARENT)
        }
    }

    private fun renderHistory() {
        val filtered = completedEntities.filter {
            selectedSlot == null || it.deliverySlot == selectedSlot
        }

        tvSummaryDetail.text = if (filtered.isEmpty()) {
            "Chưa có đơn hoàn tất trong mục đang chọn."
        } else {
            "${filtered.size} đơn hoàn tất • Thời gian trung bình 24 phút/đơn."
        }

        if (filtered.isEmpty()) {
            tvEmptyHistory.visibility = View.VISIBLE
            rvHistoryOrders.visibility = View.GONE
        } else {
            tvEmptyHistory.visibility = View.GONE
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
            findNavController().navigate(
                R.id.kitchenOrderDetailFragment,
                bundleOf("ORDER_CODE" to order.id)
            )
        }
    }

    private fun showShiftFilterDialog() {
        val slots = completedEntities.map { it.deliverySlot }.distinct().filter { it.isNotBlank() }
        val options = arrayOf("Tất cả ca") + slots.toTypedArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Chọn ca / khung giờ")
            .setItems(options) { _, which ->
                if (which == 0) {
                    selectedSlot = null
                    tvSelectedTime.text = "$todayStr • Tất cả ca"
                    updateTabStyle(isAllShifts = true)
                } else {
                    selectedSlot = options[which]
                    tvSelectedTime.text = "$todayStr • ${options[which]}"
                    updateTabStyle(isAllShifts = false)
                }
                renderHistory()
            }
            .show()
    }
}