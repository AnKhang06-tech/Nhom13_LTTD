package com.example.baitapcuoiky.ui.kitchen

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KitchenWorkFragment : Fragment() {

    private lateinit var orderViewModel: OrderViewModel
    private lateinit var rvOrders: RecyclerView

    private lateinit var tvCountPending: TextView
    private lateinit var tvCountCooking: TextView
    private lateinit var tvCountDone: TextView

    private lateinit var cardPending: CardView
    private lateinit var cardCooking: CardView
    private lateinit var cardDone: CardView

    private lateinit var tabPending: TextView
    private lateinit var tabCooking: TextView
    private lateinit var tabDone: TextView
    private lateinit var tvFilterSlot: TextView
    private lateinit var tvEmptyState: TextView

    private var allEntities: List<OrderEntity> = emptyList()
    private var currentTab = TAB_COOKING
    private var selectedSlot: String? = null

    companion object {
        private const val TAB_PENDING = 0
        private const val TAB_COOKING = 1
        private const val TAB_DONE = 2

        private val PENDING_STATUSES = listOf("Chờ chế biến", "Chờ xác nhận", "Mới đặt")
        private val COOKING_STATUSES = listOf("Đang chế biến", "Đang chuẩn bị", "Đang nấu")
        private val DONE_STATUSES = listOf(
            "Chờ giao hàng", "Đã hoàn tất", "Đang giao", "Đã giao thành công",
            "Đã xong", "Chờ giao", "Sẵn sàng giao", "Đã giao", "Hoàn thành"
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_kitchen_work, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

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
        val viewNotifDot = view.findViewById<View>(R.id.viewNotifDot)

        rvOrders = view.findViewById(R.id.rvOrders)
        rvOrders.layoutManager = LinearLayoutManager(requireContext())
        tvEmptyState = view.findViewById(R.id.tvEmptyState)
        // 1. Ngày giờ hiện tại
        val now = SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.getDefault()).format(Date())
        tvCaSub.text = "Bếp Quận 1 • $now"

        // 2. Chuyển tab
        val selectPending = View.OnClickListener { switchTab(TAB_PENDING) }
        val selectCooking = View.OnClickListener { switchTab(TAB_COOKING) }
        val selectDone = View.OnClickListener { switchTab(TAB_DONE) }

        tabPending.setOnClickListener(selectPending)
        cardPending.setOnClickListener(selectPending)

        tabCooking.setOnClickListener(selectCooking)
        cardCooking.setOnClickListener(selectCooking)

        tabDone.setOnClickListener(selectDone)
        cardDone.setOnClickListener(selectDone)

        // 3. Lọc giờ giao & Chuông thông báo
        cvFilter.setOnClickListener { showSlotFilterDialog() }
        btnNotification.setOnClickListener { showNotificationsDialog() }

        // 4. Lắng nghe Room DB
        orderViewModel.allOrders.observe(viewLifecycleOwner) { entities ->
<<<<<<< HEAD
            val kitchenOrders = entities
                .filter { it.status in listOf("Đang chế biến", "Chờ chế biến", "Đang chuẩn bị") }
                .map { entity ->
                    KitchenOrder(
                        id = entity.orderCode,
                        status = entity.status,
                        deadline = "Hạn ${entity.deliverySlot}",
                        content = "${entity.customerName} • ${entity.itemsSummary.replace("\n", " • ")}",
                        hasNote = entity.note.isNotBlank() || entity.orderCode == "#NM10248"
                    )
                }

            rvOrders.adapter = KitchenOrderAdapter(kitchenOrders) { order ->
                val args = Bundle().apply { putString("ORDER_CODE", order.id) }
                findNavController().navigate(R.id.kitchenOrderDetailFragment, args)
            }
=======
            allEntities = entities

            val pendingCount = entities.count { it.status in PENDING_STATUSES }
            val cookingCount = entities.count { it.status in COOKING_STATUSES }
            val doneCount = entities.count { it.status in DONE_STATUSES }

            tvCountPending.text = String.format(Locale.getDefault(), "%02d", pendingCount)
            tvCountCooking.text = String.format(Locale.getDefault(), "%02d", cookingCount)
            tvCountDone.text = String.format(Locale.getDefault(), "%02d", doneCount)

            viewNotifDot.visibility = if (pendingCount > 0 || cookingCount > 0) View.VISIBLE else View.GONE

            updateTabUI()
            renderFilteredOrders()
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
        }
    }

    private fun switchTab(tab: Int) {
        currentTab = tab
        updateTabUI()
        renderFilteredOrders()
    }

    private fun updateTabUI() {
        val activeColor = Color.parseColor("#186744")
        val inactiveColor = Color.parseColor("#9E9E9E")
        val activeCardBg = Color.parseColor("#E8F5E9")
        val inactiveCardBg = Color.parseColor("#FFFFFF")

        val tabs = listOf(tabPending, tabCooking, tabDone)
        val cards = listOf(cardPending, cardCooking, cardDone)

        tabs.forEachIndexed { index, textView ->
            val isSelected = index == currentTab
            textView.setTextColor(if (isSelected) activeColor else inactiveColor)
            textView.setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
            cards[index].setCardBackgroundColor(if (isSelected) activeCardBg else inactiveCardBg)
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
            findNavController().navigate(
                R.id.kitchenOrderDetailFragment,
                bundleOf("ORDER_CODE" to order.id)
            )
        }
        if (kitchenOrders.isEmpty()) {
            tvEmptyState.visibility = View.VISIBLE
            rvOrders.visibility = View.GONE
        } else {
            tvEmptyState.visibility = View.GONE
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
                    tvFilterSlot.text = "Tất cả khung giờ"
                } else {
                    selectedSlot = options[which]
                    tvFilterSlot.text = options[which]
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