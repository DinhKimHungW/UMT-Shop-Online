package com.example.umt_shop_online.model

import com.google.firebase.Timestamp

data class CartItem(
    var productId: String = "",
    var quantity: Int = 0,
    var addedAt: Timestamp? = null,
    // Helper fields for UI (fetched from Product collection)
    var product: Product? = null
)
