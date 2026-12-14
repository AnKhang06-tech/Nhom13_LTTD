package com.example.baitapcuoiky.ui.admin

import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.data.local.entity.DishEntity
import com.example.baitapcuoiky.databinding.ActivityAdminDishDetailBinding
import com.example.baitapcuoiky.viewmodel.DishViewModel

class AdminDishDetailActivity : AppCompatActivity() {

    private var _binding: ActivityAdminDishDetailBinding? = null
    private val binding get() = _binding!!
    private val dishViewModel: DishViewModel by viewModels()
    private var loadedDish: DishEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAdminDishDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarDishDetail)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarDishDetail.setNavigationOnClickListener { finish() }

        val dishId = intent.getStringExtra("DISH_ID")
        val name = intent.getStringExtra("DISH_NAME") ?: "Ức gà áp chảo sốt nấm"
        val category = intent.getStringExtra("DISH_CAT") ?: "Eat Clean"
        val calories = intent.getStringExtra("DISH_CAL") ?: "350 Kcal"
        val price = intent.getStringExtra("DISH_PRICE") ?: "65.000 đ"

        binding.tvDetailDishName.text = "Tên món: $name"
        binding.tvDetailDishCategory.text = "Danh mục: $category"
        binding.tvDetailDishCalories.text = "Năng lượng: $calories"
        binding.tvDetailDishPrice.text = "Giá: $price"

        if (!dishId.isNullOrEmpty()) {
            dishViewModel.getDishById(dishId).observe(this) { dish ->
                if (dish != null) {
                    loadedDish = dish
                    binding.tvDetailDishName.text = "Tên món: ${dish.name}"
                    binding.tvDetailDishCategory.text = "Danh mục: ${dish.goalCategory}"
                    binding.tvDetailDishCalories.text = "Năng lượng: ${dish.kcal} Kcal"
                    binding.tvDetailDishPrice.text = "Giá: ${dish.formattedPrice()}"
                }
            }
        }

        binding.btnEditDish.setOnClickListener {
            val dish = loadedDish
            if (dish == null) {
                Toast.makeText(this, "Không tìm thấy món trong cơ sở dữ liệu.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val etName = EditText(this).apply { setText(dish.name); hint = "Tên món" }
            val etPrice = EditText(this).apply {
                setText(dish.price.toString())
                hint = "Giá (VNĐ)"
                inputType = android.text.InputType.TYPE_CLASS_NUMBER
            }
            val layout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 24, 48, 8)
                addView(etName)
                addView(etPrice)
            }
            AlertDialog.Builder(this)
                .setTitle("Chỉnh sửa món ăn")
                .setView(layout)
                .setPositiveButton("Lưu") { _, _ ->
                    val updatedName = etName.text.toString().trim().ifEmpty { dish.name }
                    val updatedPrice = etPrice.text.toString().toIntOrNull() ?: dish.price
                    dishViewModel.insertDish(dish.copy(name = updatedName, price = updatedPrice))
                    Toast.makeText(this, "Đã cập nhật món ăn!", Toast.LENGTH_SHORT).show()
                }
                .setNeutralButton("Xóa món") { _, _ ->
                    dishViewModel.deleteDish(dish)
                    Toast.makeText(this, "Đã xóa ${dish.name}", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
