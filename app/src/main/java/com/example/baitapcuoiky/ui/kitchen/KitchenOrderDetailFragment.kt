package com.example.baitapcuoiky.ui.kitchen

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.viewmodel.OrderViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.widget.Toast

class KitchenOrderDetailFragment : Fragment() {

    companion object {
        private val DONE_STATUSES = listOf(
            "Chờ giao hàng", "Đã hoàn tất", "Đang giao", "Đã giao thành công",
            "Đã xong", "Chờ giao", "Sẵn sàng giao", "Đã giao", "Hoàn thành", "Đã hủy"
        )
        private val COOKING_STATUSES = listOf("Đang làm", "Đang chế biến", "Đang nấu")
        private val VALID_STATUSES = listOf("Đã đặt", "Đang chuẩn bị", "Đã giao", "Đã hủy")
    }

    private var currentStep = 0
    private lateinit var orderViewModel: OrderViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_kitchen_order_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        orderViewModel = ViewModelProvider(requireActivity())[OrderViewModel::class.java]
        val orderCode = arguments?.getString("ORDER_CODE") ?: "#NM10248"

        val tvKitchenOrderCode = view.findViewById<TextView>(R.id.tvKitchenOrderCode)
        val tvKitchenOrderMeta = view.findViewById<TextView>(R.id.tvKitchenOrderMeta)
        val tvKitchenDeadline = view.findViewById<TextView>(R.id.tvKitchenDeadline)
        val tvOrderStatus = view.findViewById<TextView>(R.id.tvOrderStatus)
        val tvDish1Title = view.findViewById<TextView>(R.id.tvDish1Title)
        val tvDish1Sub = view.findViewById<TextView>(R.id.tvDish1Sub)
        val tvDish1Status = view.findViewById<TextView>(R.id.tvDish1Status)
        val cardDish2 = view.findViewById<View>(R.id.cardKitchenDish2)
        val tvDish2Title = view.findViewById<TextView>(R.id.tvDish2Title)
        val tvDish2Sub = view.findViewById<TextView>(R.id.tvDish2Sub)
        val tvDish2Status = view.findViewById<TextView>(R.id.tvDish2Status)
        val tvKitchenNote = view.findViewById<TextView>(R.id.tvKitchenNote)
        val cbCheck1 = view.findViewById<CheckBox>(R.id.cbCheck1)
        val cbCheck2 = view.findViewById<CheckBox>(R.id.cbCheck2)
        val cbCheck3 = view.findViewById<CheckBox>(R.id.cbCheck3)
        val tvCompletedTime = view.findViewById<TextView>(R.id.tvCompletedTime)
        val btnAction = view.findViewById<Button>(R.id.btnAction)

        view.findViewById<ImageView>(R.id.ivBack)?.setOnClickListener {
            findNavController().popBackStack()
        }

        orderViewModel.getOrderByCode(orderCode).observe(viewLifecycleOwner) { order ->
            if (order != null) {
                tvKitchenOrderCode?.text = order.orderCode
                tvKitchenOrderMeta?.text = "${order.customerName} • Nhận ${order.deliverySlot}"
                tvKitchenDeadline?.text = "Khung giờ ${order.deliverySlot}"
                tvOrderStatus?.text = order.status

                val (textColor, bgColor) = when (order.status) {
                    "Đã đặt", "Chờ làm", "Chờ chế biến", "Chờ xác nhận", "Mới đặt" ->
                        android.graphics.Color.parseColor("#E65100") to android.graphics.Color.parseColor("#FFF3E0")
                    "Đang chuẩn bị", "Đang làm", "Đang chế biến", "Đang nấu" ->
                        android.graphics.Color.parseColor("#1565C0") to android.graphics.Color.parseColor("#E3F2FD")
                    "Đã hủy", "Giao thất bại" ->
                        android.graphics.Color.parseColor("#C5221F") to android.graphics.Color.parseColor("#FCE8E6")
                    else ->
                        android.graphics.Color.parseColor("#186744") to android.graphics.Color.parseColor("#E8F5E9")
                }
                tvOrderStatus.setTextColor(textColor)
                tvOrderStatus.setBackgroundColor(bgColor)

                tvOrderStatus.setOnClickListener {
                    showUpdateStatusDialog(order.orderCode, order.status)
                }

                tvKitchenNote?.text = order.note.ifEmpty { "Chuẩn bị đúng khẩu phần, đóng gói kín." }

                val lines = order.itemsSummary.split("\n").filter { it.isNotBlank() }
                if (lines.isNotEmpty()) {
                    tvDish1Title?.text = lines[0]
                    tvDish1Sub?.text = "Khẩu phần theo đơn ${order.orderCode}"
                }
                if (lines.size >= 2) {
                    cardDish2?.visibility = View.VISIBLE
                    tvDish2Title?.text = lines.drop(1).joinToString(" • ")
                    tvDish2Sub?.text = "Kèm đơn ${order.orderCode}"
                } else {
                    cardDish2?.visibility = View.GONE
                }

                when {
                    order.status in DONE_STATUSES -> {
                        currentStep = 2
                        tvDish1Status?.text = "Đã đóng gói"
                        tvDish2Status?.text = "Đã đóng gói"
                        cbCheck1?.isChecked = true
                        cbCheck2?.isChecked = true
                        cbCheck3?.isChecked = true
                        cbCheck1?.isEnabled = false
                        cbCheck2?.isEnabled = false
                        cbCheck3?.isEnabled = false
                        btnAction?.text = "Đã hoàn tất (Quay lại)"
                    }
                    order.status in COOKING_STATUSES -> {
                        currentStep = 1
                        tvDish1Status?.text = "Đang nấu"
                        tvDish2Status?.text = "Đang nấu"
                        btnAction?.text = "Hoàn thành món ăn"
                    }
                    else -> {
                        currentStep = 0
                        tvDish1Status?.text = "Chờ bắt đầu"
                        tvDish2Status?.text = "Chờ bắt đầu"
                        btnAction?.text = "Bắt đầu chế biến"
                    }
                }
            }
        }

