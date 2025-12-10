package com.example.umt_shop_online.repository

import com.example.umt_shop_online.model.CartItem
import com.example.umt_shop_online.model.Order
import com.example.umt_shop_online.model.OrderItem
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class OrderRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val cartRepository = CartRepository()

    fun createOrder(
        items: List<CartItem>,
        totalPrice: Long,
        paymentMethod: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val userId = auth.currentUser?.uid ?: return
        
        val orderItems = items.map { 
            OrderItem(
                productId = it.productId,
                name = it.product?.name ?: "",
                price = it.product?.price ?: 0,
                quantity = it.quantity,
                imageUrl = it.product?.imageUrl ?: ""
            )
        }

        val order = Order(
            userId = userId,
            items = orderItems,
            totalPrice = totalPrice,
            paymentMethod = paymentMethod,
            status = "NEW",
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )

        firestore.collection("orders").add(order)
            .addOnSuccessListener { 
                clearCart(onSuccess, onFailure)
            }
            .addOnFailureListener { onFailure(it) }
    }

    private fun clearCart(onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val userId = auth.currentUser?.uid ?: return
        val cartRef = firestore.collection("carts").document(userId).collection("items")

        cartRef.get().addOnSuccessListener { documents ->
            val batch = firestore.batch()
            for (doc in documents) {
                batch.delete(doc.reference)
            }
            batch.commit()
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { onFailure(it) }
        }.addOnFailureListener { onFailure(it) }
    }

    fun getOrders(onSuccess: (List<Order>) -> Unit, onFailure: (Exception) -> Unit) {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            onFailure(Exception("User not logged in"))
            return
        }
        
        // Removed orderBy("createdAt") to avoid FAILED_PRECONDITION (missing index)
        firestore.collection("orders")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { documents ->
                val orders = mutableListOf<Order>()
                for (doc in documents) {
                    val order = doc.toObject(Order::class.java)
                    order.id = doc.id
                    orders.add(order)
                }
                // Sort client-side
                orders.sortByDescending { it.createdAt }
                onSuccess(orders)
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun trackOrder(orderId: String, onUpdate: (Order) -> Unit, onFailure: (Exception) -> Unit) {
        firestore.collection("orders").document(orderId)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    onFailure(e)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val order = snapshot.toObject(Order::class.java)
                    order?.id = snapshot.id
                    if (order != null) {
                        onUpdate(order)
                    }
                }
            }
    }

    fun cancelOrder(orderId: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        firestore.collection("orders").document(orderId)
            .update("status", "CANCELLED")
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }
}
