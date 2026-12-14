package com.example.baitapcuoiky.ui.customer

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
<<<<<<< HEAD
import androidx.lifecycle.ViewModelProvider
import com.example.baitapcuoiky.MainActivity
=======
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
>>>>>>> origin/GiaoDienApp_Customer_Nhat
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.DishEntity
import com.example.baitapcuoiky.data.local.entity.toDishDetailModel
import com.example.baitapcuoiky.viewmodel.CartViewModel
import com.example.baitapcuoiky.viewmodel.DishViewModel
import com.google.android.material.button.MaterialButton
import java.text.Normalizer
import java.util.Locale

class MenuFragment : Fragment() {

<<<<<<< HEAD
    private var selectedGoal = "Tất cả"
    private var selectedMealType = "Tất cả"
    private var sortMode = 0 // 0: Phổ biến, 1: Giá tăng dần, 2: Protein cao nhất
    private var searchQuery = ""
    private var allDishes: List<DishEntity> = emptyList()
=======
    private val dishViewModel: DishViewModel by viewModels()
    private val cartViewModel: CartViewModel by viewModels()
>>>>>>> origin/GiaoDienApp_Customer_Nhat

    private var roomDishes: List<DishEntity> = emptyList()
    private var selectedGoal = "Tất cả"
    private var sortMode = 0
    private var searchQuery = ""
    private lateinit var dishAdapter: DishMenuAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_menu, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

<<<<<<< HEAD
        dishViewModel = ViewModelProvider(requireActivity())[DishViewModel::class.java]
        cartViewModel = ViewModelProvider(requireActivity())[CartViewModel::class.java]

        (activity as? MainActivity)?.consumeMenuGoal()?.let { goal ->
            selectedGoal = goal
        }

        // Gắn sự kiện mở màn hình Gói ăn 7 ngày
=======
>>>>>>> origin/GiaoDienApp_Customer_Nhat
        view.findViewById<View>(R.id.btnMealPlansShortcut).setOnClickListener {
            startActivity(Intent(requireContext(), MealPlansActivity::class.java))
        }

        // Khởi tạo RecyclerView 2 cột
        val rvDishes = view.findViewById<RecyclerView>(R.id.rvMenuDishes)
        rvDishes.layoutManager = GridLayoutManager(requireContext(), 2)
        dishAdapter = DishMenuAdapter(
            items = emptyList(),
            onDishClick = { dish ->
                val intent = Intent(requireContext(), DishDetailActivity::class.java)
                intent.putExtra("DISH_ID", dish.id)
                startActivity(intent)
            },
            onAddClick = { dish ->
                // Lưu trực tiếp xuống Room Database (bảng cart_items)
                val entity = roomDishes.find { it.id == dish.id }
                if (entity != null) {
                    cartViewModel.addDishToCart(entity)
                } else {
                    CustomerStore.addDishToCart(dish)
                }
                Toast.makeText(requireContext(), "Đã thêm ${dish.name} vào giỏ", Toast.LENGTH_SHORT).show()
            }
        )
        rvDishes.adapter = dishAdapter

        // Lắng nghe dữ liệu món ăn thời gian thực từ Room Database
        dishViewModel.allDishes.observe(viewLifecycleOwner) { entities ->
            roomDishes = entities
            renderDishes(view)
        }

        // Dải chip lọc mục tiêu
        val chipRow = view.findViewById<LinearLayout>(R.id.chipRowGoals)
        val goals = listOf("Tất cả", "Tăng cơ", "Giảm cân", "Tăng cân", "Cân bằng", "Ăn chay")

        fun renderChips() {
            chipRow.removeAllViews()
            goals.forEach { goal ->
                val tv = TextView(requireContext()).apply {
                    text = if (goal == selectedGoal) "$goal ✓" else goal
                    textSize = 12f
                    setPadding(32, 16, 32, 16)
                    setTextColor(if (goal == selectedGoal) 0xFF1B5E3A.toInt() else 0xFF4E5D55.toInt())
                    setBackgroundResource(if (goal == selectedGoal) R.drawable.bg_banner_mint else R.drawable.bg_white_button)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { marginEnd = 16 }
                    setOnClickListener {
                        selectedGoal = goal
                        renderChips()
                        renderDishes(view)
                    }
                }
                chipRow.addView(tv)
            }
        }

        // Ô tìm kiếm + Nút Clear (X)
        val etSearch = view.findViewById<EditText>(R.id.etSearchDish)
        val btnClear = view.findViewById<TextView>(R.id.btnClearSearch)

