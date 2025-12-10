package com.example.umt_shop_online.fragments.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.umt_shop_online.R
import com.example.umt_shop_online.adapters.AdminOrderAdapter
import com.example.umt_shop_online.viewmodel.AdminOrderViewModel

class OrderListFragment : Fragment() {

    private val viewModel: AdminOrderViewModel by viewModels()
    private lateinit var adapter: AdminOrderAdapter
    private var startDate: Long? = null
    private var endDate: Long? = null

    companion object {
        private const val ARG_START_DATE = "start_date"
        private const val ARG_END_DATE = "end_date"

        fun newInstance(startDate: Long, endDate: Long): OrderListFragment {
            val fragment = OrderListFragment()
            val args = Bundle()
            args.putLong(ARG_START_DATE, startDate)
            args.putLong(ARG_END_DATE, endDate)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            if (it.containsKey(ARG_START_DATE)) {
                startDate = it.getLong(ARG_START_DATE)
                endDate = it.getLong(ARG_END_DATE)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_order_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvOrders = view.findViewById<RecyclerView>(R.id.rvOrders)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)
        val btnFilterAll = view.findViewById<Button>(R.id.btnFilterAll)
        val btnFilterNew = view.findViewById<Button>(R.id.btnFilterNew)
        val btnFilterProcessing = view.findViewById<Button>(R.id.btnFilterProcessing)
        val tvFilterInfo = view.findViewById<android.widget.TextView>(R.id.tvFilterInfo) // Assuming you might add this to layout, or just toast

        rvOrders.layoutManager = LinearLayoutManager(context)

        viewModel.orders.observe(viewLifecycleOwner) { orders ->
            adapter = AdminOrderAdapter(orders) { order ->
                // Navigate to Order Detail (AD-04)
                parentFragmentManager.beginTransaction()
                   .replace(R.id.admin_fragment_container, OrderDetailFragment.newInstance(order.id))
                   .addToBackStack(null)
                   .commit()
            }
            rvOrders.adapter = adapter
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
        }

        // Filters
        btnFilterAll.setOnClickListener { viewModel.loadOrders(null, startDate, endDate) }
        btnFilterNew.setOnClickListener { viewModel.loadOrders("NEW", startDate, endDate) }
        btnFilterProcessing.setOnClickListener { viewModel.loadOrders("PROCESSING", startDate, endDate) }

        // Initial load
        viewModel.loadOrders(null, startDate, endDate)
        
        if (startDate != null) {
             val dateFormat = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
             val dateStr = dateFormat.format(java.util.Date(startDate!!))
             tvFilterInfo.text = "Filtering by date: $dateStr"
             tvFilterInfo.visibility = View.VISIBLE
        } else {
             tvFilterInfo.visibility = View.GONE
        }
    }
}
