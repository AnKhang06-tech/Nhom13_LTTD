package com.example.baitapcuoiky.ui.customer

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.baitapcuoiky.MainActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.DishEntity
import com.example.baitapcuoiky.data.local.entity.OrderEntity
import com.example.baitapcuoiky.viewmodel.CartViewModel
import com.example.baitapcuoiky.viewmodel.DishViewModel
import com.example.baitapcuoiky.viewmodel.OrderViewModel

class HomeFragment : Fragment() {

    private lateinit var dishViewModel: DishViewModel
    private lateinit var cartViewModel: CartViewModel
    private lateinit var orderViewModel: OrderViewModel
    private var currentDishes: List<DishEntity> = emptyList()
    private var recommendedTodayDish: DishEntity? = null
    private var activeOrder: OrderEntity? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dishViewModel = ViewModelProvider(requireActivity())[DishViewModel::class.java]
        cartViewModel = ViewModelProvider(requireActivity())[CartViewModel::class.java]
        orderViewModel = ViewModelProvider(requireActivity())[OrderViewModel::class.java]

        val rowForYou = view.findViewById<LinearLayout>(R.id.rowForYou)
        val rowFeatured = view.findViewById<LinearLayout>(R.id.rowFeatured)

        val onAdd = { item: FoodItem ->
            val dish = currentDishes.find { it.name == item.name }
            if (dish != null) {
                cartViewModel.addDishToCart(dish)
                startActivity(Intent(requireContext(), CartActivity::class.java))
            }
        }
        val onClick = { item: FoodItem ->
            val dish = currentDishes.find { it.name == item.name }
            if (dish != null) {
                startActivity(Intent(requireContext(), DishDetailActivity::class.java).putExtra("DISH_ID", dish.id))
            }
        }

        dishViewModel.allDishes.observe(viewLifecycleOwner) { dishes ->
            currentDishes = dishes
            val goalKey = CustomerStore.userGoal.substringBefore(" •").trim()
            val goalMatched = dishes.filter { it.goalCategory.equals(goalKey, ignoreCase = true) }
            val forYouSource = if (goalMatched.size >= 2) goalMatched.take(2) else dishes.take(2)
            val featuredSource = dishes.filter { it !in forYouSource }.take(2).ifEmpty { dishes.takeLast(2) }

            rowForYou.addFoodCards(forYouSource.map { it.toFoodItem() }, onAdd, onClick)
            rowFeatured.addFoodCards(featuredSource.map { it.toFoodItem() }, onAdd, onClick)

            val todayDish = forYouSource.firstOrNull() ?: dishes.firstOrNull()
            if (todayDish != null) {
                recommendedTodayDish = todayDish
                view.findViewById<ImageView>(R.id.imgTodayMeal).setImageResource(todayDish.resolvedImageRes())
                view.findViewById<TextView>(R.id.tvTodayMealTitle).text = todayDish.name
                view.findViewById<TextView>(R.id.tvTodayMealMacro).text = "${todayDish.kcal} kcal • ${todayDish.protein}g protein"
            }
        }

        orderViewModel.allOrders.observe(viewLifecycleOwner) { orders ->
            val latest = orders.firstOrNull {
                it.status !in listOf("Đã giao thành công", "Đã hủy", "Giao thất bại")
            } ?: orders.firstOrNull()
            activeOrder = latest
            if (latest != null) {
                view.findViewById<TextView>(R.id.tvActiveOrderTitle).text = "${latest.orderCode} • ${latest.status}"
                view.findViewById<TextView>(R.id.tvActiveOrderSlot).text = "Khung giờ ${latest.deliverySlot}"
                view.findViewById<TextView>(R.id.tvActiveOrderSummary).text =
                    "${latest.itemsSummary.replace("\n", " + ")} • ${CustomerStore.formatMoney(latest.totalAmount)}"
            }
        }

        val main = activity as? MainActivity
        view.findViewById<View>(R.id.btnGoalGain).setOnClickListener { main?.openMenuWithGoal("Tăng cân") }
        view.findViewById<View>(R.id.btnGoalLose).setOnClickListener { main?.openMenuWithGoal("Giảm cân") }
        view.findViewById<View>(R.id.btnGoalMuscle).setOnClickListener { main?.openMenuWithGoal("Tăng cơ") }
        view.findViewById<View>(R.id.btnGoalBalance).setOnClickListener { main?.openMenuWithGoal("Cân bằng") }
        view.findViewById<View>(R.id.btnGoalVeg).setOnClickListener { main?.openMenuWithGoal("Ăn chay") }

        view.findViewById<View>(R.id.cardTodayMeal).setOnClickListener {
            val dish = recommendedTodayDish
            if (dish != null) {
                startActivity(Intent(requireContext(), DishDetailActivity::class.java).putExtra("DISH_ID", dish.id))
            } else {
                main?.openTab(R.id.nav_menu)
            }
        }
        view.findViewById<View>(R.id.btnChangeTodayMeal).setOnClickListener { main?.openTab(R.id.nav_menu) }

        view.findViewById<View>(R.id.cardActiveOrder).setOnClickListener {
            val code = activeOrder?.orderCode
            if (code != null) {
                startActivity(Intent(requireContext(), OrderTrackingActivity::class.java).putExtra("ORDER_CODE", code))
            } else {
                main?.openTab(R.id.nav_orders)
            }
        }

        view.findViewById<View>(R.id.btnExplore).setOnClickListener { main?.openTab(R.id.nav_menu) }
        view.findViewById<View>(R.id.tvSeeMoreMenu).setOnClickListener { main?.openTab(R.id.nav_menu) }
        view.findViewById<View>(R.id.tvSeeAllFeatured).setOnClickListener { main?.openTab(R.id.nav_menu) }
        view.findViewById<View>(R.id.searchBar).setOnClickListener { main?.openTab(R.id.nav_menu) }
        view.findViewById<View>(R.id.tvSeeAllPacks).setOnClickListener {
            startActivity(Intent(requireContext(), MealPlansActivity::class.java))
        }
        view.findViewById<View>(R.id.btnExplorePack).setOnClickListener {
            startActivity(Intent(requireContext(), MealPlansActivity::class.java))
        }
        view.findViewById<View>(R.id.tvTrack).setOnClickListener { main?.openTab(R.id.nav_orders) }
        view.findViewById<View>(R.id.tvAvatar).setOnClickListener { main?.openTab(R.id.nav_profile) }
    }

    override fun onResume() {
        super.onResume()
        view?.let { v ->
            val shortName = CustomerStore.userName.trim().substringAfterLast(' ').ifEmpty { "bạn" }
            val initial = shortName.take(1).uppercase()
            v.findViewById<TextView>(R.id.tvGreeting).text = "Xin chào, $shortName!"
            v.findViewById<TextView>(R.id.tvAvatar).text = initial
            v.findViewById<TextView>(R.id.tvGoalHint).text =
                "Gợi ý theo mục tiêu: ${CustomerStore.userGoal} • ${CustomerStore.userDailyKcalTarget} kcal/ngày"
        }
    }
}
