package com.example.umt_shop_online.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.umt_shop_online.R
import com.example.umt_shop_online.adapters.ProductAdapter
import com.example.umt_shop_online.repository.CartRepository
import com.example.umt_shop_online.viewmodel.SearchViewModel

class SearchFragment : Fragment() {

    private lateinit var searchViewModel: SearchViewModel
    private lateinit var productAdapter: ProductAdapter
    private val cartRepository = CartRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_search, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        searchViewModel = ViewModelProvider(this)[SearchViewModel::class.java]

        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        val rvSearchResults = view.findViewById<RecyclerView>(R.id.rvSearchResults)

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        rvSearchResults.layoutManager = LinearLayoutManager(context)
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
        rvSearchResults.adapter = productAdapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchViewModel.search(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        searchViewModel.searchResults.observe(viewLifecycleOwner) { products ->
            productAdapter.updateData(products)
        }
    }
}
