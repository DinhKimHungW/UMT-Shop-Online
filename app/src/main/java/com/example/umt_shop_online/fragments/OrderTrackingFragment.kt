package com.example.umt_shop_online.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.umt_shop_online.R
import com.example.umt_shop_online.viewmodel.OrderViewModel
import java.text.NumberFormat
import java.util.Locale

class OrderTrackingFragment : Fragment() {

    private lateinit var orderViewModel: OrderViewModel
    private lateinit var tvOrderId: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvOrderItems: TextView
    private lateinit var tvTotalPrice: TextView
    private lateinit var btnCancelOrder: android.widget.Button
    private var orderId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            orderId = it.getString("orderId")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_order_tracking, container, false)

        orderViewModel = ViewModelProvider(this)[OrderViewModel::class.java]

        tvOrderId = view.findViewById(R.id.tvOrderId)
        tvStatus = view.findViewById(R.id.tvStatus)
        tvOrderItems = view.findViewById(R.id.tvOrderItems)
        tvTotalPrice = view.findViewById(R.id.tvTotalPrice)
        btnCancelOrder = view.findViewById(R.id.btnCancelOrder)

        orderViewModel.currentOrder.observe(viewLifecycleOwner) { order ->
            if (order != null) {
                tvOrderId.text = "Order #${order.id.takeLast(6).uppercase()}"
                tvStatus.text = order.status

                when (order.status) {
                    "NEW" -> {
                        tvStatus.setTextColor(Color.BLUE)
                        btnCancelOrder.visibility = View.VISIBLE
                    }
                    "PROCESSING" -> {
                        tvStatus.setTextColor(Color.parseColor("#FFA500"))
                        btnCancelOrder.visibility = View.GONE
                    }
                    "COMPLETED" -> {
                        tvStatus.setTextColor(Color.GREEN)
                        btnCancelOrder.visibility = View.GONE
                    }
                    "CANCELLED" -> {
                        tvStatus.setTextColor(Color.RED)
                        btnCancelOrder.visibility = View.GONE
                    }
                    else -> {
                        tvStatus.setTextColor(Color.GRAY)
                        btnCancelOrder.visibility = View.GONE
                    }
                }

                val itemsBuilder = StringBuilder()
                for (item in order.items) {
                    itemsBuilder.append("- ${item.name} x ${item.quantity}\n")
                }
                tvOrderItems.text = itemsBuilder.toString()

                val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
                tvTotalPrice.text = formatter.format(order.totalPrice)
            }
        }

        btnCancelOrder.setOnClickListener {
            android.app.AlertDialog.Builder(context)
                .setTitle("Cancel Order")
                .setMessage("Are you sure you want to cancel this order?")
                .setPositiveButton("Yes") { _, _ ->
                    orderId?.let { id ->
                        orderViewModel.cancelOrder(id)
                    }
                }
                .setNegativeButton("No", null)
                .show()
        }

        orderId?.let { id ->
            orderViewModel.trackOrder(id)
        }

        return view
    }
    
    companion object {
        @JvmStatic
        fun newInstance(orderId: String) =
            OrderTrackingFragment().apply {
                arguments = Bundle().apply {
                    putString("orderId", orderId)
                }
            }
    }
}
