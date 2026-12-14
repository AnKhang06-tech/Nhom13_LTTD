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
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.baitapcuoiky.MainActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.DishEntity
import com.example.baitapcuoiky.viewmodel.CartViewModel
import com.example.baitapcuoiky.viewmodel.DishViewModel
import com.google.android.material.button.MaterialButton

class MenuFragment : Fragment() {

    private var selectedGoal = "Tất cả"
    private var selectedMealType = "Tất cả"
    private var sortMode = 0 // 0: Phổ biến, 1: Giá tăng dần, 2: Protein cao nhất
    private var searchQuery = ""
    private var allDishes: List<DishEntity> = emptyList()

    private lateinit var dishViewModel: DishViewModel
    private lateinit var cartViewModel: CartViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_menu, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dishViewModel = ViewModelProvider(requireActivity())[DishViewModel::class.java]
        cartViewModel = ViewModelProvider(requireActivity())[CartViewModel::class.java]

        (activity as? MainActivity)?.consumeMenuGoal()?.let { goal ->
            selectedGoal = goal
        }

        // Gắn sự kiện mở màn hình Gói ăn 7 ngày
        view.findViewById<View>(R.id.btnMealPlansShortcut).setOnClickListener {
            startActivity(Intent(requireContext(), MealPlansActivity::class.java))
        }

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

        view.findViewById<EditText>(R.id.etSearchDish).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim().orEmpty()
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

        // Bộ lọc nâng cao (Màn 06 Bộ lọc thực đơn)
        view.findViewById<View>(R.id.btnFilterMenu).setOnClickListener {
            val options = arrayOf(
                "Tất cả món",
                "Loại: Món chính",
                "Loại: Salad",
                "Loại: Đồ uống",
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
            selectedMealType = "Tất cả"
            searchQuery = ""
            view.findViewById<EditText>(R.id.etSearchDish).setText("")
            renderChips()
            renderDishes(view)
        }

        renderChips()
        dishViewModel.allDishes.observe(viewLifecycleOwner) { dishes ->
            allDishes = dishes
            renderDishes(view)
        }
    }

    private fun renderDishes(root: View) {
        val container = root.findViewById<LinearLayout>(R.id.containerMenuRows)
        val scrollMenu = root.findViewById<View>(R.id.scrollMenu)
        val emptyLayout = root.findViewById<View>(R.id.layoutEmptySearch)
        val tvCount = root.findViewById<TextView>(R.id.tvResultCount)

        var filtered = allDishes.filter { dish ->
            val matchGoal = selectedGoal == "Tất cả" || dish.goalCategory.equals(selectedGoal, ignoreCase = true)
            val matchType = selectedMealType == "Tất cả" || dish.mealType.equals(selectedMealType, ignoreCase = true)
            val matchQuery = searchQuery.isEmpty() ||
                    dish.name.contains(searchQuery, ignoreCase = true) ||
                    dish.ingredients.contains(searchQuery, ignoreCase = true) ||
                    dish.tag.contains(searchQuery, ignoreCase = true)
            matchGoal && matchType && matchQuery
        }

        filtered = when (sortMode) {
            1 -> filtered.sortedBy { it.price }
            2 -> filtered.sortedByDescending { it.protein }
            else -> filtered
        }

        val typeSuffix = if (selectedMealType == "Tất cả") "" else " ($selectedMealType)"
        tvCount.text = "${filtered.size} món phù hợp$typeSuffix"
        container.removeAllViews()

        if (filtered.isEmpty()) {
            scrollMenu.visibility = View.GONE
            emptyLayout.visibility = View.VISIBLE
            return
        }

        scrollMenu.visibility = View.VISIBLE
        emptyLayout.visibility = View.GONE

        filtered.chunked(2).forEach { pair ->
            val row = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = (12 * resources.displayMetrics.density).toInt() }
            }
            val foodItems = pair.map { it.toFoodItem() }
            row.addFoodCards(
                items = foodItems,
                onAdd = { clickedFood ->
                    val detail = allDishes.find { it.name == clickedFood.name }
                    if (detail != null) {
                        cartViewModel.addDishToCart(detail)
                        startActivity(Intent(requireContext(), CartActivity::class.java))
                    }
                },
                onClick = { clickedFood ->
                    val detail = allDishes.find { it.name == clickedFood.name }
                    if (detail != null) {
                        val intent = Intent(requireContext(), DishDetailActivity::class.java)
                        intent.putExtra("DISH_ID", detail.id)
                        startActivity(intent)
                    }
                }
            )
            if (pair.size == 1) {
                val spacer = View(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(0, 1, 1f).apply {
                        marginStart = (12 * resources.displayMetrics.density).toInt()
                    }
                }
                row.addView(spacer)
            }
            container.addView(row)
        }
    }
}
