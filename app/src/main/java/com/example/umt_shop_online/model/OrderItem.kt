package com.example.umt_shop_online.model

data class OrderItem(
    var productId: String = "",
    var name: String = "",
    var price: Long = 0,
    var quantity: Int = 0,
    var imageUrl: String = ""
)
