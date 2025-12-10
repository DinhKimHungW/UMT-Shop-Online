package com.example.umt_shop_online.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.umt_shop_online.model.CartItem
import com.example.umt_shop_online.repository.CartRepository
import com.example.umt_shop_online.repository.OrderRepository

class CheckoutViewModel : ViewModel() {

    private val orderRepository = OrderRepository()
    private val cartRepository = CartRepository()
    
    private val _cartItems = MutableLiveData<List<CartItem>>()
    val cartItems: LiveData<List<CartItem>> = _cartItems

    private val _totalPrice = MutableLiveData<Long>()
    val totalPrice: LiveData<Long> = _totalPrice

    private val _orderSuccess = MutableLiveData<Boolean>()
    val orderSuccess: LiveData<Boolean> = _orderSuccess

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun loadCartItems() {
        cartRepository.getCartItems(
            onSuccess = { items ->
                _cartItems.value = items
                calculateTotal(items)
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

    fun placeOrder(paymentMethod: String) {
        val items = _cartItems.value ?: return
        val total = _totalPrice.value ?: 0

        if (items.isEmpty()) {
            _error.value = "Cart is empty"
            return
        }

        orderRepository.createOrder(items, total, paymentMethod,
            onSuccess = {
                _orderSuccess.value = true
            },
            onFailure = { e ->
                _error.value = e.message
            }
        )
    }
}
