package com.example.umt_shop_online.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.umt_shop_online.model.Product
import com.example.umt_shop_online.repository.ProductRepository

class FilterViewModel : ViewModel() {

    private val repository = ProductRepository()
    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _products

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun applyFilter(category: String?, sortBy: String?) {
        repository.getFilteredProducts(category, sortBy,
            onSuccess = { productList ->
                _products.value = productList
            },
            onFailure = { e ->
                _error.value = e.message
            }
        )
    }
}
