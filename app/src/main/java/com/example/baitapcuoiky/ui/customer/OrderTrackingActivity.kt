package com.example.baitapcuoiky.ui.customer

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.viewmodel.OrderViewModel
import com.google.android.material.button.MaterialButton

class OrderTrackingActivity : AppCompatActivity() {

    private val orderViewModel: OrderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_tracking)

        val orderCode = intent.getStringExtra("ORDER_CODE") ?: "#NM10248"
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        orderViewModel.getOrderByCode(orderCode).observe(this) { order ->
            if (order != null) {
                findViewById<TextView>(R.id.tvTrackOrderSub).text = "${order.orderCode} • ${order.dateTime}"
                findViewById<TextView>(R.id.tvEstimatedSlot).text = "Dự kiến ${order.deliverySlot}"
                findViewById<TextView>(R.id.tvStatusSub).text = "${order.status} • Tổng ${CustomerStore.formatMoney(order.totalAmount)}"
                findViewById<TextView>(R.id.tvTrackItems).text = order.itemsSummary.replace("\n", " • ")
                findViewById<TextView>(R.id.tvTrackAddress).text = order.address

                if (order.status == "Đã giao thành công") {
                    findViewById<TextView>(R.id.tvTrackHeading).text = "Đơn hàng đã giao thành công"
                    findViewById<ImageView>(R.id.icStep4).setImageResource(R.drawable.ic_circle_check)
                    findViewById<ImageView>(R.id.icStep5).setImageResource(R.drawable.ic_circle_check)
                }
            }
        }

        findViewById<MaterialButton>(R.id.btnSupportOrder).setOnClickListener {
            Toast.makeText(this, "Tổng đài hỗ trợ NutriMeal: 1900 1234", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialButton>(R.id.btnConfirmReceived).setOnClickListener {
            orderViewModel.updateOrderStatus(orderCode, "Đã giao thành công")
            Toast.makeText(this, "Cảm ơn bạn đã xác nhận nhận món!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
