package com.example.umt_shop_online.fragments.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.umt_shop_online.R
import com.example.umt_shop_online.adapters.ProductAdapter
import com.example.umt_shop_online.viewmodel.DashboardViewModel
import java.text.NumberFormat
import java.util.Locale

class DashboardFragment : Fragment() {

    private val viewModel: DashboardViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvRevenue = view.findViewById<TextView>(R.id.tvRevenue)
        val tvOrders = view.findViewById<TextView>(R.id.tvOrders)
        val rvTopProducts = view.findViewById<RecyclerView>(R.id.rvTopProducts)

        // Setup RecyclerView
        rvTopProducts.layoutManager = LinearLayoutManager(context)
        
        // Observe ViewModel
        viewModel.totalRevenue.observe(viewLifecycleOwner) { revenue ->
            val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
            tvRevenue.text = formatter.format(revenue)
        }

        viewModel.totalOrders.observe(viewLifecycleOwner) { orders ->
            tvOrders.text = orders.toString()
        }

        // Click listeners for Revenue and Orders to show today's orders
        val openTodayOrders = View.OnClickListener {
            val calendar = java.util.Calendar.getInstance()
            calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
            calendar.set(java.util.Calendar.MINUTE, 0)
            calendar.set(java.util.Calendar.SECOND, 0)
            calendar.set(java.util.Calendar.MILLISECOND, 0)
            val startOfDay = calendar.timeInMillis

            calendar.set(java.util.Calendar.HOUR_OF_DAY, 23)
            calendar.set(java.util.Calendar.MINUTE, 59)
            calendar.set(java.util.Calendar.SECOND, 59)
            val endOfDay = calendar.timeInMillis

            parentFragmentManager.beginTransaction()
                .replace(R.id.admin_fragment_container, OrderListFragment.newInstance(startOfDay, endOfDay))
                .addToBackStack(null)
                .commit()
        }

        // Assuming the TextViews are inside CardViews or Layouts that we can click
        // Or we can just set listener on the TextViews themselves for simplicity if IDs are not on parents
        // Looking at XML, tvRevenue and tvOrders are inside LinearLayouts inside CardViews.
        // We can try to find the parent CardViews if they had IDs, but they don't in the snippet I saw.
        // So I'll set it on the TextViews and their immediate parents if possible, or just TextViews.
        tvRevenue.setOnClickListener(openTodayOrders)
        tvOrders.setOnClickListener(openTodayOrders)
        // Also try to set on parent if possible
        (tvRevenue.parent as? View)?.setOnClickListener(openTodayOrders)
        (tvOrders.parent as? View)?.setOnClickListener(openTodayOrders)

        viewModel.topProducts.observe(viewLifecycleOwner) { products ->
            // Using ProductAdapter, passing empty lambdas for clicks for now
            val adapter = ProductAdapter(products, 
                onProductClick = { product ->
                    // Navigate to Edit Product
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.admin_fragment_container, AddEditProductFragment.newInstance(product.id))
                        .addToBackStack(null)
                        .commit()
                },
                onAddToCartClick = { /* No action in admin dashboard */ }
            )
            rvTopProducts.adapter = adapter
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
        }

        // Load data
        viewModel.loadDashboardStats()

        // Navigation Buttons
        setupNavigation(view)
    }

    private fun setupNavigation(view: View) {
        view.findViewById<View>(R.id.btnSettings).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.admin_fragment_container, SettingsFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}
