package com.example.baitapcuoiky.ui.customer

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.baitapcuoiky.MainActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.DishEntity
import com.example.baitapcuoiky.viewmodel.CartViewModel
import com.example.baitapcuoiky.viewmodel.DishViewModel

class HomeFragment : Fragment() {

    private lateinit var dishViewModel: DishViewModel
    private lateinit var cartViewModel: CartViewModel
    private var currentDishes: List<DishEntity> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dishViewModel = ViewModelProvider(requireActivity())[DishViewModel::class.java]
        cartViewModel = ViewModelProvider(requireActivity())[CartViewModel::class.java]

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
            val forYou = dishes.take(2).map { it.toFoodItem() }
            val featured = if (dishes.size >= 4) {
                listOf(dishes[3], dishes[2]).map { it.toFoodItem() }
            } else {
                dishes.drop(2).take(2).map { it.toFoodItem() }
            }
            rowForYou.addFoodCards(forYou, onAdd, onClick)
            rowFeatured.addFoodCards(featured, onAdd, onClick)
        }

        val main = activity as? MainActivity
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
        }
    }
}
