package com.example.umt_shop_online.models

import io.realm.kotlin.types.RealmList
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import io.realm.kotlin.ext.realmListOf

class Order : RealmObject {
    @PrimaryKey var orderId: String = ""
    var userId: String = ""
    var date: String = ""
    var status: Int = 0
    var totalAmount: Double = 0.0
    var paymentMethod: String = ""
    var items: RealmList<CartItem> = realmListOf()
}
