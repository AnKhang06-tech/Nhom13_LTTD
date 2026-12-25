package com.example.baitapcuoiky.ui.delivery

import android.app.AlertDialog
import android.content.Context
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
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.OrderEntity
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.OrderViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DeliveryWorkFragment : Fragment() {

    private lateinit var orderViewModel: OrderViewModel
    private lateinit var rvOrders: RecyclerView
    private var tvEmptyDelivery: TextView? = null

    private var cardWaiting: CardView? = null
    private var cardDelivering: CardView? = null
    private var cardDelivered: CardView? = null

    private var tabWorkWaiting: TextView? = null
    private var tabWorkDelivering: TextView? = null
    private var tabWorkDone: TextView? = null

    private var tvCountWaiting: TextView? = null
    private var tvCountDelivering: TextView? = null
    private var tvCountDelivered: TextView? = null

    private var allEntities: List<OrderEntity> = emptyList()
    private var currentFilter = "WAITING"

    companion object {
        private var lastSelectedFilter = "WAITING"
        private val WAITING_STATUSES = listOf("Chờ giao hàng", "Đã hoàn tất", "Chờ nhận", "Sẵn sàng giao", "Đang chế biến")
        private val DELIVERING_STATUSES = listOf("Đang giao", "Đang giao hàng")
        private val DELIVERED_STATUSES = listOf("Đã giao thành công", "Đã giao", "Hoàn thành")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_delivery_work, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentFilter = savedInstanceState?.getString("KEY_CURRENT_FILTER", lastSelectedFilter) ?: lastSelectedFilter

        orderViewModel = ViewModelProvider(requireActivity())[OrderViewModel::class.java]

        rvOrders = view.findViewById<RecyclerView>(R.id.rvDeliveryOrders)
        rvOrders.layoutManager = LinearLayoutManager(requireContext())
        tvEmptyDelivery = view.findViewById<TextView>(R.id.tvEmptyDelivery)

        cardWaiting = view.findViewById<CardView>(R.id.cardWaiting)
        cardDelivering = view.findViewById<CardView>(R.id.cardDelivering)
        cardDelivered = view.findViewById<CardView>(R.id.cardDelivered)

        tabWorkWaiting = view.findViewById<TextView>(R.id.tabWorkWaiting)
        tabWorkDelivering = view.findViewById<TextView>(R.id.tabWorkDelivering)
        tabWorkDone = view.findViewById<TextView>(R.id.tabWorkDone)

        tvCountWaiting = view.findViewById<TextView>(R.id.tvCountWaiting)
        tvCountDelivering = view.findViewById<TextView>(R.id.tvCountDelivering)
        tvCountDelivered = view.findViewById<TextView>(R.id.tvCountDelivered)

        val prefs = requireContext().getSharedPreferences("delivery_profile_prefs", Context.MODE_PRIVATE)
        val fullName = prefs.getString("full_name", "Nguyễn Phú Huy") ?: "Nguyễn Phú Huy"
        val firstName = fullName.trim().split(" ").lastOrNull() ?: "Huy"
        view.findViewById<TextView>(R.id.tvDeliveryGreeting)?.text = "Chào $firstName, giao an tâm"

        val todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        view.findViewById<TextView>(R.id.tvDeliveryDate)?.text = "$todayStr • Ca 09:00–18:00"

        loadWeatherBanner(view)

        view.findViewById<ImageView>(R.id.ivWorkBell)?.setOnClickListener {
            val waitingCount = allEntities.count { it.status in WAITING_STATUSES }
            val deliveringCount = allEntities.count { it.status in DELIVERING_STATUSES }
            AlertDialog.Builder(requireContext())
                .setTitle("Thông báo giao hàng")
                .setMessage("Hiện có $waitingCount đơn đang chờ nhận tại bếp và $deliveringCount đơn đang trên đường giao.")
                .setPositiveButton("Đóng", null)
                .show()
        }

        val selectFilter: (String) -> Unit = { filter ->
            currentFilter = filter
            lastSelectedFilter = filter
            updateFilterStyles()
            renderFilteredDeliveries()
        }

        cardWaiting?.setOnClickListener { selectFilter("WAITING") }
        tabWorkWaiting?.setOnClickListener { selectFilter("WAITING") }

        cardDelivering?.setOnClickListener { selectFilter("DELIVERING") }
        tabWorkDelivering?.setOnClickListener { selectFilter("DELIVERING") }

        cardDelivered?.setOnClickListener { selectFilter("DELIVERED") }
        tabWorkDone?.setOnClickListener { selectFilter("DELIVERED") }

        updateFilterStyles()

        orderViewModel.allOrders.observe(viewLifecycleOwner) { entities ->
            allEntities = entities

            tvCountWaiting?.text = entities.count { it.status in WAITING_STATUSES }.toString()
            tvCountDelivering?.text = entities.count { it.status in DELIVERING_STATUSES }.toString()
            tvCountDelivered?.text = entities.count { it.status in DELIVERED_STATUSES }.toString()

            updateFilterStyles()
            renderFilteredDeliveries()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("KEY_CURRENT_FILTER", currentFilter)
    }

    private fun loadWeatherBanner(view: View) {
        val cardBanner = view.findViewById<CardView>(R.id.cardWeatherBanner) ?: return
        val tvTitle = view.findViewById<TextView>(R.id.tvWeatherTitle) ?: return
        val tvAdvice = view.findViewById<TextView>(R.id.tvWeatherAdvice) ?: return

        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            try {
                val apiUrl =
                    "https://api.open-meteo.com/v1/forecast?latitude=10.7769&longitude=106.7009&current=temperature_2m,weather_code&timezone=Asia%2FHo_Chi_Minh"
                val response = URL(apiUrl).readText()
                val current = JSONObject(response).getJSONObject("current")
                val temp = current.getDouble("temperature_2m")
                val code = current.getInt("weather_code")

                val rainCodes = setOf(51, 53, 55, 61, 63, 65, 80, 81, 82, 95, 96, 99)

                withContext(Dispatchers.Main) {
                    when {
                        code in rainCodes -> {
                            cardBanner.setCardBackgroundColor(Color.parseColor("#E3F2FD"))
                            tvTitle.setTextColor(Color.parseColor("#1565C0"))
                            tvAdvice.setTextColor(Color.parseColor("#1976D2"))
                            tvTitle.text = "🌧️ Trời đang mưa (${temp}°C)"
                            tvAdvice.text = "Nhớ bọc áo mưa chống thấm cho túi giữ nhiệt và chạy chậm an toàn."
                        }
                        temp >= 33.0 -> {
                            cardBanner.setCardBackgroundColor(Color.parseColor("#FFF3E0"))
                            tvTitle.setTextColor(Color.parseColor("#E65100"))
                            tvAdvice.setTextColor(Color.parseColor("#EF6C00"))
                            tvTitle.text = "☀️ Nắng nóng (${temp}°C)"
                            tvAdvice.text = "Đóng kín khóa túi giữ nhiệt để tránh ảnh hưởng chất lượng suất ăn."
                        }
                        else -> {
                            cardBanner.setCardBackgroundColor(Color.parseColor("#E8F5E9"))
                            tvTitle.setTextColor(Color.parseColor("#186744"))
                            tvAdvice.setTextColor(Color.parseColor("#2E7D32"))
                            tvTitle.text = "⛅ Thời tiết thuận lợi (${temp}°C)"
                            tvAdvice.text = "Điều kiện lý tưởng để giao đơn đúng khung giờ dinh dưỡng."
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    tvTitle.text = "⛅ Chế độ giao hàng tiêu chuẩn"
                    tvAdvice.text = "Luôn kiểm tra kỹ niêm phong hộp cơm và túi giữ nhiệt."
                }
            }
        }
    }

    private fun updateFilterStyles() {
        val activeBg = Color.parseColor("#E6F4EA")
        val whiteBg = Color.parseColor("#FFFFFF")
        val activeText = Color.parseColor("#186744")
        val inactiveText = Color.parseColor("#757575")

        cardWaiting?.setCardBackgroundColor(if (currentFilter == "WAITING") activeBg else whiteBg)
        cardDelivering?.setCardBackgroundColor(if (currentFilter == "DELIVERING") activeBg else whiteBg)
        cardDelivered?.setCardBackgroundColor(if (currentFilter == "DELIVERED") activeBg else whiteBg)

        tabWorkWaiting?.text = if (currentFilter == "WAITING") "Chờ nhận ✓" else "Chờ nhận"
        tabWorkWaiting?.setTextColor(if (currentFilter == "WAITING") activeText else inactiveText)
        tabWorkWaiting?.setTypeface(null, if (currentFilter == "WAITING") Typeface.BOLD else Typeface.NORMAL)
        tabWorkWaiting?.setBackgroundColor(if (currentFilter == "WAITING") activeBg else Color.TRANSPARENT)

        tabWorkDelivering?.text = if (currentFilter == "DELIVERING") "Đang giao ✓" else "Đang giao"
        tabWorkDelivering?.setTextColor(if (currentFilter == "DELIVERING") activeText else inactiveText)
        tabWorkDelivering?.setTypeface(null, if (currentFilter == "DELIVERING") Typeface.BOLD else Typeface.NORMAL)
        tabWorkDelivering?.setBackgroundColor(if (currentFilter == "DELIVERING") activeBg else Color.TRANSPARENT)

        tabWorkDone?.text = if (currentFilter == "DELIVERED") "Hoàn tất ✓" else "Hoàn tất"
        tabWorkDone?.setTextColor(if (currentFilter == "DELIVERED") activeText else inactiveText)
        tabWorkDone?.setTypeface(null, if (currentFilter == "DELIVERED") Typeface.BOLD else Typeface.NORMAL)
        tabWorkDone?.setBackgroundColor(if (currentFilter == "DELIVERED") activeBg else Color.TRANSPARENT)
    }

    private fun renderFilteredDeliveries() {
        val targetStatuses = when (currentFilter) {
            "DELIVERING" -> DELIVERING_STATUSES
            "DELIVERED" -> DELIVERED_STATUSES
            else -> WAITING_STATUSES
        }

        val filteredList = allEntities
            .filter { it.status in targetStatuses }
            .map { entity ->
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

        if (filteredList.isEmpty()) {
            tvEmptyDelivery?.visibility = View.VISIBLE
            rvOrders.visibility = View.GONE
        } else {
            tvEmptyDelivery?.visibility = View.GONE
            rvOrders.visibility = View.VISIBLE
        }

        rvOrders.adapter = DeliveryOrderAdapter(filteredList) { order ->
            val args = Bundle().apply { putString("ORDER_CODE", order.id) }
            findNavController().navigate(R.id.action_work_to_detail, args)
        }
    }
}
