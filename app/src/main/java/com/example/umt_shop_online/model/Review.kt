package com.example.umt_shop_online.model

import com.google.firebase.Timestamp

data class Review(
    var id: String = "",
    var userId: String = "",
    var productId: String = "",
    var rating: Float = 0f,
    var comment: String = "",
    var imageUrl: String = "",
    var createdAt: Timestamp? = null
)
