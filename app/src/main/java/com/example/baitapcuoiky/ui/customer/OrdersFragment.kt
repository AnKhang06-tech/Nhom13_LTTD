package com.example.baitapcuoiky.ui.customer

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.baitapcuoiky.MainActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.DishEntity
import com.example.baitapcuoiky.data.local.entity.OrderEntity
import com.example.baitapcuoiky.data.local.entity.toEntity
import com.example.baitapcuoiky.viewmodel.CartViewModel
import com.example.baitapcuoiky.viewmodel.DishViewModel
import com.example.baitapcuoiky.viewmodel.OrderViewModel
import com.google.android.material.button.MaterialButton

class OrdersFragment : Fragment() {

    private var selectedFilter = "Tất cả"
    private var currentOrders: List<OrderEntity> = emptyList()
    private var currentDishes: List<DishEntity> = emptyList()

    private lateinit var orderViewModel: OrderViewModel
    private lateinit var cartViewModel: CartViewModel
    private lateinit var dishViewModel: DishViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_orders, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        orderViewModel = ViewModelProvider(requireActivity())[OrderViewModel::class.java]
        cartViewModel = ViewModelProvider(requireActivity())[CartViewModel::class.java]
        dishViewModel = ViewModelProvider(requireActivity())[DishViewModel::class.java]

        view.findViewById<MaterialButton>(R.id.btnExploreFromEmptyOrder).setOnClickListener {
            (activity as? MainActivity)?.openTab(R.id.nav_menu)
        }

        renderFilterTabs(view)
        dishViewModel.allDishes.observe(viewLifecycleOwner) { dishes ->
            currentDishes = dishes
        }
        orderViewModel.allOrders.observe(viewLifecycleOwner) { orders ->
            currentOrders = orders
            renderOrdersList(view)
        }
    }

    private fun renderFilterTabs(root: View) {
        val tabRow = root.findViewById<LinearLayout>(R.id.rowOrderTabs)
        tabRow.removeAllViews()
        val tabs = listOf("Tất cả", "Đang xử lý", "Hoàn thành", "Đã hủy")

        tabs.forEach { tab ->
            val tv = TextView(requireContext()).apply {
                text = if (tab == selectedFilter) "$tab ✓" else tab
                textSize = 12f
                setPadding(32, 16, 32, 16)
                setTextColor(if (tab == selectedFilter) 0xFF1B5E3A.toInt() else 0xFF4E5D55.toInt())
                setBackgroundResource(if (tab == selectedFilter) R.drawable.bg_banner_mint else R.drawable.bg_white_button)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = 16 }
                setOnClickListener {
                    selectedFilter = tab
                    renderFilterTabs(root)
                    renderOrdersList(root)
                }
            }
            tabRow.addView(tv)
        }
    }

    private fun renderOrdersList(root: View) {
        val container = root.findViewById<LinearLayout>(R.id.containerOrderCards)
        val scroll = root.findViewById<View>(R.id.scrollOrders)
        val empty = root.findViewById<View>(R.id.layoutEmptyOrders)

        val filtered = currentOrders.filter { order ->
            when (selectedFilter) {
                "Đang xử lý" -> order.status in listOf("Đang chế biến", "Chờ chế biến", "Đang chuẩn bị", "Chờ giao hàng", "Đang giao")
                "Hoàn thành" -> order.status == "Đã giao thành công"
                "Đã hủy" -> order.status == "Đã hủy" || order.status == "Giao thất bại"
                else -> true
            }
        }

        container.removeAllViews()
        if (filtered.isEmpty()) {
            scroll.visibility = View.GONE
            empty.visibility = View.VISIBLE
            root.findViewById<TextView>(R.id.tvEmptyOrderTitle).text = "Không có đơn ở mục $selectedFilter"
            return
        }

        scroll.visibility = View.VISIBLE
        empty.visibility = View.GONE

        filtered.forEach { order ->
            val card = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundResource(R.drawable.bg_white_button)
                setPadding(34, 30, 34, 30)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 24 }
                setOnClickListener {
                    val intent = Intent(requireContext(), OrderTrackingActivity::class.java)
                    intent.putExtra("ORDER_CODE", order.orderCode)
                    startActivity(intent)
                }
            }

            // Hàng 1: Mã đơn + Badge trạng thái
            val topRow = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val tvCode = TextView(requireContext()).apply {
                text = order.orderCode
                textSize = 15f
                setTextColor(0xFF18241E.toInt())
                setTypeface(null, android.graphics.Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val tvBadge = TextView(requireContext()).apply {
                text = order.status
                textSize = 11f
                setPadding(20, 8, 20, 8)
                val isDone = order.status == "Đã giao thành công"
                val isFail = order.status == "Đã hủy" || order.status == "Giao thất bại"
                setBackgroundResource(
                    when {
                        isDone -> R.drawable.bg_banner_mint
                        isFail -> R.drawable.bg_banner_error
                        else -> R.drawable.bg_badge_orange_soft
                    }
                )
                setTextColor(
                    when {
                        isDone -> 0xFF1B5E3A.toInt()
                        isFail -> 0xFFB91C1C.toInt()
                        else -> 0xFFB45309.toInt()
                    }
                )
            }
            topRow.addView(tvCode)
            topRow.addView(tvBadge)

            val tvDate = TextView(requireContext()).apply {
                text = "${order.dateTime} • Khung giờ ${order.deliverySlot}"
                textSize = 12f
                setTextColor(0xFF5B6B62.toInt())
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = 8 }
            }

            val tvItems = TextView(requireContext()).apply {
                text = order.itemsSummary
                textSize = 13f
                setTextColor(0xFF18241E.toInt())
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = 14 }
            }

            // Hàng cuối: Tổng tiền + Xem chi tiết / Đặt lại đơn
            val bottomRow = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = 16 }
            }
            val tvTotal = TextView(requireContext()).apply {
                text = CustomerStore.formatMoney(order.totalAmount)
                textSize = 15f
                setTextColor(0xFF18241E.toInt())
                setTypeface(null, android.graphics.Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val tvAction = TextView(requireContext()).apply {
                text = if (order.status == "Đã giao thành công") "Đặt lại đơn →" else "Xem chi tiết →"
                textSize = 13f
                setTextColor(0xFF1B5E3A.toInt())
                setTypeface(null, android.graphics.Typeface.BOLD)
                setOnClickListener {
                    if (order.status == "Đã giao thành công") {
                        val matched = currentDishes.filter { dish ->
                            order.itemsSummary.contains(dish.name, ignoreCase = true)
                        }.ifEmpty {
                            listOf(currentDishes.firstOrNull() ?: CustomerStore.allDishes[0].toEntity())
                        }
                        matched.forEach { cartViewModel.addDishToCart(it) }
                        Toast.makeText(requireContext(), "Đã thêm ${matched.size} món từ đơn vào giỏ hàng!", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(requireContext(), CartActivity::class.java))
                    } else {
                        val intent = Intent(requireContext(), OrderTrackingActivity::class.java)
                        intent.putExtra("ORDER_CODE", order.orderCode)
                        startActivity(intent)
                    }
                }
            }
            bottomRow.addView(tvTotal)
            bottomRow.addView(tvAction)

            card.addView(topRow)
            card.addView(tvDate)
            card.addView(tvItems)
            card.addView(bottomRow)
            container.addView(card)
        }
    }
}
