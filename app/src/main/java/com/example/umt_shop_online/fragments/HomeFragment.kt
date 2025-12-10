package com.example.umt_shop_online.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.umt_shop_online.R
import com.example.umt_shop_online.adapters.ProductAdapter
import com.example.umt_shop_online.repository.CartRepository
import com.example.umt_shop_online.viewmodel.HomeViewModel

import android.widget.TextView
import androidx.cardview.widget.CardView
import com.bumptech.glide.Glide
import java.text.NumberFormat
import java.util.Locale

class HomeFragment : Fragment() {

    private lateinit var homeViewModel: HomeViewModel
    private lateinit var productAdapter: ProductAdapter
    private val cartRepository = CartRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        homeViewModel = ViewModelProvider(this)[HomeViewModel::class.java]

        view.findViewById<ImageView>(R.id.btnSearch).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SearchFragment())
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<View>(R.id.btnFilter).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, FilterFragment())
                .addToBackStack(null)
                .commit()
        }

        // Setup RecyclerView
        val rvProducts = view.findViewById<RecyclerView>(R.id.rvProducts)
        rvProducts.layoutManager = GridLayoutManager(context, 2)
        rvProducts.isNestedScrollingEnabled = false // Important for NestedScrollView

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

        // Featured Product UI
        val cvFeatured = view.findViewById<CardView>(R.id.cvFeatured)
        val tvFeaturedName = view.findViewById<TextView>(R.id.tvFeaturedName)
        val tvFeaturedPrice = view.findViewById<TextView>(R.id.tvFeaturedPrice)
        val ivFeaturedImage = view.findViewById<ImageView>(R.id.ivFeaturedImage)
        val btnFeaturedMore = view.findViewById<View>(R.id.btnFeaturedMore)
        val btnFeaturedAddToCart = view.findViewById<View>(R.id.btnFeaturedAddToCart)

        homeViewModel.products.observe(viewLifecycleOwner) { products ->
            productAdapter.updateData(products)
        }

        homeViewModel.featuredProduct.observe(viewLifecycleOwner) { product ->
            if (product != null) {
                cvFeatured.visibility = View.VISIBLE
                tvFeaturedName.text = product.name
                
                val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
                tvFeaturedPrice.text = formatter.format(product.price)

                if (product.imageUrl.isNotEmpty()) {
                    Glide.with(this)
                        .load(product.imageUrl)
                        .placeholder(R.drawable.ic_image_placeholder)
                        .into(ivFeaturedImage)
                }
                
                btnFeaturedMore.setOnClickListener {
                    val fragment = ProductDetailFragment.newInstance(product.id)
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .addToBackStack(null)
                        .commit()
                }

                btnFeaturedAddToCart.setOnClickListener {
                    cartRepository.addToCart(product.id, 1,
                        onSuccess = {
                            Toast.makeText(context, "Added to cart: ${product.name}", Toast.LENGTH_SHORT).show()
                        },
                        onFailure = { e ->
                            Toast.makeText(context, "Failed to add to cart: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                cvFeatured.setOnClickListener {
                    val fragment = ProductDetailFragment.newInstance(product.id)
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .addToBackStack(null)
                        .commit()
                }
            } else {
                cvFeatured.visibility = View.GONE
            }
        }

        homeViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            if (errorMsg != null) {
                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
