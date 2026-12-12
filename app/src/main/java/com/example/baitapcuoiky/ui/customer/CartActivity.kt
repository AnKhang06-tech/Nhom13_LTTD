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
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.CartItemEntity
import com.example.baitapcuoiky.viewmodel.CartViewModel
import com.google.android.material.button.MaterialButton

class CartActivity : AppCompatActivity() {

    private var promoDiscount = 20000
    private var currentItems: List<CartItemEntity> = emptyList()
    private val cartViewModel: CartViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.btnBackToMenu).setOnClickListener { finish() }

        val etPromo = findViewById<EditText>(R.id.etPromoCode)
        findViewById<TextView>(R.id.btnApplyPromo).setOnClickListener {
            val code = etPromo.text.toString().trim()
            if (code.equals("CHAO20", ignoreCase = true)) {
                promoDiscount = 20000
                Toast.makeText(this, "Đã áp dụng mã giảm 20.000đ", Toast.LENGTH_SHORT).show()
            } else {
                promoDiscount = 0
                Toast.makeText(this, "Mã không hợp lệ (thử CHAO20)", Toast.LENGTH_SHORT).show()
            }
            renderCart(currentItems)
        }

        findViewById<MaterialButton>(R.id.btnProceedCheckout).setOnClickListener {
            val subTotal = currentItems.sumOf { it.totalPrice() }
            val discount = if (subTotal >= 150000) promoDiscount else 0
            val grandTotal = (subTotal + 15000 - discount).coerceAtLeast(0)
            val intent = Intent(this, CheckoutActivity::class.java)
            intent.putExtra("SUB_TOTAL", subTotal)
            intent.putExtra("DISCOUNT", discount)
            intent.putExtra("GRAND_TOTAL", grandTotal)
            startActivity(intent)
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
        val discount = if (subTotal >= 150000) promoDiscount else 0
        val grandTotal = (subTotal + 15000 - discount).coerceAtLeast(0)

        findViewById<TextView>(R.id.tvCartSummaryBadge).text = "$totalCount phần ăn • Giao cùng một chuyến"
        findViewById<TextView>(R.id.tvSubTotal).text = CustomerStore.formatMoney(subTotal)
        findViewById<TextView>(R.id.tvDiscount).text = "-${CustomerStore.formatMoney(discount)}"
        findViewById<TextView>(R.id.tvGrandTotal).text = CustomerStore.formatMoney(grandTotal)
        findViewById<MaterialButton>(R.id.btnProceedCheckout).text =
            "Tiếp tục đặt hàng • ${CustomerStore.formatMoney(grandTotal)}"
    }
}
