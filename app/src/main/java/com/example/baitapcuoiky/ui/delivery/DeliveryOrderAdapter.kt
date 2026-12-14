package com.example.baitapcuoiky.ui.delivery

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.R

data class DeliveryOrder(
    val id: String,
    val status: String,
    val customerName: String,
    val address: String,
    val time: String,
    val cod: String,
    val distance: String
)

class DeliveryOrderAdapter(
    private val orders: List<DeliveryOrder>,
    private val onItemClick: (DeliveryOrder) -> Unit
) : RecyclerView.Adapter<DeliveryOrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvOrderId: TextView = view.findViewById(R.id.tvOrderId)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvCustomerName: TextView = view.findViewById(R.id.tvCustomerName)
        val tvAddress: TextView = view.findViewById(R.id.tvAddress)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val tvCod: TextView = view.findViewById(R.id.tvCod)
        val tvDistance: TextView = view.findViewById(R.id.tvDistance)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_delivery_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.tvOrderId.text = order.id
        holder.tvStatus.text = order.status
        holder.tvCustomerName.text = order.customerName
        holder.tvAddress.text = order.address
        holder.tvTime.text = order.time
        holder.tvCod.text = order.cod
        holder.tvDistance.text = order.distance

        holder.itemView.setOnClickListener { onItemClick(order) }
    }

    override fun getItemCount(): Int = orders.size
}