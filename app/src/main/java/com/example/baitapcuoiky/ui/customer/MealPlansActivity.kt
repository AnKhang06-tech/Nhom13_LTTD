package com.example.baitapcuoiky.ui.customer

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.OrderEntity
import com.example.baitapcuoiky.viewmodel.OrderViewModel
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MealPlansActivity : AppCompatActivity() {

    private var currentStep = 1
    private var selectedDays = 7
    private var selectedPrice = 455000
    private val orderViewModel: OrderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meal_plans)

        val step1 = findViewById<View>(R.id.stepSelectPlan)
        val step2 = findViewById<View>(R.id.stepCustomizePlan)
        val step3 = findViewById<View>(R.id.stepPlanSuccess)
        val tvHeader = findViewById<TextView>(R.id.tvHeaderTitle)

        fun showStep(step: Int) {
            currentStep = step
            step1.visibility = if (step == 1) View.VISIBLE else View.GONE
            step2.visibility = if (step == 2) View.VISIBLE else View.GONE
            step3.visibility = if (step == 3) View.VISIBLE else View.GONE
            tvHeader.text = when (step) {
                2 -> "Gói ăn theo cách của bạn"
                3 -> "Gói ăn đã được đăng ký"
                else -> "Gói ăn cho nhịp sống của bạn"
            }
        }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            if (currentStep == 2) showStep(1) else finish()
        }

        val spinnerSlot = findViewById<Spinner>(R.id.spinnerPlanSlot)
        spinnerSlot.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("11:30 – 11:45", "12:00 – 12:15", "18:00 – 18:15")
        )

        fun choosePlan(days: Int, price: Int) {
            selectedDays = days
            selectedPrice = price
            findViewById<TextView>(R.id.tvSelectedPlanName).text = "Gói $days ngày • $days bữa"
            findViewById<TextView>(R.id.tvPlanRecipient).text = "${CustomerStore.userName} • ${CustomerStore.userPhone}"
            findViewById<TextView>(R.id.tvPlanAddress).text = CustomerStore.userAddressDetail
            findViewById<TextView>(R.id.tvPlanTotalPrice).text = "Tổng thanh toán: ${CustomerStore.formatMoney(price)}"
            showStep(2)
        }

        findViewById<View>(R.id.cardPlan1).setOnClickListener { choosePlan(1, 69000) }
        findViewById<View>(R.id.cardPlan7).setOnClickListener { choosePlan(7, 455000) }
        findViewById<View>(R.id.cardPlan14).setOnClickListener { choosePlan(14, 896000) }

        findViewById<MaterialButton>(R.id.btnConfirmPlan).setOnClickListener {
            val slot = spinnerSlot.selectedItem.toString()
            val mealTypeName = "Gói ăn cân bằng $selectedDays ngày"
            val currentDateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

            val registration = MealRegistration(
                mealType = mealTypeName,
                quantity = selectedDays,
                dateString = currentDateStr
            )

            when (val validation = validateMealRegistration(registration)) {
                is MealValidationResult.Invalid -> {
                    android.app.AlertDialog.Builder(this)
                        .setTitle("Đăng ký không thành công")
                        .setMessage(validation.message)
                        .setPositiveButton("Đóng", null)
                        .show()
                    return@setOnClickListener
                }
                is MealValidationResult.Valid -> {
                    val code = "#GP${(10072..10999).random()}"
                    val dateNow = SimpleDateFormat("dd/MM/yyyy • Đăng ký gói", Locale.getDefault()).format(Date())
                    findViewById<TextView>(R.id.tvSuccessPlanTitle).text = "$selectedDays ngày ăn ngon đã sẵn sàng"
                    findViewById<TextView>(R.id.tvSuccessPlanCode).text =
                        "$code • $selectedDays bữa trưa • $slot\nTổng cộng: ${CustomerStore.formatMoney(selectedPrice)}"

                    orderViewModel.createOrder(
                        OrderEntity(
                            orderCode = code,
                            dateTime = dateNow,
                            deliverySlot = slot,
                            status = "Đang chế biến",
                            itemsSummary = "Gói ăn cân bằng $selectedDays ngày ($selectedDays bữa)",
                            totalAmount = selectedPrice,
                            address = CustomerStore.userAddressDetail,
                            paymentMethod = "Thanh toán theo gói",
                            customerName = CustomerStore.userName,
                            customerPhone = CustomerStore.userPhone
                        )
                    )
                    showStep(3)
                }
            }
        }

        findViewById<MaterialButton>(R.id.btnFinishPlan).setOnClickListener { finish() }
    }
}
