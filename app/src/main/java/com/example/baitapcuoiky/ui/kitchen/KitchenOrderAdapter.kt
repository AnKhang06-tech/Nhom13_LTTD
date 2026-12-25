package com.example.baitapcuoiky.ui.kitchen

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.R

data class KitchenOrder(
    val id: String,
    val status: String,
    val deadline: String,
    val content: String,
    val hasNote: Boolean
)

class KitchenOrderAdapter(
    private val orders: List<KitchenOrder>,
    private val onItemClick: (KitchenOrder) -> Unit
) : RecyclerView.Adapter<KitchenOrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvOrderId: TextView = view.findViewById(R.id.tvOrderId)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvDeadline: TextView = view.findViewById(R.id.tvDeadline)
        val tvContent: TextView = view.findViewById(R.id.tvContent)
        val llNote: LinearLayout = view.findViewById(R.id.llNote)
        val tvActionText: TextView = view.findViewById(R.id.tvActionText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_kitchen_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.tvOrderId.text = order.id
        holder.tvStatus.text = order.status
        val (textColor, bgColor) = when (order.status) {
            "Chờ làm", "Chờ chế biến", "Chờ xác nhận", "Đang chuẩn bị", "Mới đặt" ->
                Color.parseColor("#E65100") to Color.parseColor("#FFF3E0")
            "Đang làm", "Đang chế biến", "Đang nấu" ->
                Color.parseColor("#1565C0") to Color.parseColor("#E3F2FD")
            "Giao thất bại", "Hủy", "Đã hủy", "Thất bại" ->
                Color.parseColor("#C5221F") to Color.parseColor("#FCE8E6")
            else ->
                Color.parseColor("#186744") to Color.parseColor("#E8F5E9")
        }
        holder.tvStatus.setTextColor(textColor)
        holder.tvStatus.setBackgroundColor(bgColor)
        holder.tvDeadline.text = order.deadline
        holder.tvContent.text = order.content
        holder.llNote.visibility = if (order.hasNote) View.VISIBLE else View.GONE

        holder.tvActionText.text = when (order.status) {
            "Chờ làm", "Chờ chế biến", "Chờ xác nhận", "Đang chuẩn bị", "Mới đặt" ->
                "Xem đơn & bắt đầu →"
            else ->
                "Xem đơn →"
        }

        holder.itemView.setOnClickListener { onItemClick(order) }
    }

    override fun getItemCount() = orders.size
}