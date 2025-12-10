package com.example.umt_shop_online.models

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey

class CartItem : RealmObject {
    @PrimaryKey var id: Long = 0
    var product: Product? = null
    var quantity: Int = 1
    var isSelected: Boolean = true
}
