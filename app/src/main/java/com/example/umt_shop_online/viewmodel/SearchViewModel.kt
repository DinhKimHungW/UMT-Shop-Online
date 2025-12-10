package com.example.umt_shop_online.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.umt_shop_online.model.Product
import com.example.umt_shop_online.repository.ProductRepository

class SearchViewModel : ViewModel() {

    private val productRepository = ProductRepository()
    private val _searchResults = MutableLiveData<List<Product>>()
    val searchResults: LiveData<List<Product>> get() = _searchResults

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    fun search(keyword: String) {
        if (keyword.isEmpty()) {
            _searchResults.value = emptyList()
            return
        }

        _isLoading.value = true
        productRepository.searchProducts(keyword,
            onSuccess = { products ->
                _searchResults.value = products
                _isLoading.value = false
            },
            onFailure = {
                _searchResults.value = emptyList()
                _isLoading.value = false
            }
        )
    }
}
