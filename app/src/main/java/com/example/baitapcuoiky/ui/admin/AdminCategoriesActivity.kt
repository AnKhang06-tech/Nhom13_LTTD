package com.example.baitapcuoiky.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.CategoryEntity
import com.example.baitapcuoiky.data.local.entity.DishEntity
import com.example.baitapcuoiky.databinding.ActivityAdminCategoriesBinding
import com.example.baitapcuoiky.viewmodel.CategoryViewModel
import com.example.baitapcuoiky.viewmodel.DishViewModel

data class CategoryModel(
    val entity: CategoryEntity,
    val countLabel: String
)

class CategoryAdapter(
    private val categories: List<CategoryModel>,
    private val onLongClick: (CategoryModel) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    class CategoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvCategoryName)
        val tvCount: TextView = view.findViewById(R.id.tvCategoryCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val cat = categories[position]
        holder.tvName.text = cat.entity.name
        holder.tvCount.text = cat.countLabel
        holder.itemView.setOnLongClickListener {
            onLongClick(cat)
            true
        }
    }

    override fun getItemCount() = categories.size
}

class AdminCategoriesActivity : AppCompatActivity() {

    private var _binding: ActivityAdminCategoriesBinding? = null
    private val binding get() = _binding!!
    private val categoryViewModel: CategoryViewModel by viewModels()
    private val dishViewModel: DishViewModel by viewModels()

    private var currentCategories: List<CategoryEntity> = emptyList()
    private var currentDishes: List<DishEntity> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAdminCategoriesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarCategories)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarCategories.setNavigationOnClickListener { finish() }

        binding.recyclerViewCategories.layoutManager = LinearLayoutManager(this)

        categoryViewModel.allCategories.observe(this) { cats ->
            currentCategories = cats
            renderCategories()
        }
        dishViewModel.allDishes.observe(this) { dishes ->
            currentDishes = dishes
            renderCategories()
        }

        binding.fabAddCategory.setOnClickListener {
            val etName = EditText(this).apply { hint = "Tên danh mục (VD: Keto Diet)" }
            val etDesc = EditText(this).apply { hint = "Mô tả ngắn" }
            val layout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 24, 48, 8)
                addView(etName)
                addView(etDesc)
            }
            AlertDialog.Builder(this)
                .setTitle("Thêm danh mục mới")
                .setView(layout)
                .setPositiveButton("Lưu") { _, _ ->
                    val name = etName.text.toString().trim()
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập tên danh mục!", Toast.LENGTH_SHORT).show()
                    } else {
                        val desc = etDesc.text.toString().trim().ifEmpty { "Món ăn dinh dưỡng chuẩn NutriMeal" }
                        categoryViewModel.insertCategory(CategoryEntity(name = name, description = desc))
                        Toast.makeText(this, "Đã thêm danh mục $name", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }

    private fun renderCategories() {
        val models = currentCategories.map { cat ->
            val dishCount = currentDishes.count { it.goalCategory.equals(cat.name, ignoreCase = true) }
            CategoryModel(cat, "$dishCount món ăn đang bán • ${cat.description}")
        }
        binding.recyclerViewCategories.adapter = CategoryAdapter(models) { item ->
            AlertDialog.Builder(this)
                .setTitle("Xóa danh mục ${item.entity.name}?")
                .setMessage("Nhấn Xóa để gỡ danh mục này khỏi cơ sở dữ liệu.")
                .setPositiveButton("Xóa") { _, _ ->
                    categoryViewModel.deleteCategory(item.entity)
                    Toast.makeText(this, "Đã xóa ${item.entity.name}", Toast.LENGTH_SHORT).show()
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
