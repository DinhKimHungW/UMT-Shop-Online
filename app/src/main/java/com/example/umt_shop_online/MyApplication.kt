package com.example.umt_shop_online

import android.app.Application
import com.example.umt_shop_online.models.CartItem
import com.example.umt_shop_online.models.Order
import com.example.umt_shop_online.models.Product
import com.example.umt_shop_online.models.User
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration

class MyApplication : Application() {

    companion object {
        lateinit var realm: Realm
    }

    override fun onCreate() {
        super.onCreate()
        val config = RealmConfiguration.Builder(
            schema = setOf(User::class, Product::class, CartItem::class, Order::class)
        )
        .schemaVersion(1)
        .build()
        realm = Realm.open(config)
    }
}
