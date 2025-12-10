package com.example.umt_shop_online.fragments.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.umt_shop_online.R
import com.example.umt_shop_online.adapters.CartAdapter
import com.example.umt_shop_online.model.Order
import com.example.umt_shop_online.viewmodel.AdminOrderViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

class OrderDetailFragment : Fragment() {

    private val viewModel: AdminOrderViewModel by viewModels()
    private var orderId: String? = null
    private var currentOrder: Order? = null

    companion object {
        private const val ARG_ORDER_ID = "order_id"

        fun newInstance(orderId: String): OrderDetailFragment {
            val fragment = OrderDetailFragment()
            val args = Bundle()
            args.putString(ARG_ORDER_ID, orderId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            orderId = it.getString(ARG_ORDER_ID)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_order_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvOrderId = view.findViewById<TextView>(R.id.tvOrderId)
        val tvOrderDate = view.findViewById<TextView>(R.id.tvOrderDate)
        val tvTotalAmount = view.findViewById<TextView>(R.id.tvTotalAmount)
        val spinnerStatus = view.findViewById<Spinner>(R.id.spinnerStatus)
        val btnUpdateStatus = view.findViewById<Button>(R.id.btnUpdateStatus)
        val rvOrderItems = view.findViewById<RecyclerView>(R.id.rvOrderItems)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)

        rvOrderItems.layoutManager = LinearLayoutManager(context)

        // Setup Spinner
        ArrayAdapter.createFromResource(
            requireContext(),
            R.array.order_status_array,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerStatus.adapter = adapter
        }

        viewModel.currentOrder.observe(viewLifecycleOwner) { order ->
            currentOrder = order
            tvOrderId.text = "Order #${order.id.takeLast(6).uppercase()}"
            
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            tvOrderDate.text = "Date: ${order.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "N/A"}"
            
            val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
            tvTotalAmount.text = formatter.format(order.totalPrice)

            // Set spinner selection
            val statusArray = resources.getStringArray(R.array.order_status_array)
            val statusIndex = statusArray.indexOf(order.status)
            if (statusIndex >= 0) {
                spinnerStatus.setSelection(statusIndex)
            }

            // Reuse CartAdapter for items since it displays product info similarly
            // Or create a simple OrderItemAdapter if CartAdapter has too much cart-specific logic (like remove buttons)
            // For now, let's assume we need a simple adapter. 
            // Since CartAdapter might have delete buttons, let's create a simple inner adapter or reuse if possible.
            // Checking CartAdapter... it likely has update/delete callbacks.
            // Let's create a simple adapter here for read-only view.
            rvOrderItems.adapter = OrderItemsAdapter(order.items)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            btnUpdateStatus.isEnabled = !isLoading
        }

        viewModel.operationSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(context, "Order status updated", Toast.LENGTH_SHORT).show()
                viewModel.resetOperationStatus()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
        }

        btnUpdateStatus.setOnClickListener {
            val newStatus = spinnerStatus.selectedItem.toString()
            if (currentOrder != null && currentOrder!!.status != newStatus) {
                viewModel.updateOrderStatus(currentOrder!!.id, newStatus)
            } else {
                Toast.makeText(context, "No changes to update", Toast.LENGTH_SHORT).show()
            }
        }

        if (orderId != null) {
            viewModel.loadOrder(orderId!!)
        }
    }
    
    // Simple inner adapter for order items
    inner class OrderItemsAdapter(private val items: List<com.example.umt_shop_online.model.OrderItem>) : 
        RecyclerView.Adapter<OrderItemsAdapter.ViewHolder>() {
        
        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvName: TextView = view.findViewById(android.R.id.text1)
            val tvPrice: TextView = view.findViewById(android.R.id.text2)
            
            init {
                // Using simple list item layout for now, or create a custom one
                // Let's use simple_list_item_2 which has 2 text views
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.tvName.text = "${item.name} x${item.quantity}"
            
            val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
            holder.tvPrice.text = formatter.format(item.price * item.quantity)
        }

        override fun getItemCount() = items.size
    }
}
