package com.example.baitapcuoiky.ui.customer

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.MainActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.CartItemEntity
import com.example.baitapcuoiky.data.local.entity.OrderEntity
import com.example.baitapcuoiky.viewmodel.CartViewModel
import com.example.baitapcuoiky.viewmodel.OrderViewModel
import com.example.baitapcuoiky.viewmodel.UserViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CheckoutActivity : AppCompatActivity() {

    private val cartViewModel: CartViewModel by viewModels()
    private val orderViewModel: OrderViewModel by viewModels()
    private val userViewModel: UserViewModel by viewModels()
    private var currentCartItems: List<CartItemEntity> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        val grandTotal = intent.getIntExtra("GRAND_TOTAL", 192000)
        val shippingFee = intent.getIntExtra("SHIPPING_FEE", 15000)
        val discount = intent.getIntExtra("DISCOUNT", 0)
        val promoCode = intent.getStringExtra("PROMO_CODE").orEmpty()

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val tvAddressTitle = findViewById<TextView>(R.id.tvAddressTitle)
        val tvRecipient = findViewById<TextView>(R.id.tvRecipientInfo)
        val tvAddressFull = findViewById<TextView>(R.id.tvAddressFull)
        val etKitchenNote = findViewById<EditText>(R.id.etKitchenNote)
        if (CustomerStore.userAllergyNote.isNotEmpty()) {
            etKitchenNote.setText("Tránh ${CustomerStore.userAllergyNote.lowercase()}; sốt để riêng.")
        }

        setupQuickKitchenNoteChips(etKitchenNote)

        fun bindAddress() {
            tvAddressTitle.text = CustomerStore.userAddressTitle
            tvRecipient.text = "${CustomerStore.userName} • ${CustomerStore.userPhone}"
            tvAddressFull.text = CustomerStore.userAddressDetail
        }
        bindAddress()

        var currentUserName = CustomerStore.userName
        var currentUserPhone = CustomerStore.userPhone
        var currentUserAddress = CustomerStore.userAddressDetail

        userViewModel.getUserByEmailLive(CustomerStore.userEmail).observe(this) { user ->
            if (user != null) {
                currentUserName = user.name
                currentUserPhone = user.phone
                currentUserAddress = user.addressDetail
                tvAddressTitle.text = user.addressTitle
                tvRecipient.text = "${user.name} • ${user.phone}"
                tvAddressFull.text = user.addressDetail
                if (user.allergyNote.isNotEmpty() && etKitchenNote.text.isEmpty()) {
                    etKitchenNote.setText("Tránh ${user.allergyNote.lowercase()}; sốt để riêng.")
                }
            }
        }

        cartViewModel.cartItems.observe(this) { items ->
            currentCartItems = items
        }

        // Thay đổi địa chỉ nhanh (Màn 10 Thêm địa chỉ)
        findViewById<TextView>(R.id.btnChangeAddress).setOnClickListener {
            val input = EditText(this).apply { setText(CustomerStore.userAddressDetail) }
            AlertDialog.Builder(this)
                .setTitle("Địa chỉ giao hàng")
                .setView(input)
                .setPositiveButton("Lưu địa chỉ") { _, _ ->
                    val newAddr = input.text.toString().trim()
                    if (newAddr.isNotEmpty()) {
                        CustomerStore.userAddressDetail = newAddr
                        userViewModel.updateAddress(CustomerStore.userEmail, newAddr)
                        bindAddress()
                    }
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        val spinnerTime = findViewById<Spinner>(R.id.spinnerDeliveryTime)
        spinnerTime.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("11:30 – 11:45", "12:00 – 12:15", "18:00 – 18:15", "18:30 – 18:45")
        )

        val btnConfirm = findViewById<MaterialButton>(R.id.btnConfirmOrder)
        btnConfirm.text = "Xác nhận đặt hàng • ${CustomerStore.formatMoney(grandTotal)}"

        btnConfirm.setOnClickListener {
            val code = "#NM${(10250..10999).random()}"
            val slot = spinnerTime.selectedItem.toString()
            val note = etKitchenNote.text.toString().trim()
            val payment = if (findViewById<RadioButton>(R.id.rbCash).isChecked) {
                "Tiền mặt khi nhận hàng"
            } else {
                "Chuyển khoản ngân hàng"
            }
            val summary = currentCartItems.joinToString("\n") {
                val portion = if (it.portionOption == "Tiêu chuẩn") "" else " (${it.portionOption})"
                "${it.quantity} × ${it.dishName}$portion"
            }
            val dateNow = SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.getDefault()).format(Date())

            orderViewModel.createOrder(
                OrderEntity(
                    orderCode = code,
                    dateTime = dateNow,
                    deliverySlot = slot,
                    status = "Chờ chế biến",
                    itemsSummary = summary.ifEmpty { "1 × Cơm gà sả gạo lứt" },
                    totalAmount = grandTotal,
                    address = CustomerStore.userAddressDetail,
                    paymentMethod = payment,
                    customerName = CustomerStore.userName,
                    customerPhone = CustomerStore.userPhone,
                    note = note,
                    shippingFee = shippingFee,
                    discountAmount = discount,
                    promoCode = promoCode
                )
            )
            cartViewModel.clearCart()

            val shortName = CustomerStore.userName.trim().substringAfterLast(' ').ifEmpty { "bạn" }
            val promoLine = if (promoCode.isNotEmpty()) "\nƯu đãi: $promoCode" else ""
            findViewById<TextView>(R.id.tvCheckoutTitle).text = "Cảm ơn bạn, $shortName!"
            findViewById<TextView>(R.id.tvOrderReceiptBox).text =
                "Đơn hàng $code • Đã tiếp nhận\nNhận lúc $slot\nTổng thanh toán: ${CustomerStore.formatMoney(grandTotal)}$promoLine\n$payment"
            findViewById<View>(R.id.layoutCheckoutForm).visibility = View.GONE
            findViewById<View>(R.id.layoutOrderSuccess).visibility = View.VISIBLE
        }

        findViewById<MaterialButton>(R.id.btnBackHomeAfterOrder).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            intent.putExtra("OPEN_ORDERS", true)
            startActivity(intent)
            finish()
        }
    }

    private fun setupQuickKitchenNoteChips(etKitchenNote: EditText) {
        val chipIds = listOf(
            R.id.chipNoteSeparateSauce,
            R.id.chipNoteLowCarb,
            R.id.chipNoteNoOnion,
            R.id.chipNoteNoSpicy
        )
        chipIds.forEach { chipId ->
            val chip = findViewById<Chip>(chipId)
            chip.setOnClickListener {
                val quickNote = chip.text.toString().trim()
                val current = etKitchenNote.text.toString().trim()
                if (!current.contains(quickNote, ignoreCase = true)) {
                    val updated = when {
                        current.isEmpty() -> quickNote
                        current.endsWith(",") || current.endsWith(";") -> "$current $quickNote"
                        else -> "$current, $quickNote"
                    }
                    etKitchenNote.setText(updated)
                    etKitchenNote.setSelection(updated.length)
                }
            }
        }
    }
}
