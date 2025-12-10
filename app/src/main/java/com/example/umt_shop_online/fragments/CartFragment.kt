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
import com.example.umt_shop_online.adapters.CartAdapter
import com.example.umt_shop_online.viewmodel.CartViewModel
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class CartFragment : Fragment() {

    private lateinit var cartViewModel: CartViewModel
    private lateinit var cartAdapter: CartAdapter
    private lateinit var rvCartItems: RecyclerView
    private lateinit var tvTotalPrice: TextView
    private lateinit var btnCheckout: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_cart, container, false)

        cartViewModel = ViewModelProvider(this)[CartViewModel::class.java]

        rvCartItems = view.findViewById(R.id.rvCartItems)
        tvTotalPrice = view.findViewById(R.id.tvTotalPrice)
        btnCheckout = view.findViewById(R.id.btnCheckout)

        rvCartItems.layoutManager = LinearLayoutManager(context)
        cartAdapter = CartAdapter(emptyList(),
            onQuantityChanged = { cartItem, newQuantity ->
                cartViewModel.updateQuantity(cartItem.productId, newQuantity)
            },
            onRemoveClick = { cartItem ->
                cartViewModel.removeFromCart(cartItem.productId)
            }
        )
        rvCartItems.adapter = cartAdapter

        cartViewModel.cartItems.observe(viewLifecycleOwner) { items ->
            cartAdapter.updateData(items)
        }

        cartViewModel.totalPrice.observe(viewLifecycleOwner) { total ->
            val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
            tvTotalPrice.text = formatter.format(total)
        }

        cartViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            if (errorMsg != null) {
                Toast.makeText(context, "Error: $errorMsg", Toast.LENGTH_SHORT).show()
            }
        }

        btnCheckout.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, CheckoutFragment())
                .addToBackStack(null)
                .commit()
        }

        cartViewModel.loadCartItems()

        return view
    }
}
