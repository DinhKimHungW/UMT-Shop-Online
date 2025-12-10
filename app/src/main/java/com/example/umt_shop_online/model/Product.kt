package com.example.umt_shop_online.model

import com.google.firebase.Timestamp

data class Product(
    var id: String = "",
    var name: String = "",
    var price: Long = 0,
    var imageUrl: String = "",
    var imageUrls: List<String> = emptyList(),
    var category: String = "",
    var description: String = "",
    var isAvailable: Boolean = true,
    var isFeatured: Boolean = false,
    var soldCount: Int = 0,
    var createdAt: Timestamp? = null,
    var updatedAt: Timestamp? = null
)
