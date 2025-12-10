package com.example.umt_shop_online.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.umt_shop_online.model.Order
import com.example.umt_shop_online.repository.AdminRepository

class AdminOrderViewModel : ViewModel() {

    private val repository = AdminRepository()

    private val _orders = MutableLiveData<List<Order>>()
    val orders: LiveData<List<Order>> = _orders

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private val _currentOrder = MutableLiveData<Order>()
    val currentOrder: LiveData<Order> = _currentOrder

    private val _operationSuccess = MutableLiveData<Boolean>()
    val operationSuccess: LiveData<Boolean> = _operationSuccess

    fun loadOrders(status: String? = null, startDate: Long? = null, endDate: Long? = null) {
        _isLoading.value = true
        
        val start = if (startDate != null) java.util.Date(startDate) else null
        val end = if (endDate != null) java.util.Date(endDate) else null

        repository.getOrders(status, start, end,
            onSuccess = { orderList ->
                _orders.value = orderList
                _isLoading.value = false
            },
            onFailure = { e ->
                _error.value = e.message
                _isLoading.value = false
            }
        )
    }

    fun loadOrder(orderId: String) {
        _isLoading.value = true
        repository.getOrder(orderId,
            onSuccess = { order ->
                _currentOrder.value = order
                _isLoading.value = false
            },
            onFailure = { e ->
                _error.value = e.message
                _isLoading.value = false
            }
        )
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        _isLoading.value = true
        repository.updateOrderStatus(orderId, newStatus,
            onSuccess = {
                _isLoading.value = false
                _operationSuccess.value = true
                // Reload orders to reflect changes
                loadOrders() 
            },
            onFailure = { e ->
                _isLoading.value = false
                _error.value = e.message
            }
        )
    }
    
    fun resetOperationStatus() {
        _operationSuccess.value = false
    }
}
