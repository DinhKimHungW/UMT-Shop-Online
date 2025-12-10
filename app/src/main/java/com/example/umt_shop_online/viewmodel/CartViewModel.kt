package com.example.umt_shop_online.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.umt_shop_online.model.CartItem
import com.example.umt_shop_online.repository.CartRepository

class CartViewModel : ViewModel() {

    private val repository = CartRepository()
    private val _cartItems = MutableLiveData<List<CartItem>>()
    val cartItems: LiveData<List<CartItem>> = _cartItems

    private val _totalPrice = MutableLiveData<Long>()
    val totalPrice: LiveData<Long> = _totalPrice

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun loadCartItems() {
        repository.getCartItems(
            onSuccess = { items ->
                _cartItems.value = items
                calculateTotal(items)
            },
            onFailure = { e ->
                _error.value = e.message
            }
        )
    }

    fun updateQuantity(productId: String, quantity: Int) {
        repository.updateQuantity(productId, quantity,
            onSuccess = {
                loadCartItems() // Reload to update UI
            },
            onFailure = { e ->
                _error.value = e.message
            }
        )
    }

    fun removeFromCart(productId: String) {
        repository.removeFromCart(productId,
            onSuccess = {
                loadCartItems()
            },
            onFailure = { e ->
                _error.value = e.message
            }
        )
    }

    private fun calculateTotal(items: List<CartItem>) {
        var total: Long = 0
        for (item in items) {
            val price = item.product?.price ?: 0
            total += price * item.quantity
        }
        _totalPrice.value = total
    }
}
