package com.example.umt_shop_online.model

import com.google.firebase.Timestamp

data class User(
    var id: String = "",
    var username: String = "",
    var email: String = "",
    var address: String = "",
    var phone: String = "",
    var role: String = "user", // "user" or "admin"
    var createdAt: Timestamp? = null
)
