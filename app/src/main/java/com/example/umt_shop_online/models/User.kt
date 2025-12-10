package com.example.umt_shop_online.models

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey

class User : RealmObject {
    @PrimaryKey var username: String = ""
    var password: String = ""
    var email: String = ""
    var phone: String = ""
    var address: String = ""
}
