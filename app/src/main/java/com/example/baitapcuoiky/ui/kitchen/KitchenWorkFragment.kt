package com.example.baitapcuoiky.ui.kitchen

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KitchenWorkFragment : Fragment() {

    companion object {
        private const val TAB_PENDING = 0
        private const val TAB_COOKING = 1
        private const val TAB_DONE = 2
        private var lastSelectedTab = TAB_PENDING

        private val PENDING_STATUSES = listOf("Đã đặt", "Chờ làm", "Chờ chế biến", "Chờ xác nhận", "Đang chuẩn bị", "Mới đặt")
        private val COOKING_STATUSES = listOf("Đang làm", "Đang chế biến", "Đang nấu")
        private val DONE_STATUSES = listOf(
            "Chờ giao hàng", "Đã hoàn tất", "Đang giao", "Đã giao thành công",
            "Đã xong", "Chờ giao", "Sẵn sàng giao", "Đã giao", "Hoàn thành"
        )
    }

    private lateinit var orderViewModel: OrderViewModel
    private lateinit var rvOrders: RecyclerView

    private var tvCountPending: TextView? = null
    private var tvCountCooking: TextView? = null
    private var tvCountDone: TextView? = null

    private var cardPending: CardView? = null
    private var cardCooking: CardView? = null
    private var cardDone: CardView? = null

    private var tabPending: TextView? = null
    private var tabCooking: TextView? = null
    private var tabDone: TextView? = null
    private var tvFilterSlot: TextView? = null
    private var tvEmptyState: TextView? = null

    private var allEntities: List<OrderEntity> = emptyList()
    private var currentTab: Int = TAB_PENDING
    private var selectedSlot: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_kitchen_work, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentTab = savedInstanceState?.getInt("KEY_CURRENT_TAB", lastSelectedTab) ?: lastSelectedTab

        orderViewModel = ViewModelProvider(requireActivity())[OrderViewModel::class.java]

        val tvCaSub = view.findViewById<TextView>(R.id.tvCaSub)
        tvCountPending = view.findViewById(R.id.tvCountPending)
        tvCountCooking = view.findViewById(R.id.tvCountCooking)
        tvCountDone = view.findViewById(R.id.tvCountDone)

        cardPending = view.findViewById(R.id.cardPending)
        cardCooking = view.findViewById(R.id.cardCooking)
        cardDone = view.findViewById(R.id.cardDone)

        tabPending = view.findViewById(R.id.tabPending)
        tabCooking = view.findViewById(R.id.tabCooking)
        tabDone = view.findViewById(R.id.tabDone)

        tvFilterSlot = view.findViewById(R.id.tvFilterSlot)
        val cvFilter = view.findViewById<CardView>(R.id.cvFilter)

        val btnNotification = view.findViewById<View>(R.id.btnNotification)

        rvOrders = view.findViewById(R.id.rvOrders)
        rvOrders.layoutManager = LinearLayoutManager(requireContext())
        tvEmptyState = view.findViewById(R.id.tvEmptyState)

        val now = SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.getDefault()).format(Date())
        tvCaSub?.text = "Bếp Quận 1 • $now"

        val selectPending = View.OnClickListener { switchTab(TAB_PENDING) }
        val selectCooking = View.OnClickListener { switchTab(TAB_COOKING) }
        val selectDone = View.OnClickListener { switchTab(TAB_DONE) }

        tabPending?.setOnClickListener(selectPending)
        cardPending?.setOnClickListener(selectPending)

        tabCooking?.setOnClickListener(selectCooking)
        cardCooking?.setOnClickListener(selectCooking)

        tabDone?.setOnClickListener(selectDone)
        cardDone?.setOnClickListener(selectDone)

        cvFilter?.setOnClickListener { showSlotFilterDialog() }
        btnNotification?.setOnClickListener { showNotificationsDialog() }

        updateTabUI()

        orderViewModel.allOrders.observe(viewLifecycleOwner) { entities ->
            allEntities = entities

            tvCountPending?.text = entities.count { it.status in PENDING_STATUSES }.toString()
            tvCountCooking?.text = entities.count { it.status in COOKING_STATUSES }.toString()
            tvCountDone?.text = entities.count { it.status in DONE_STATUSES }.toString()

            updateTabUI()
            renderFilteredOrders()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("KEY_CURRENT_TAB", currentTab)
    }

    private fun switchTab(tab: Int) {
        currentTab = tab
        lastSelectedTab = tab
        updateTabUI()
        renderFilteredOrders()
    }

    private fun updateTabUI() {
        val activeColor = Color.parseColor("#186744")
        val inactiveColor = Color.parseColor("#9E9E9E")
        val activeCardBg = Color.parseColor("#E8F5E9")
        val inactiveCardBg = Color.parseColor("#FFFFFF")

        val tabs: List<TextView?> = listOf(tabPending, tabCooking, tabDone)
        val cards: List<CardView?> = listOf(cardPending, cardCooking, cardDone)

        tabs.forEachIndexed { index, textView: TextView? ->
            if (textView != null) {
                val isSelected = index == currentTab
                textView.setTextColor(if (isSelected) activeColor else inactiveColor)
                textView.setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
                cards[index]?.setCardBackgroundColor(if (isSelected) activeCardBg else inactiveCardBg)
            }
        }
    }

    private fun renderFilteredOrders() {
        val targetStatuses = when (currentTab) {
            TAB_PENDING -> PENDING_STATUSES
            TAB_COOKING -> COOKING_STATUSES
            else -> DONE_STATUSES
        }

        val kitchenOrders = allEntities
            .filter { it.status in targetStatuses }
            .filter { selectedSlot == null || it.deliverySlot == selectedSlot }
            .map { entity ->
                KitchenOrder(
                    id = entity.orderCode,
                    status = entity.status,
                    deadline = "Hạn ${entity.deliverySlot}",
                    content = entity.itemsSummary.replace("\n", " • "),
                    hasNote = entity.orderCode == "#NM10248"
                )
            }

        rvOrders.adapter = KitchenOrderAdapter(kitchenOrders) { order ->
            val args = Bundle().apply { putString("ORDER_CODE", order.id) }
            findNavController().navigate(R.id.kitchenOrderDetailFragment, args)
        }
        if (kitchenOrders.isEmpty()) {
            tvEmptyState?.visibility = View.VISIBLE
            rvOrders.visibility = View.GONE
        } else {
            tvEmptyState?.visibility = View.GONE
            rvOrders.visibility = View.VISIBLE
        }
    }

    private fun showSlotFilterDialog() {
        val slots = allEntities.map { it.deliverySlot }.distinct().filter { it.isNotBlank() }
        val options = arrayOf("Tất cả khung giờ") + slots.toTypedArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Lọc theo khung giờ giao")
            .setItems(options) { _, which ->
                if (which == 0) {
                    selectedSlot = null
                    tvFilterSlot?.text = "Tất cả khung giờ"
                } else {
                    selectedSlot = options[which]
                    tvFilterSlot?.text = options[which]
                }
                renderFilteredOrders()
            }
            .show()
    }

    private fun showNotificationsDialog() {
        val notifications = mutableListOf<String>()

        val pendingOrders = allEntities.filter { it.status in PENDING_STATUSES }
        val cookingOrders = allEntities.filter { it.status in COOKING_STATUSES }

        pendingOrders.forEach { order ->
            notifications.add("🔔 Đơn mới ${order.orderCode} • Hạn giao ${order.deliverySlot}")
        }

        cookingOrders.forEach { order ->
            if (order.orderCode == "#NM10248") {
                notifications.add("⚠️ ${order.orderCode}: Dị ứng đậu phộng • Sốt để riêng")
            } else {
                notifications.add("🔥 Đang chế biến ${order.orderCode} • Hạn ${order.deliverySlot}")
            }
        }

        if (notifications.isEmpty()) {
            notifications.add("✅ Hiện tại không có thông báo mới. Bếp đã hoàn tất các đơn!")
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Thông báo bếp (${notifications.size})")
            .setItems(notifications.toTypedArray(), null)
            .setPositiveButton("Đóng", null)
            .show()
    }
}
