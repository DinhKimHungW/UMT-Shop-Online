package com.example.umt_shop_online.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.umt_shop_online.model.Product
import com.example.umt_shop_online.repository.ProductRepository

class HomeViewModel : ViewModel() {

    private val productRepository = ProductRepository()

    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> get() = _products

    private val _featuredProduct = MutableLiveData<Product?>()
    val featuredProduct: LiveData<Product?> get() = _featuredProduct

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    init {
        loadData()
    }

    fun loadData() {
        _isLoading.value = true
        
        // Load Featured Product
        productRepository.getFeaturedProduct(
            onSuccess = { product ->
                _featuredProduct.value = product
            },
            onFailure = { e ->
                _error.value = "Failed to load featured: ${e.message}"
            }
        )

        // Load All Products
        productRepository.getProducts(
            onSuccess = { productList ->
                _products.value = productList
                _isLoading.value = false
                
                // Auto-seed if empty (for demo purposes)
                if (productList.isEmpty()) {
                    seedData()
                }
            },
            onFailure = { e ->
                _error.value = "Failed to load products: ${e.message}"
                _isLoading.value = false
            }
        )
    }

    private fun seedData() {
        val sampleProducts = listOf(
            Product(
                name = "Banh Mi UMT",
                price = 15000,
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/0/0c/B%C3%A1nh_m%C3%AC_th%E1%BB%8Bt_n%C6%B0%E1%BB%9Bng.jpg/800px-B%C3%A1nh_m%C3%AC_th%E1%BB%8Bt_n%C6%B0%E1%BB%9Bng.jpg",
                category = "Food",
                description = "Traditional Vietnamese Sandwich with grilled pork.",
                isFeatured = true,
                createdAt = com.google.firebase.Timestamp.now()
            ),
            Product(
                name = "Ca Phe Sua Da",
                price = 20000,
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c8/Ca_phe_sua_da_Vietnam.jpg/600px-Ca_phe_sua_da_Vietnam.jpg",
                category = "Drink",
                description = "Vietnamese Iced Coffee with Condensed Milk.",
                isFeatured = false,
                createdAt = com.google.firebase.Timestamp.now()
            ),
            Product(
                name = "Com Tam",
                price = 35000,
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/b/b0/C%C6%A1m_t%E1%BA%A5m_b%C3%AC_ch%E1%BA%A3.jpg/800px-C%C6%A1m_t%E1%BA%A5m_b%C3%AC_ch%E1%BA%A3.jpg",
                category = "Food",
                description = "Broken Rice with Pork Chop.",
                isFeatured = false,
                createdAt = com.google.firebase.Timestamp.now()
            ),
            Product(
                name = "Tra Dao Cam Sa",
                price = 25000,
                imageUrl = "https://beptruong.edu.vn/wp-content/uploads/2018/05/tra-dao-cam-sa.jpg",
                category = "Drink",
                description = "Peach Tea with Lemongrass and Orange.",
                isFeatured = false,
                createdAt = com.google.firebase.Timestamp.now()
            )
        )

        for (product in sampleProducts) {
            productRepository.addProduct(product)
        }
    }
}
