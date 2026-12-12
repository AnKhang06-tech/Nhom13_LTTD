package com.example.baitapcuoiky.ui.customer

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.DishEntity
import com.example.baitapcuoiky.data.local.entity.toEntity
import com.example.baitapcuoiky.viewmodel.CartViewModel
import com.example.baitapcuoiky.viewmodel.DishViewModel
import com.google.android.material.button.MaterialButton

class DishDetailActivity : AppCompatActivity() {

    private var isExtraPortion = false
    private var currentDish: DishEntity? = null
    private val dishViewModel: DishViewModel by viewModels()
    private val cartViewModel: CartViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dish_detail)

        val dishId = intent.getStringExtra("DISH_ID") ?: "D01"

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<ImageView>(R.id.btnOpenCartTop).setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        val spinnerSlot = findViewById<Spinner>(R.id.spinnerTimeSlot)
        val slots = listOf("11:30 – 11:45 (Bữa trưa)", "12:00 – 12:15 (Bữa trưa)", "18:00 – 18:15 (Bữa tối)", "18:30 – 18:45 (Bữa tối)")
        spinnerSlot.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, slots)

        val cardStandard = findViewById<LinearLayout>(R.id.cardPortionStandard)
        val cardExtra = findViewById<LinearLayout>(R.id.cardPortionExtra)
        val tvBottomPrice = findViewById<TextView>(R.id.tvBottomPrice)

        fun updatePortionUI() {
            val basePrice = currentDish?.price ?: CustomerStore.allDishes[0].price
            val total = basePrice + if (isExtraPortion) 15000 else 0
            tvBottomPrice.text = CustomerStore.formatMoney(total)
            cardStandard.setBackgroundResource(if (!isExtraPortion) R.drawable.bg_banner_mint else R.drawable.bg_white_button)
            cardExtra.setBackgroundResource(if (isExtraPortion) R.drawable.bg_banner_mint else R.drawable.bg_white_button)
        }

        fun bindDish(dish: DishEntity) {
            currentDish = dish
            findViewById<ImageView>(R.id.imgDishHero).setImageResource(dish.resolvedImageRes())
            findViewById<TextView>(R.id.tvDishBadge).text = "${dish.tag} • ${dish.goalCategory}"
            findViewById<TextView>(R.id.tvRating).text = "★ ${dish.rating}"
            findViewById<TextView>(R.id.tvDishTitle).text = dish.name
            findViewById<TextView>(R.id.tvDishDesc).text = dish.description
            findViewById<TextView>(R.id.tvKcal).text = "${dish.kcal}"
            findViewById<TextView>(R.id.tvProtein).text = "${dish.protein}g"
            findViewById<TextView>(R.id.tvCarb).text = "${dish.carb}g"
            findViewById<TextView>(R.id.tvFat).text = "${dish.fat}g"
            findViewById<TextView>(R.id.tvIngredients).text = dish.ingredients
            findViewById<TextView>(R.id.tvAllergy).text = dish.allergyNote
            findViewById<TextView>(R.id.tvStandardSub).text = "${dish.kcal} kcal • ${dish.formattedPrice()}"
            updatePortionUI()
        }

        dishViewModel.getDishById(dishId).observe(this) { dish ->
            bindDish(dish ?: CustomerStore.allDishes[0].toEntity())
        }

        cardStandard.setOnClickListener { isExtraPortion = false; updatePortionUI() }
        cardExtra.setOnClickListener { isExtraPortion = true; updatePortionUI() }

        findViewById<MaterialButton>(R.id.btnAddToCart).setOnClickListener {
            val dish = currentDish ?: return@setOnClickListener
            val selectedSlot = spinnerSlot.selectedItem.toString().substringBefore(" (")
            cartViewModel.addDishToCart(
                dish = dish,
                portion = if (isExtraPortion) "Thêm đạm (+50g)" else "Tiêu chuẩn",
                extraPrice = if (isExtraPortion) 15000 else 0,
                slot = selectedSlot
            )
            Toast.makeText(this, "Đã thêm ${dish.name} vào giỏ", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, CartActivity::class.java))
            finish()
        }
    }
}
