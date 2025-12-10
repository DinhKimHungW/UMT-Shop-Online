package com.example.umt_shop_online.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.umt_shop_online.model.Order
import com.example.umt_shop_online.repository.OrderRepository

class OrderViewModel : ViewModel() {

    private val repository = OrderRepository()
    private val _orders = MutableLiveData<List<Order>>()
    val orders: LiveData<List<Order>> = _orders

    private val _currentOrder = MutableLiveData<Order>()
    val currentOrder: LiveData<Order> = _currentOrder

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun loadOrders() {
        repository.getOrders(
            onSuccess = { orderList ->
                _orders.value = orderList
            },
            onFailure = { e ->
                _error.value = e.message
            }
        )
    }

    fun trackOrder(orderId: String) {
        repository.trackOrder(orderId,
            onUpdate = { order ->
                _currentOrder.value = order
            },
            onFailure = { e ->
                _error.value = e.message
            }
        )
    }

    fun cancelOrder(orderId: String) {
        repository.cancelOrder(orderId,
            onSuccess = {
                // Status update will be reflected via trackOrder listener
            },
            onFailure = { e ->
                _error.value = e.message
            }
        )
    }
}