        btnClear.setOnClickListener { etSearch.setText("") }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim().orEmpty()
                btnClear.visibility = if (searchQuery.isNotEmpty()) View.VISIBLE else View.GONE
                renderDishes(view)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        val tvSort = view.findViewById<TextView>(R.id.tvSortToggle)
        tvSort.setOnClickListener {
            sortMode = (sortMode + 1) % 3
            tvSort.text = when (sortMode) {
                1 -> "Giá tăng dần ↑"
                2 -> "Protein cao nhất ↓"
                else -> "Phổ biến nhất ↓"
            }
            renderDishes(view)
        }

        view.findViewById<View>(R.id.btnFilterMenu).setOnClickListener {
            val options = arrayOf(
                "Tất cả món",
<<<<<<< HEAD
                "Loại: Món chính",
                "Loại: Salad",
                "Loại: Đồ uống",
=======
                "Mục tiêu: Tăng cơ",
                "Mục tiêu: Giảm cân",
                "Mục tiêu: Ăn chay",
>>>>>>> origin/GiaoDienApp_Customer_Nhat
                "Sắp xếp: Giá tăng dần",
                "Sắp xếp: Protein cao nhất"
            )
            AlertDialog.Builder(requireContext())
                .setTitle("Bộ lọc & sắp xếp")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> { selectedGoal = "Tất cả"; selectedMealType = "Tất cả" }
                        1 -> selectedMealType = "Món chính"
                        2 -> selectedMealType = "Salad"
                        3 -> selectedMealType = "Đồ uống"
                        4 -> { sortMode = 1; tvSort.text = "Giá tăng dần ↑" }
                        5 -> { sortMode = 2; tvSort.text = "Protein cao nhất ↓" }
                    }
                    renderChips()
                    renderDishes(view)
                }
                .show()
        }

        view.findViewById<MaterialButton>(R.id.btnResetFilter).setOnClickListener {
            selectedGoal = "Tất cả"
<<<<<<< HEAD
            selectedMealType = "Tất cả"
            searchQuery = ""
            view.findViewById<EditText>(R.id.etSearchDish).setText("")
=======
            etSearch.setText("")
>>>>>>> origin/GiaoDienApp_Customer_Nhat
            renderChips()
            renderDishes(view)
        }

        renderChips()
    }

    private fun renderDishes(root: View) {
        val rvDishes = root.findViewById<View>(R.id.rvMenuDishes)
        val emptyLayout = root.findViewById<View>(R.id.layoutEmptySearch)
        val tvCount = root.findViewById<TextView>(R.id.tvResultCount)

        val normQuery = normalizeVietnamese(searchQuery)
        val sourceList = roomDishes.map { it.toDishDetailModel() }

        var filtered = sourceList.filter { dish ->
            val matchGoal = selectedGoal == "Tất cả" || dish.goalCategory.equals(selectedGoal, ignoreCase = true)
<<<<<<< HEAD
            val matchType = selectedMealType == "Tất cả" || dish.mealType.equals(selectedMealType, ignoreCase = true)
            val matchQuery = searchQuery.isEmpty() ||
                    dish.name.contains(searchQuery, ignoreCase = true) ||
                    dish.ingredients.contains(searchQuery, ignoreCase = true) ||
                    dish.tag.contains(searchQuery, ignoreCase = true)
            matchGoal && matchType && matchQuery
=======
            val matchQuery = normQuery.isEmpty() ||
                    normalizeVietnamese(dish.name).contains(normQuery) ||
                    normalizeVietnamese(dish.ingredients).contains(normQuery)
            matchGoal && matchQuery
>>>>>>> origin/GiaoDienApp_Customer_Nhat
        }

        filtered = when (sortMode) {
            1 -> filtered.sortedBy { it.price }
            2 -> filtered.sortedByDescending { it.protein }
            else -> filtered
        }

<<<<<<< HEAD
        val typeSuffix = if (selectedMealType == "Tất cả") "" else " ($selectedMealType)"
        tvCount.text = "${filtered.size} món phù hợp$typeSuffix"
        container.removeAllViews()
=======
        tvCount.text = "${filtered.size} món phù hợp"
>>>>>>> origin/GiaoDienApp_Customer_Nhat

        if (filtered.isEmpty()) {
            rvDishes.visibility = View.GONE
            emptyLayout.visibility = View.VISIBLE
        } else {
            rvDishes.visibility = View.VISIBLE
            emptyLayout.visibility = View.GONE
            dishAdapter.submitList(filtered)
        }
    }

    private fun normalizeVietnamese(input: String): String {
        val temp = Normalizer.normalize(input.trim().lowercase(Locale.getDefault()), Normalizer.Form.NFD)
        return temp.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace('đ', 'd')
            .replace('Đ', 'd')
    }
}