package com.example.baitapcuoiky.ui.customer

import com.example.baitapcuoiky.R

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView

data class FoodItem(
    val name: String,
    val tag: String,
    val macro: String,
    val price: String,
    val imageRes: Int,
    val tagStyle: TagStyle = TagStyle.GREEN
)

enum class TagStyle { GREEN, ORANGE }

/** Thêm các thẻ món ăn (2 cột) vào một hàng ngang. */
fun ViewGroup.addFoodCards(items: List<FoodItem>, onAdd: (FoodItem) -> Unit = {}, onClick: (FoodItem) -> Unit = {}) {
    removeAllViews()
    items.forEachIndexed { i, item ->
        val v = LayoutInflater.from(context).inflate(R.layout.item_food_card, this, false)
        (v.layoutParams as android.widget.LinearLayout.LayoutParams).apply {
            if (i > 0) marginStart = (12 * resources.displayMetrics.density).toInt()
        }
        v.findViewById<ImageView>(R.id.imgDish).setImageResource(item.imageRes)
        v.findViewById<TextView>(R.id.tvTag).text = item.tag
        v.findViewById<TextView>(R.id.tvName).text = item.name
        v.findViewById<TextView>(R.id.tvMacro).text = item.macro
        v.findViewById<TextView>(R.id.tvPrice).text = item.price
        v.findViewById<android.view.View>(R.id.btnAdd).setOnClickListener { onAdd(item) }
        v.setOnClickListener { onClick(item) }
        addView(v)
    }
}



