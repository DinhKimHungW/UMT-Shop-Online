package com.example.umt_shop_online.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.umt_shop_online.R
import java.text.NumberFormat
import java.util.Locale

class ReportAdapter(
    private var stats: List<Pair<String, Long>>,
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<ReportAdapter.StatViewHolder>() {

    class StatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvRevenue: TextView = itemView.findViewById(R.id.tvRevenue)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_report_stat, parent, false)
        return StatViewHolder(view)
    }

    override fun onBindViewHolder(holder: StatViewHolder, position: Int) {
        val (date, revenue) = stats[position]
        holder.tvDate.text = date
        
        val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
        holder.tvRevenue.text = formatter.format(revenue)

        holder.itemView.setOnClickListener {
            onItemClick(date)
        }
    }

    override fun getItemCount(): Int = stats.size
    
    fun updateList(newStats: List<Pair<String, Long>>) {
        stats = newStats
        notifyDataSetChanged()
    }
}
