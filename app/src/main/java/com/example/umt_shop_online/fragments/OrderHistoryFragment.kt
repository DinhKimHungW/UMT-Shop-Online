package com.example.umt_shop_online.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.umt_shop_online.R
import com.example.umt_shop_online.adapters.OrderAdapter
import com.example.umt_shop_online.viewmodel.OrderViewModel

class OrderHistoryFragment : Fragment() {

    private lateinit var orderViewModel: OrderViewModel
    private lateinit var orderAdapter: OrderAdapter
    private lateinit var rvOrders: RecyclerView
    private lateinit var tvNoOrders: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_order_history, container, false)

        orderViewModel = ViewModelProvider(this)[OrderViewModel::class.java]
        rvOrders = view.findViewById(R.id.rvOrders)
        tvNoOrders = view.findViewById(R.id.tvNoOrders)
        
        val btnBack = view.findViewById<View>(R.id.btnBack)
        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        rvOrders.layoutManager = LinearLayoutManager(context)
        orderAdapter = OrderAdapter(emptyList(),
            onOrderClick = { order ->
                // Navigate to Order Tracking (US-08)
                val fragment = OrderTrackingFragment.newInstance(order.id)
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        )
        rvOrders.adapter = orderAdapter

        orderViewModel.orders.observe(viewLifecycleOwner) { orders ->
            if (orders.isEmpty()) {
                tvNoOrders.visibility = View.VISIBLE
                rvOrders.visibility = View.GONE
            } else {
                tvNoOrders.visibility = View.GONE
                rvOrders.visibility = View.VISIBLE
                orderAdapter.updateData(orders)
            }
        }

        orderViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            if (errorMsg != null) {
                Toast.makeText(context, "Error: $errorMsg", Toast.LENGTH_SHORT).show()
            }
        }

        orderViewModel.loadOrders()

        return view
    }
}
