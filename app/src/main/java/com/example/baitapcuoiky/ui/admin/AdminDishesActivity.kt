package com.example.baitapcuoiky.ui.admin

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.databinding.ActivityAdminDishesBinding
import com.example.baitapcuoiky.viewmodel.DishViewModel

data class DishModel(
    val id: String,
    val name: String,
    val category: String,
    val calories: String,
    val price: String,
    val imageRes: Int
)

class DishAdapter(
    private val dishes: List<DishModel>,
    private val onItemClick: (DishModel) -> Unit
) : RecyclerView.Adapter<DishAdapter.DishViewHolder>() {

    class DishViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgDishThumb: ImageView = view.findViewById(R.id.imgDishThumb)
        val tvDishName: TextView = view.findViewById(R.id.tvDishName)
        val tvDishCategory: TextView = view.findViewById(R.id.tvDishCategory)
        val tvDishPrice: TextView = view.findViewById(R.id.tvDishPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DishViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_dish, parent, false)
        return DishViewHolder(view)
    }

    override fun onBindViewHolder(holder: DishViewHolder, position: Int) {
        val dish = dishes[position]
        holder.imgDishThumb.setImageResource(dish.imageRes)
        holder.tvDishName.text = dish.name
        holder.tvDishCategory.text = "${dish.category} • ${dish.calories}"
        holder.tvDishPrice.text = dish.price

        holder.itemView.setOnClickListener {
            onItemClick(dish)
        }
    }

    override fun getItemCount() = dishes.size
}

class AdminDishesActivity : AppCompatActivity() {

    private var _binding: ActivityAdminDishesBinding? = null
    private val binding get() = _binding!!
    private val dishViewModel: DishViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAdminDishesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarDishes)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarDishes.setNavigationOnClickListener { finish() }

        binding.recyclerViewDishes.layoutManager = LinearLayoutManager(this)
        dishViewModel.allDishes.observe(this) { entities ->
            val dishes = entities.map { entity ->
                DishModel(
                    id = entity.id,
                    name = entity.name,
                    category = entity.goalCategory,
                    calories = "${entity.kcal} Kcal",
                    price = entity.formattedPrice(),
                    imageRes = entity.resolvedImageRes()
                )
            }
            binding.recyclerViewDishes.adapter = DishAdapter(dishes) { dish ->
                val intent = Intent(this, AdminDishDetailActivity::class.java).apply {
                    putExtra("DISH_ID", dish.id)
                    putExtra("DISH_NAME", dish.name)
                    putExtra("DISH_CAT", dish.category)
                    putExtra("DISH_CAL", dish.calories)
                    putExtra("DISH_PRICE", dish.price)
                }
                startActivity(intent)
            }
        }

        binding.fabAddDish.setOnClickListener {
            startActivity(Intent(this, AdminAddDishActivity::class.java))
        }

        binding.btnManageCategories.setOnClickListener {
            startActivity(Intent(this, AdminCategoriesActivity::class.java))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
