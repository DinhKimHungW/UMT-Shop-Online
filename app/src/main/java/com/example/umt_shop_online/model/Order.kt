package com.example.umt_shop_online.model

import com.google.firebase.Timestamp

data class Order(
    var id: String = "",
    var userId: String = "",
    var items: List<OrderItem> = emptyList(),
    var totalPrice: Long = 0,
    var paymentMethod: String = "",
    var status: String = "NEW", // NEW, PROCESSING, COMPLETED, CANCELLED
    var createdAt: Timestamp? = null,
    var updatedAt: Timestamp? = null
)
