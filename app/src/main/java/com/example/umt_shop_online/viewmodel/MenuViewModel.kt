package com.example.umt_shop_online.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.umt_shop_online.model.Product
import com.example.umt_shop_online.repository.AdminRepository
import android.net.Uri

class MenuViewModel : ViewModel() {

    private val repository = AdminRepository()

    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _products

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error
    
    private val _operationSuccess = MutableLiveData<Boolean>()
    val operationSuccess: LiveData<Boolean> = _operationSuccess

    fun loadProducts() {
        _isLoading.value = true
        repository.getProducts(
            onSuccess = { productList ->
                _products.value = productList
                _isLoading.value = false
            },
            onFailure = { e ->
                _error.value = e.message
                _isLoading.value = false
            }
        )
    }

    fun addProduct(product: Product) {
        _isLoading.value = true
        repository.addProduct(product,
            onSuccess = {
                _isLoading.value = false
                _operationSuccess.value = true
                loadProducts() // Refresh list
            },
            onFailure = { e ->
                _isLoading.value = false
                _error.value = e.message
            }
        )
    }

    fun updateProduct(product: Product) {
        _isLoading.value = true
        repository.updateProduct(product,
            onSuccess = {
                _isLoading.value = false
                _operationSuccess.value = true
                loadProducts() // Refresh list
            },
            onFailure = { e ->
                _isLoading.value = false
                _error.value = e.message
            }
        )
    }

    fun deleteProduct(productId: String) {
        _isLoading.value = true
        repository.deleteProduct(productId,
            onSuccess = {
                _isLoading.value = false
                _operationSuccess.value = true
                loadProducts() // Refresh list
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

    fun uploadImage(uri: Uri, onSuccess: (String) -> Unit) {
        _isLoading.value = true
        repository.uploadProductImage(uri,
            onSuccess = { url ->
                _isLoading.value = false
                onSuccess(url)
            },
            onFailure = { e ->
                _isLoading.value = false
                _error.value = e.message
            }
        )
    }

    fun uploadImages(uris: List<Uri>, onSuccess: (List<String>) -> Unit) {
        _isLoading.value = true
        val uploadedUrls = java.util.Collections.synchronizedList(mutableListOf<String>())
        val totalImages = uris.size
        var completedCount = 0
        var hasError = false

        if (uris.isEmpty()) {
            _isLoading.value = false
            onSuccess(emptyList())
            return
        }

        for (uri in uris) {
            repository.uploadProductImage(uri,
                onSuccess = { url ->
                    if (hasError) return@uploadProductImage

                    uploadedUrls.add(url)
                    completedCount++
                    
                    if (completedCount == totalImages) {
                        _isLoading.postValue(false)
                        onSuccess(uploadedUrls.toList())
                    }
                },
                onFailure = { e ->
                    if (!hasError) {
                        hasError = true
                        _isLoading.postValue(false)
                        _error.postValue("Failed to upload image: ${e.message}")
                    }
                }
            )
        }
    }
}
