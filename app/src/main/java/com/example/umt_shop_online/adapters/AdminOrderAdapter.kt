package com.example.umt_shop_online.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.umt_shop_online.R
import com.example.umt_shop_online.model.Order
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

class AdminOrderAdapter(
    private var orders: List<Order>,
    private val onViewDetailsClick: (Order) -> Unit
) : RecyclerView.Adapter<AdminOrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvOrderId: TextView = itemView.findViewById(R.id.tvOrderId)
        val tvOrderStatus: TextView = itemView.findViewById(R.id.tvOrderStatus)
        val tvOrderDate: TextView = itemView.findViewById(R.id.tvOrderDate)
        val tvOrderTotal: TextView = itemView.findViewById(R.id.tvOrderTotal)
        val btnViewDetails: Button = itemView.findViewById(R.id.btnViewDetails)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_admin_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.tvOrderId.text = "Order #${order.id.takeLast(6).uppercase()}"
        holder.tvOrderStatus.text = order.status
        
        // Color code status
        when (order.status) {
            "NEW" -> holder.tvOrderStatus.setTextColor(Color.BLUE)
            "PROCESSING" -> holder.tvOrderStatus.setTextColor(Color.parseColor("#FFA500")) // Orange
            "COMPLETED" -> holder.tvOrderStatus.setTextColor(Color.GREEN)
            "CANCELLED" -> holder.tvOrderStatus.setTextColor(Color.RED)
            else -> holder.tvOrderStatus.setTextColor(Color.BLACK)
        }

        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        holder.tvOrderDate.text = "Date: ${order.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "N/A"}"

        val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
        holder.tvOrderTotal.text = "Total: ${formatter.format(order.totalPrice)}"

        holder.btnViewDetails.setOnClickListener { onViewDetailsClick(order) }
    }

    override fun getItemCount(): Int = orders.size
    
    fun updateList(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }
}
