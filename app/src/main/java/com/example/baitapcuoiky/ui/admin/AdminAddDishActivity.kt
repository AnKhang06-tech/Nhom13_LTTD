package com.example.baitapcuoiky.ui.admin

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.data.local.entity.DishEntity
import com.example.baitapcuoiky.databinding.ActivityAdminAddDishBinding
import com.example.baitapcuoiky.viewmodel.DishViewModel

class AdminAddDishActivity : AppCompatActivity() {

    private var _binding: ActivityAdminAddDishBinding? = null
    private val binding get() = _binding!!
    private val dishViewModel: DishViewModel by viewModels()
    private var selectedImageName: String = "dish_1"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAdminAddDishBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarAddDish)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarAddDish.setNavigationOnClickListener { finish() }

        val goalOptions = arrayOf("Tăng cơ", "Giảm cân", "Ăn chay", "Cân bằng")
        binding.etAddDishCategory.apply {
            isFocusable = false
            isClickable = true
            setText(goalOptions[0])
            setOnClickListener {
                androidx.appcompat.app.AlertDialog.Builder(this@AdminAddDishActivity)
                    .setTitle("Chọn mục tiêu dinh dưỡng")
                    .setItems(goalOptions) { _, which ->
                        setText(goalOptions[which])
                    }
                    .show()
            }
        }

        setupImageSelector()

        binding.btnSaveDish.setOnClickListener {
            val name = binding.etAddDishName.text.toString().trim()
            val category = binding.etAddDishCategory.text.toString().trim().ifEmpty { "Cân bằng" }
            val kcal = binding.etAddDishCalories.text.toString().replace(Regex("[^0-9]"), "").toIntOrNull() ?: 400
            val price = binding.etAddDishPrice.text.toString().replace(Regex("[^0-9]"), "").toIntOrNull() ?: 65000

            if (name.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên món ăn!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newDish = DishEntity(
                id = "D${System.currentTimeMillis() % 100000}",
                name = name,
                tag = "Món mới",
                goalCategory = category,
                mealType = "Món chính",
                kcal = kcal,
                protein = 30,
                carb = 45,
                fat = 14,
                price = price,
                rating = "5,0 (1)",
                description = "Món ăn dinh dưỡng $name thuộc danh mục $category.",
                ingredients = "Nguyên liệu tươi chọn lọc mỗi ngày.",
                allergyNote = "Kiểm tra dị ứng trước khi dùng.",
                imageName = selectedImageName
            )
            dishViewModel.insertDish(newDish)
            Toast.makeText(this, "Đã thêm món ăn thành công!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupImageSelector() {
        val imageCards = listOf(
            "dish_1" to binding.cardDish1,
            "dish_2" to binding.cardDish2,
            "dish_3" to binding.cardDish3,
            "dish_4" to binding.cardDish4
        )
        val strokePx = (3 * resources.displayMetrics.density).toInt()

        fun refreshSelection() {
            imageCards.forEach { (name, card) ->
                val isSelected = name == selectedImageName
                card.strokeWidth = if (isSelected) strokePx else 0
                card.alpha = if (isSelected) 1.0f else 0.65f
            }
        }

        imageCards.forEach { (name, card) ->
            card.setOnClickListener {
                selectedImageName = name
                refreshSelection()
            }
        }
        refreshSelection()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
