package com.example.baitapcuoiky.ui.customer

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.OrderEntity
import com.example.baitapcuoiky.viewmodel.OrderViewModel
import com.google.android.material.button.MaterialButton

class OrderTrackingActivity : AppCompatActivity() {

    private val orderViewModel: OrderViewModel by viewModels()
    private var currentOrder: OrderEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_tracking)

        val orderCode = intent.getStringExtra("ORDER_CODE") ?: "#NM10248"
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val btnSupport = findViewById<MaterialButton>(R.id.btnSupportOrder)
        val btnConfirm = findViewById<MaterialButton>(R.id.btnConfirmReceived)

        orderViewModel.getOrderByCode(orderCode).observe(this) { order ->
            currentOrder = order
            if (order == null) return@observe

            findViewById<TextView>(R.id.tvTrackOrderSub).text = "${order.orderCode} • ${order.dateTime}"
            findViewById<TextView>(R.id.tvEstimatedSlot).text = "Dự kiến ${order.deliverySlot}"
            findViewById<TextView>(R.id.tvStatusSub).text = "${order.status} • Tổng ${CustomerStore.formatMoney(order.totalAmount)}"
            findViewById<TextView>(R.id.tvTrackItems).text = order.itemsSummary.replace("\n", " • ")
            findViewById<TextView>(R.id.tvTrackAddress).text = order.address

            val icStep3 = findViewById<ImageView>(R.id.icStep3)
            val icStep4 = findViewById<ImageView>(R.id.icStep4)
            val icStep5 = findViewById<ImageView>(R.id.icStep5)
            val tvHeading = findViewById<TextView>(R.id.tvTrackHeading)
            val tvStep3Sub = findViewById<TextView>(R.id.tvStep3Sub)
            val tvStep4Sub = findViewById<TextView>(R.id.tvStep4Sub)
            val tvStep5Sub = findViewById<TextView>(R.id.tvStep5Sub)

            when (order.status) {
                "Chờ chế biến" -> {
                    tvHeading.text = "Đơn hàng đã được tiếp nhận"
                    icStep3.setImageResource(R.drawable.ic_clock)
                    icStep4.setImageResource(R.drawable.ic_clock)
                    icStep5.setImageResource(R.drawable.ic_clock)
                    tvStep3Sub.text = "Bếp chuẩn bị nhận đơn"
                    btnConfirm.isEnabled = false
                }
                "Đang chế biến", "Đang chuẩn bị" -> {
                    tvHeading.text = "Bữa ăn đang được chuẩn bị"
                    icStep3.setImageResource(R.drawable.ic_chef_hat)
                    icStep4.setImageResource(R.drawable.ic_clock)
                    icStep5.setImageResource(R.drawable.ic_clock)
                    tvStep3Sub.text = "Đang thực hiện tại bếp"
                    btnConfirm.isEnabled = true
                }
                "Chờ giao hàng", "Đã hoàn tất" -> {
                    tvHeading.text = "Món đã xong, chờ shipper nhận"
                    icStep3.setImageResource(R.drawable.ic_circle_check)
                    icStep4.setImageResource(R.drawable.ic_clock)
                    icStep5.setImageResource(R.drawable.ic_clock)
                    tvStep3Sub.text = "Đã nấu xong & đóng gói"
                    tvStep4Sub.text = "Đang chờ tài xế nhận đơn"
                    btnConfirm.isEnabled = true
                }
                "Đang giao" -> {
                    tvHeading.text = "Shipper đang trên đường giao"
                    icStep3.setImageResource(R.drawable.ic_circle_check)
                    icStep4.setImageResource(R.drawable.ic_circle_check)
                    icStep5.setImageResource(R.drawable.ic_clock)
                    tvStep3Sub.text = "Đã hoàn tất"
                    tvStep4Sub.text = "Tài xế đang di chuyển tới bạn"
                    btnConfirm.isEnabled = true
                }
                "Đã giao thành công" -> {
                    tvHeading.text = "Đơn hàng đã giao thành công"
                    icStep3.setImageResource(R.drawable.ic_circle_check)
                    icStep4.setImageResource(R.drawable.ic_circle_check)
                    icStep5.setImageResource(R.drawable.ic_circle_check)
                    tvStep3Sub.text = "Đã hoàn tất"
                    tvStep4Sub.text = "Đã giao tới địa chỉ"
                    tvStep5Sub.text = "Hoàn tất đơn hàng"
                    btnConfirm.text = "Đã nhận hàng ✓"
                    btnConfirm.isEnabled = false
                }
                "Đã hủy", "Giao thất bại" -> {
                    tvHeading.text = "Đơn hàng ${order.status.lowercase()}"
                    val reason = order.failReason.ifEmpty { "Đơn không tiếp tục xử lý" }
                    findViewById<TextView>(R.id.tvStatusSub).text = "${order.status} • $reason"
                    btnConfirm.isEnabled = false
                }
            }
        }

        btnSupport.setOnClickListener {
            val status = currentOrder?.status.orEmpty()
            if (status in listOf("Chờ chế biến", "Đang chế biến")) {
                AlertDialog.Builder(this)
                    .setTitle("Hỗ trợ đơn $orderCode")
                    .setItems(arrayOf("Gọi tổng đài NutriMeal (1900 1234)", "Hủy đơn hàng này")) { _, which ->
                        if (which == 0) {
                            Toast.makeText(this, "Tổng đài hỗ trợ NutriMeal: 1900 1234", Toast.LENGTH_SHORT).show()
                        } else {
                            orderViewModel.updateOrderStatus(orderCode, "Đã hủy")
                            Toast.makeText(this, "Đã hủy đơn $orderCode", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    }
                    .show()
            } else {
                Toast.makeText(this, "Tổng đài hỗ trợ NutriMeal: 1900 1234", Toast.LENGTH_SHORT).show()
            }
        }

        btnConfirm.setOnClickListener {
            orderViewModel.updateOrderStatus(orderCode, "Đã giao thành công")
            Toast.makeText(this, "Cảm ơn bạn đã xác nhận nhận món!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
