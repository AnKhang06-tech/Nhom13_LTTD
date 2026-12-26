package com.example.baitapcuoiky.ui.customer

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.MainActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.DishEntity
import com.example.baitapcuoiky.data.local.entity.resolveDishImageName
import com.example.baitapcuoiky.data.local.entity.toDishDetailModel
import com.example.baitapcuoiky.viewmodel.CartViewModel
import com.example.baitapcuoiky.viewmodel.DishViewModel
import com.google.android.material.button.MaterialButton
import java.text.Normalizer
import java.util.Locale

class MenuFragment : Fragment() {

    private val dishViewModel: DishViewModel by viewModels()
    private val cartViewModel: CartViewModel by viewModels()

    private var roomDishes: List<DishEntity> = emptyList()
    private var selectedGoal = "Tất cả"
    private var selectedMealType = "Tất cả"
    private var sortMode = 0
    private var searchQuery = ""
    private lateinit var dishAdapter: DishMenuAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_menu, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.consumeMenuGoal()?.let { goal ->
            selectedGoal = goal
        }

        view.findViewById<View>(R.id.btnMealPlansShortcut).setOnClickListener {
            startActivity(Intent(requireContext(), MealPlansActivity::class.java))
        }

        val etSearch = view.findViewById<EditText>(R.id.etSearchDish)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim() ?: ""
                renderDishes(view)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        val rvDishes = view.findViewById<RecyclerView>(R.id.rvMenuDishes)
        rvDishes.layoutManager = GridLayoutManager(requireContext(), 2)

        dishAdapter = DishMenuAdapter(
            items = emptyList(),
            onDishClick = { dish ->
                val intent = Intent(requireContext(), DishDetailActivity::class.java).apply {
                    putExtra("DISH_ID", dish.id)
                }
                startActivity(intent)
            },
            onAddClick = { dish ->
                cartViewModel.addToCart(
                    dishId = dish.id,
                    dishName = dish.name,
                    dishPrice = dish.price,
                    imageName = resolveDishImageName(dish.imageRes)
                )
                Toast.makeText(requireContext(), "Đã thêm ${dish.name} vào giỏ!", Toast.LENGTH_SHORT).show()
            }
        )
        rvDishes.adapter = dishAdapter

        dishViewModel.allDishes.observe(viewLifecycleOwner) { dishes ->
            roomDishes = dishes
            renderDishes(view)
        }

        val tvSort = view.findViewById<TextView>(R.id.tvCurrentSort)
        view.findViewById<View>(R.id.btnSortMenu).setOnClickListener {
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
                    updateChipSelection(view)
                    renderDishes(view)
                }
                .show()
        }

        view.findViewById<MaterialButton>(R.id.btnResetFilter).setOnClickListener {
            selectedGoal = "Tất cả"
            selectedMealType = "Tất cả"
            searchQuery = ""
            etSearch.setText("")
            updateChipSelection(view)
            renderDishes(view)
        }

        setupGoalChips(view)
        updateChipSelection(view)
    }

    private fun renderDishes(root: View) {
        val rvDishes = root.findViewById<View>(R.id.rvMenuDishes)
        val emptyLayout = root.findViewById<View>(R.id.layoutEmptySearch)
        val tvCount = root.findViewById<TextView>(R.id.tvResultCount)

        val sourceList = roomDishes.map { it.toDishDetailModel() }
        val filtered = filterAndSortDishes(sourceList)

        val typeSuffix = if (selectedMealType == "Tất cả") "" else " ($selectedMealType)"
        tvCount.text = "${filtered.size} món phù hợp$typeSuffix"

        if (filtered.isEmpty()) {
            rvDishes.visibility = View.GONE
            emptyLayout.visibility = View.VISIBLE
        } else {
            rvDishes.visibility = View.VISIBLE
            emptyLayout.visibility = View.GONE
            dishAdapter.submitList(filtered)
        }
    }

    private fun filterAndSortDishes(dishes: List<DishDetailModel>): List<DishDetailModel> {
        val normalizedQuery = normalizeVietnamese(searchQuery)
        val filtered = dishes.filter { dish ->
            matchesGoalFilter(dish) &&
                matchesMealTypeFilter(dish) &&
                matchesSearchQuery(dish, normalizedQuery)
        }
        return when (sortMode) {
            1 -> filtered.sortedBy { it.price }
            2 -> filtered.sortedByDescending { it.protein }
            else -> filtered
        }
    }

    private fun matchesGoalFilter(dish: DishDetailModel): Boolean =
        selectedGoal == "Tất cả" || dish.goalCategory.equals(selectedGoal, ignoreCase = true)

    private fun matchesMealTypeFilter(dish: DishDetailModel): Boolean =
        selectedMealType == "Tất cả" || dish.mealType.equals(selectedMealType, ignoreCase = true)

    private fun matchesSearchQuery(dish: DishDetailModel, normalizedQuery: String): Boolean {
        if (normalizedQuery.isEmpty()) return true
        return normalizeVietnamese(dish.name).contains(normalizedQuery) ||
            normalizeVietnamese(dish.goalCategory).contains(normalizedQuery) ||
            normalizeVietnamese(dish.tag).contains(normalizedQuery) ||
            normalizeVietnamese(dish.ingredients).contains(normalizedQuery)
    }

    private fun goalChipPairs(): List<Pair<Int, String>> = listOf(
        R.id.chipAll to "Tất cả",
        R.id.chipMuscle to "Tăng cơ",
        R.id.chipWeightLoss to "Giảm cân",
        R.id.chipVeg to "Ăn chay",
        R.id.chipWeightGain to "Tăng cân",
        R.id.chipBalanced to "Cân bằng"
    )

    private fun setupGoalChips(root: View) {
        goalChipPairs().forEach { (id, label) ->
            root.findViewById<TextView>(id)?.setOnClickListener {
                selectedGoal = label
                updateChipSelection(root)
                renderDishes(root)
            }
        }
    }

    private fun updateChipSelection(root: View) {
        goalChipPairs().forEach { (id, label) ->
            root.findViewById<TextView>(id)?.isSelected = (selectedGoal == label)
        }
    }

    private fun normalizeVietnamese(text: String): String {
        val normalized = Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
        return DIACRITICS_REGEX.replace(normalized, "")
            .replace('đ', 'd')
            .replace('Đ', 'D')
            .lowercase(Locale.getDefault())
    }

    companion object {
        private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    }
}