        btnAction?.setOnClickListener {
            when (currentStep) {
                0 -> {
                    tvOrderStatus?.text = "Đang chế biến"
                    tvDish1Status?.text = "Đang nấu"
                    tvDish2Status?.text = "Đang nấu"
                    btnAction.text = "Hoàn thành món ăn"
                    orderViewModel.updateOrderStatus(orderCode, "Đang chế biến")
                    currentStep = 1
                }
                1 -> {
                    AlertDialog.Builder(requireContext())
                        .setTitle("Xác nhận hoàn thành")
                        .setMessage("Xác nhận đã chế biến xong và đóng gói đơn $orderCode để chuyển cho bộ phận giao hàng?")
                        .setPositiveButton("Hoàn thành") { _, _ ->
                            tvOrderStatus?.text = "Chờ giao hàng"
                            tvDish1Status?.text = "Đã đóng gói"
                            tvDish2Status?.text = "Đã đóng gói"
                            cbCheck1?.isChecked = true
                            cbCheck2?.isChecked = true
                            cbCheck3?.isChecked = true

                            val timeNow = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                            tvCompletedTime?.text = "Hoàn tất lúc $timeNow"
                            tvCompletedTime?.visibility = View.VISIBLE

                            btnAction.text = "Đã bàn giao cho giao hàng"
                            orderViewModel.updateOrderStatus(orderCode, "Chờ giao hàng")
                            currentStep = 2
                        }
                        .setNegativeButton("Hủy", null)
                        .show()
                }
                2 -> {
                    findNavController().popBackStack()
                }
            }
        }
    }
    private fun isValidStatusTransition(current: String, next: String): Boolean {
        return when (current) {
            "Đã đặt", "Chờ làm", "Chờ chế biến", "Chờ xác nhận", "Mới đặt" ->
                next in listOf("Đang chuẩn bị", "Đã hủy")
            "Đang chuẩn bị", "Đang làm", "Đang chế biến", "Đang nấu" ->
                next in listOf("Đã giao", "Đã hủy")
            "Đã giao", "Đã giao thành công", "Đã hủy", "Giao thất bại" ->
                false
            else -> next in VALID_STATUSES
        }
    }

    private fun showUpdateStatusDialog(orderCode: String, currentStatus: String) {
        val options = VALID_STATUSES.toTypedArray()
        AlertDialog.Builder(requireContext())
            .setTitle("Cập nhật trạng thái đơn $orderCode")
            .setItems(options) { _, which ->
                val newStatus = options[which]
                if (newStatus == currentStatus) {
                    Toast.makeText(
                        requireContext(),
                        "Đơn đang ở trạng thái \"$newStatus\"",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setItems
                }
                if (!isValidStatusTransition(currentStatus, newStatus)) {
                    Toast.makeText(
                        requireContext(),
                        "Không thể chuyển từ \"$currentStatus\" sang \"$newStatus\"",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setItems
                }
                orderViewModel.updateOrderStatus(orderCode, newStatus)
                Toast.makeText(
                    requireContext(),
                    "Đã cập nhật trạng thái: $newStatus",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Đóng", null)
            .show()
    }
}
