package com.example.umt_shop_online

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.umt_shop_online.models.CartItem
import com.example.umt_shop_online.models.Order
import io.realm.kotlin.ext.query
import io.realm.kotlin.ext.realmListOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class CheckoutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        val cartItems = MyApplication.realm.query<CartItem>().find()
        
        var subtotal = 0.0
        for (item in cartItems) {
            item.product?.let {
                subtotal += it.price * item.quantity
            }
        }
        val deliveryFee = 15000.0
        val total = subtotal + deliveryFee

        findViewById<TextView>(R.id.tvCheckoutSubtotal).text = "${subtotal}đ"
        findViewById<TextView>(R.id.tvCheckoutTotal).text = "${total}đ"

        findViewById<Button>(R.id.btnPlaceOrder).setOnClickListener {
            placeOrder(total)
        }
    }

    private fun placeOrder(totalAmount: Double) {
        val paymentMethod = if (findViewById<RadioButton>(R.id.rbCOD).isChecked) "COD" else "Banking"
        val cartItems = MyApplication.realm.query<CartItem>().find()

        MyApplication.realm.writeBlocking {
            // Create Order
            val order = Order().apply {
                orderId = "#ORD${System.currentTimeMillis()}"
                userId = "user" // Hardcoded for now
                date = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
                status = 0 // Processing
                this.totalAmount = totalAmount
                this.paymentMethod = paymentMethod
                
                
                val orderItems = realmListOf<CartItem>()
                for (item in cartItems) {
                    val product = item.product
                    val latestProduct = if (product != null) query<com.example.umt_shop_online.models.Product>("id == $0", product.id).first().find() else null
                    
                    val newItem = copyToRealm(CartItem().apply {
                        this.id = System.currentTimeMillis() + (0..10000).random()
                        this.product = latestProduct
                        this.quantity = item.quantity
                        this.isSelected = item.isSelected
                    })
                    orderItems.add(newItem)
                }
                this.items = orderItems
            }
            copyToRealm(order)

            // Clear Cart
            delete(query<CartItem>())
        }

        Toast.makeText(this, "Order Placed Successfully!", Toast.LENGTH_LONG).show()
        
        // Navigate back to Home or Order History
        // For now, back to Main
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}
