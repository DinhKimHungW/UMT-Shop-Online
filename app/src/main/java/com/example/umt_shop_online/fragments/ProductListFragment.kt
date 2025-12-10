package com.example.umt_shop_online.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.umt_shop_online.R
import com.example.umt_shop_online.adapters.ProductAdapter
import com.example.umt_shop_online.repository.CartRepository
import com.example.umt_shop_online.repository.ProductRepository

class ProductListFragment : Fragment() {

    private lateinit var productAdapter: ProductAdapter
    private val productRepository = ProductRepository()
    private val cartRepository = CartRepository()
    private var category: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            category = it.getString(ARG_CATEGORY)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_product_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvCategoryTitle = view.findViewById<TextView>(R.id.tvCategoryTitle)
        val rvProducts = view.findViewById<RecyclerView>(R.id.rvProducts)
        val tvNoProducts = view.findViewById<TextView>(R.id.tvNoProducts)
        val btnBack = view.findViewById<View>(R.id.btnBack)

        tvCategoryTitle.text = category ?: "Products"

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        rvProducts.layoutManager = GridLayoutManager(context, 2)
        productAdapter = ProductAdapter(emptyList(),
            onProductClick = { product ->
                val fragment = ProductDetailFragment.newInstance(product.id)
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            },
            onAddToCartClick = { product ->
                cartRepository.addToCart(product.id, 1,
                    onSuccess = {
                        Toast.makeText(context, "Added to cart: ${product.name}", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { e ->
                        Toast.makeText(context, "Failed to add to cart: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        )
        rvProducts.adapter = productAdapter

        loadProducts(tvNoProducts, rvProducts)
    }

    private fun loadProducts(tvNoProducts: TextView, rvProducts: RecyclerView) {
        productRepository.getFilteredProducts(category = category, onSuccess = { products ->
            if (products.isEmpty()) {
                tvNoProducts.visibility = View.VISIBLE
                rvProducts.visibility = View.GONE
                tvNoProducts.text = "No products found in $category"
            } else {
                tvNoProducts.visibility = View.GONE
                rvProducts.visibility = View.VISIBLE
                productAdapter.updateData(products)
            }
        }, onFailure = { e ->
            Toast.makeText(context, "Error loading products: ${e.message}", Toast.LENGTH_SHORT).show()
        })
    }

    companion object {
        private const val ARG_CATEGORY = "category"

        @JvmStatic
        fun newInstance(category: String) =
            ProductListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_CATEGORY, category)
                }
            }
    }
}