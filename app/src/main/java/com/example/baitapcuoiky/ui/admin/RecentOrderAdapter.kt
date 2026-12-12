package com.example.baitapcuoiky.ui.admin

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.R

data class OrderModel(
    val id: String,
    val customerName: String,
    val mealPackage: String,
    val price: String,
    val status: String
)

class RecentOrderAdapter(
    private val orders: List<OrderModel>,
    private val onItemClick: (OrderModel) -> Unit
) : RecyclerView.Adapter<RecentOrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvOrderId: TextView = view.findViewById(R.id.tvOrderId)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvCustomerName: TextView = view.findViewById(R.id.tvCustomerName)
        val tvMealPackage: TextView = view.findViewById(R.id.tvMealPackage)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recent_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.tvOrderId.text = order.id
        holder.tvStatus.text = order.status
        holder.tvCustomerName.text = order.customerName
        holder.tvMealPackage.text = order.mealPackage
        holder.tvPrice.text = order.price

        // Status coloring
        when (order.status) {
            "Đang giao", "Chờ giao hàng" -> holder.tvStatus.setTextColor(0xFFEF6C00.toInt())
            "Đang chuẩn bị", "Đang chế biến", "Chờ chế biến" -> holder.tvStatus.setTextColor(0xFF1976D2.toInt())
            "Hoàn thành", "Đã giao thành công", "Đã hoàn tất" -> holder.tvStatus.setTextColor(0xFF2E7D32.toInt())
            "Đã hủy", "Giao thất bại" -> holder.tvStatus.setTextColor(0xFFC62828.toInt())
            else -> holder.tvStatus.setTextColor(0xFF455A64.toInt())
        }

        holder.itemView.setOnClickListener {
            onItemClick(order)
        }
    }

    override fun getItemCount() = orders.size
}


