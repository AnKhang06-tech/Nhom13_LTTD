package com.example.baitapcuoiky.ui.customer

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.CartItemEntity
import com.example.baitapcuoiky.data.local.entity.PromotionEntity
import com.example.baitapcuoiky.viewmodel.CartViewModel
import com.example.baitapcuoiky.viewmodel.PromotionViewModel
import com.google.android.material.button.MaterialButton

class CartActivity : AppCompatActivity() {

    private var appliedPromo: PromotionEntity? = null
    private var availablePromos: List<PromotionEntity> = emptyList()
    private var currentItems: List<CartItemEntity> = emptyList()

    private val cartViewModel: CartViewModel by viewModels()
    private val promotionViewModel: PromotionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.btnBackToMenu).setOnClickListener { finish() }

        val etPromo = findViewById<EditText>(R.id.etPromoCode)
        etPromo.setOnLongClickListener {
            val active = availablePromos.filter { it.isActive }
            if (active.isNotEmpty()) {
                val labels = active.map { "${it.code} — ${it.description}" }.toTypedArray()
                AlertDialog.Builder(this)
                    .setTitle("Chọn mã ưu đãi")
                    .setItems(labels) { _, idx ->
                        val chosen = active[idx]
                        etPromo.setText(chosen.code)
                        appliedPromo = chosen
                        renderCart(currentItems)
                    }
                    .show()
            }
            true
        }

        findViewById<TextView>(R.id.btnApplyPromo).setOnClickListener {
            val code = etPromo.text.toString().trim()
            if (code.isEmpty()) {
                appliedPromo = null
                renderCart(currentItems)
                return@setOnClickListener
            }
            promotionViewModel.findByCode(code) { promo ->
                if (promo == null || !promo.isActive) {
                    appliedPromo = null
                    Toast.makeText(this, "Mã không hợp lệ hoặc đã hết hạn", Toast.LENGTH_SHORT).show()
                } else {
                    val subTotal = currentItems.sumOf { it.totalPrice() }
                    if (subTotal < promo.minOrderAmount) {
                        appliedPromo = promo
                        Toast.makeText(
                            this,
                            "Đơn tối thiểu ${CustomerStore.formatMoney(promo.minOrderAmount)} để dùng ${promo.code}",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        appliedPromo = promo
                        Toast.makeText(this, "Đã áp dụng ${promo.code}: ${promo.description}", Toast.LENGTH_SHORT).show()
                    }
                }
                renderCart(currentItems)
            }
        }

        findViewById<MaterialButton>(R.id.btnProceedCheckout).setOnClickListener {
            val subTotal = currentItems.sumOf { it.totalPrice() }
            val (discount, shippingFee) = appliedPromo?.calculateDiscount(subTotal) ?: (0 to 15000)
            val grandTotal = (subTotal + shippingFee - discount).coerceAtLeast(0)
            val intent = Intent(this, CheckoutActivity::class.java).apply {
                putExtra("SUB_TOTAL", subTotal)
                putExtra("SHIPPING_FEE", shippingFee)
                putExtra("DISCOUNT", discount)
                putExtra("GRAND_TOTAL", grandTotal)
                putExtra("PROMO_CODE", if (discount > 0 || shippingFee == 0) appliedPromo?.code.orEmpty() else "")
            }
            startActivity(intent)
        }

        promotionViewModel.allPromotions.observe(this) { promos ->
            availablePromos = promos
            if (appliedPromo == null) {
                val defaultCode = etPromo.text.toString().trim()
                appliedPromo = promos.find { it.code.equals(defaultCode, ignoreCase = true) && it.isActive }
                renderCart(currentItems)
            }
        }

        cartViewModel.cartItems.observe(this) { items ->
            currentItems = items
            renderCart(items)
        }
    }

    private fun renderCart(items: List<CartItemEntity>) {
        val filled = findViewById<View>(R.id.layoutCartFilled)
        val empty = findViewById<View>(R.id.layoutCartEmpty)
        val container = findViewById<LinearLayout>(R.id.containerCartItems)

        if (items.isEmpty()) {
            filled.visibility = View.GONE
            empty.visibility = View.VISIBLE
            return
        }

        filled.visibility = View.VISIBLE
        empty.visibility = View.GONE
        container.removeAllViews()

        items.forEach { entry ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundResource(R.drawable.bg_white_button)
                setPadding(28, 24, 28, 24)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 20 }
            }

            val img = ImageView(this).apply {
                setImageResource(entry.resolvedImageRes())
                scaleType = ImageView.ScaleType.CENTER_CROP
                layoutParams = LinearLayout.LayoutParams(130, 130)
            }

            val info = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = 24
                }
            }

            val tvName = TextView(this).apply {
                text = entry.dishName
                textSize = 14f
                setTextColor(0xFF18241E.toInt())
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
            val tvSub = TextView(this).apply {
                text = "${entry.portionOption} • ${CustomerStore.formatMoney(entry.unitPrice())}"
                textSize = 12f
                setTextColor(0xFF1B5E3A.toInt())
            }
            val qtyRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = 12 }
            }

            val btnMinus = TextView(this).apply {
                text = "  −  "
                setBackgroundResource(R.drawable.bg_banner_mint)
                setTextColor(0xFF1B5E3A.toInt())
                setPadding(16, 6, 16, 6)
                setOnClickListener {
                    if (entry.quantity > 1) {
                        cartViewModel.updateCartItem(entry.copy(quantity = entry.quantity - 1))
                    } else {
                        cartViewModel.removeFromCart(entry)
                    }
                }
            }
            val tvQty = TextView(this).apply {
                text = "  ${entry.quantity}  "
                setTextColor(0xFF18241E.toInt())
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
            val btnPlus = TextView(this).apply {
                text = "  +  "
                setBackgroundResource(R.drawable.bg_banner_mint)
                setTextColor(0xFF1B5E3A.toInt())
                setPadding(16, 6, 16, 6)
                setOnClickListener {
                    cartViewModel.updateCartItem(entry.copy(quantity = entry.quantity + 1))
                }
            }

            qtyRow.addView(btnMinus)
            qtyRow.addView(tvQty)
            qtyRow.addView(btnPlus)

            info.addView(tvName)
            info.addView(tvSub)
            info.addView(qtyRow)

            card.addView(img)
            card.addView(info)
            container.addView(card)
        }

        val totalCount = items.sumOf { it.quantity }
        val subTotal = items.sumOf { it.totalPrice() }
        val (discount, shippingFee) = appliedPromo?.calculateDiscount(subTotal) ?: (0 to 15000)
        val grandTotal = (subTotal + shippingFee - discount).coerceAtLeast(0)

        findViewById<TextView>(R.id.tvCartSummaryBadge).text = "$totalCount phần ăn • Giao cùng một chuyến"
        findViewById<TextView>(R.id.tvSubTotal).text = CustomerStore.formatMoney(subTotal)
        findViewById<TextView>(R.id.tvShippingFee).text = if (shippingFee == 0) "Miễn phí" else CustomerStore.formatMoney(shippingFee)
        findViewById<TextView>(R.id.tvDiscount).text = "-${CustomerStore.formatMoney(discount)}"
        findViewById<TextView>(R.id.tvGrandTotal).text = CustomerStore.formatMoney(grandTotal)
        findViewById<MaterialButton>(R.id.btnProceedCheckout).text =
            "Tiếp tục đặt hàng • ${CustomerStore.formatMoney(grandTotal)}"
    }
}
