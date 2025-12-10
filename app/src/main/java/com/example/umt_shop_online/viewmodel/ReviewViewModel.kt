package com.example.umt_shop_online.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.umt_shop_online.model.Review
import com.example.umt_shop_online.repository.ReviewRepository

class ReviewViewModel : ViewModel() {

    private val repository = ReviewRepository()
    private val _reviews = MutableLiveData<List<Review>>()
    val reviews: LiveData<List<Review>> = _reviews

    private val _reviewSubmitted = MutableLiveData<Boolean>()
    val reviewSubmitted: LiveData<Boolean> = _reviewSubmitted

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun loadReviews(productId: String) {
        repository.getReviews(productId,
            onSuccess = { reviewList ->
                _reviews.value = reviewList
            },
            onFailure = { e ->
                _error.value = e.message
            }
        )
    }

    fun submitReview(productId: String, rating: Float, comment: String) {
        repository.addReview(productId, rating, comment,
            onSuccess = {
                _reviewSubmitted.value = true
            },
            onFailure = { e ->
                _error.value = e.message
            }
        )
    }
}
