package com.example.umt_shop_online.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.umt_shop_online.R
import com.example.umt_shop_online.adapters.ProductAdapter
import com.example.umt_shop_online.viewmodel.FilterViewModel

class FilterFragment : Fragment() {

    private lateinit var filterViewModel: FilterViewModel
    private lateinit var productAdapter: ProductAdapter
    private lateinit var rgCategory: RadioGroup
    private lateinit var rgSort: RadioGroup
    private lateinit var btnApplyFilter: Button
    private lateinit var rvFilteredProducts: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_filter, container, false)

        filterViewModel = ViewModelProvider(this)[FilterViewModel::class.java]

        rgCategory = view.findViewById(R.id.rgCategory)
        rgSort = view.findViewById(R.id.rgSort)
        btnApplyFilter = view.findViewById(R.id.btnApplyFilter)
        rvFilteredProducts = view.findViewById(R.id.rvFilteredProducts)

        rvFilteredProducts.layoutManager = GridLayoutManager(context, 2)
        productAdapter = ProductAdapter(emptyList(),
            onProductClick = { product ->
                val fragment = ProductDetailFragment.newInstance(product.id)
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            },
            onAddToCartClick = { product ->
                Toast.makeText(context, "Added to cart: ${product.name}", Toast.LENGTH_SHORT).show()
            }
        )
        rvFilteredProducts.adapter = productAdapter

        btnApplyFilter.setOnClickListener {
            applyFilter()
        }

        filterViewModel.products.observe(viewLifecycleOwner) { products ->
            productAdapter.updateData(products)
            if (products.isEmpty()) {
                Toast.makeText(context, "No products found", Toast.LENGTH_SHORT).show()
            }
        }

        filterViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            if (errorMsg != null) {
                Toast.makeText(context, "Error: $errorMsg", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    private fun applyFilter() {
        val selectedCategoryId = rgCategory.checkedRadioButtonId
        val category = when (selectedCategoryId) {
            R.id.rbElectronics -> "Electronics"
            R.id.rbClothing -> "Clothing"
            else -> "All"
        }

        val selectedSortId = rgSort.checkedRadioButtonId
        val sortBy = when (selectedSortId) {
            R.id.rbPriceAsc -> "price_asc"
            R.id.rbPriceDesc -> "price_desc"
            else -> "newest"
        }

        filterViewModel.applyFilter(category, sortBy)
    }
}
