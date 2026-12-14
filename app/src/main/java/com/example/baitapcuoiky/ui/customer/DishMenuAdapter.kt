package com.example.baitapcuoiky.ui.customer

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.R

class DishMenuAdapter(
    private var items: List<DishDetailModel>,
    private val onDishClick: (DishDetailModel) -> Unit,
    private val onAddClick: (DishDetailModel) -> Unit
) : RecyclerView.Adapter<DishMenuAdapter.DishVH>() {

    class DishVH(view: View) : RecyclerView.ViewHolder(view) {
        val imgDish: ImageView = view.findViewById(R.id.imgDish)
        val tvTag: TextView = view.findViewById(R.id.tvTag)
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvMacro: TextView = view.findViewById(R.id.tvMacro)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val btnQuickAdd: ImageView = view.findViewById(R.id.btnQuickAdd)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DishVH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_dish_card, parent, false)
        return DishVH(view)
    }

    override fun onBindViewHolder(holder: DishVH, position: Int) {
        val dish = items[position]
        holder.imgDish.setImageResource(dish.imageRes)
        holder.tvTag.text = dish.tag
        holder.tvName.text = dish.name
        holder.tvMacro.text = "${dish.kcal} kcal • ${dish.protein}g protein"
        holder.tvPrice.text = dish.formattedPrice()

        holder.itemView.setOnClickListener { onDishClick(dish) }
        holder.btnQuickAdd.setOnClickListener { onAddClick(dish) }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<DishDetailModel>) {
        items = newItems
        notifyDataSetChanged()
    }
}