package com.example.baitapcuoiky.ui.customer

import com.example.baitapcuoiky.R

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import android.content.res.ColorStateList
import com.google.android.material.card.MaterialCardView

data class Option(val title: String, val sub: String, val iconRes: Int? = null)

/** Dựng danh sách thẻ chọn 1 đáp án (dùng cho mục tiêu, mức vận động, ngân sách). */
class OptionList(
    private val context: Context,
    private val container: ViewGroup,
    private val options: List<Option>,
    selected: Int,
    private val onSelected: (Int) -> Unit
) {
    private val cards = mutableListOf<View>()
    var selected: Int = selected
        private set

    init {
        container.removeAllViews()
        options.forEachIndexed { index, opt ->
            val v = LayoutInflater.from(context).inflate(R.layout.item_option_card, container, false)
            v.findViewById<TextView>(R.id.tvTitle).text = opt.title
            v.findViewById<TextView>(R.id.tvSub).text = opt.sub
            val icon = v.findViewById<ImageView>(R.id.imgIcon)
            if (opt.iconRes != null) icon.setImageResource(opt.iconRes) else icon.visibility = View.GONE
            v.setOnClickListener { select(index); onSelected(index) }
            container.addView(v)
            cards += v
        }
        render()
    }

    private fun select(i: Int) { selected = i; render() }

    private fun render() {
        cards.forEachIndexed { i, v ->
            val card = v.findViewById<MaterialCardView>(R.id.card)
            val check = v.findViewById<ImageView>(R.id.imgCheck)
            val on = i == selected
            card.setCardBackgroundColor(ContextCompat.getColor(context, if (on) R.color.nm_mint else R.color.nm_white))
            card.strokeColor = ContextCompat.getColor(context, if (on) R.color.nm_green_fresh else R.color.nm_border)
            card.strokeWidth = (if (on) 2 else 1) * context.resources.displayMetrics.density.toInt().coerceAtLeast(1)
            check.setImageResource(if (on) R.drawable.ic_circle_check else R.drawable.ic_ring)
            ImageViewCompat.setImageTintList(check, ColorStateList.valueOf(ContextCompat.getColor(context, if (on) R.color.nm_green else R.color.nm_border)))
        }
    }
}



