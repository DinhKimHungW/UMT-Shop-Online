package com.example.umt_shop_online.models

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey

class Product : RealmObject {
    @PrimaryKey var id: Long = 0
    var name: String = ""
    var price: Double = 0.0
    var description: String = ""
    var imageUrl: String = ""
    var category: String = ""
    var isAvailable: Boolean = true
    var soldCount: Int = 0
}
