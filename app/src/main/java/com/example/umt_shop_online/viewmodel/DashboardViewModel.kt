package com.example.umt_shop_online.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.umt_shop_online.model.Product
import com.example.umt_shop_online.repository.AdminRepository

class DashboardViewModel : ViewModel() {

    private val repository = AdminRepository()

    private val _totalRevenue = MutableLiveData<Long>()
    val totalRevenue: LiveData<Long> = _totalRevenue

    private val _totalOrders = MutableLiveData<Int>()
    val totalOrders: LiveData<Int> = _totalOrders

    private val _topProducts = MutableLiveData<List<Product>>()
    val topProducts: LiveData<List<Product>> = _topProducts

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun loadDashboardStats() {
        repository.getDashboardStats(
            onSuccess = { revenue, orders, products ->
                _totalRevenue.value = revenue
                _totalOrders.value = orders
                _topProducts.value = products
            },
            onFailure = { e ->
                _error.value = e.message
            }
        )
    }
}
