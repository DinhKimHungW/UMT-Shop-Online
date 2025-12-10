package com.example.umt_shop_online.repository

import com.example.umt_shop_online.model.CartItem
import com.example.umt_shop_online.model.Product
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CartRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val productRepository = ProductRepository()

    fun addToCart(productId: String, quantity: Int = 1, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val userId = auth.currentUser?.uid ?: return
        val cartRef = firestore.collection("carts").document(userId).collection("items").document(productId)

        cartRef.get().addOnSuccessListener { document ->
            if (document.exists()) {
                val currentQuantity = document.getLong("quantity")?.toInt() ?: 0
                cartRef.update("quantity", currentQuantity + quantity)
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { onFailure(it) }
            } else {
                val cartItem = hashMapOf(
                    "quantity" to quantity,
                    "addedAt" to Timestamp.now()
                )
                cartRef.set(cartItem)
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { onFailure(it) }
            }
        }.addOnFailureListener { onFailure(it) }
    }

    fun getCartItems(onSuccess: (List<CartItem>) -> Unit, onFailure: (Exception) -> Unit) {
        val userId = auth.currentUser?.uid ?: return
        val cartRef = firestore.collection("carts").document(userId).collection("items")

        cartRef.get().addOnSuccessListener { documents ->
            val cartItems = mutableListOf<CartItem>()
            val totalItems = documents.size()
            var loadedItems = 0

            if (totalItems == 0) {
                onSuccess(emptyList())
                return@addOnSuccessListener
            }

            for (doc in documents) {
                val productId = doc.id
                val quantity = doc.getLong("quantity")?.toInt() ?: 0
                val addedAt = doc.getTimestamp("addedAt")

                val cartItem = CartItem(productId, quantity, addedAt)

                productRepository.getProductById(productId,
                    onSuccess = { product ->
                        cartItem.product = product
                        cartItems.add(cartItem)
                        loadedItems++
                        if (loadedItems == totalItems) {
                            onSuccess(cartItems)
                        }
                    },
                    onFailure = {
                        // Even if product load fails, we count it to avoid hanging
                        loadedItems++
                        if (loadedItems == totalItems) {
                            onSuccess(cartItems)
                        }
                    }
                )
            }
        }.addOnFailureListener { onFailure(it) }
    }

    fun updateQuantity(productId: String, quantity: Int, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val userId = auth.currentUser?.uid ?: return
        val cartRef = firestore.collection("carts").document(userId).collection("items").document(productId)

        if (quantity > 0) {
            cartRef.update("quantity", quantity)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { onFailure(it) }
        } else {
            removeFromCart(productId, onSuccess, onFailure)
        }
    }

    fun removeFromCart(productId: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val userId = auth.currentUser?.uid ?: return
        val cartRef = firestore.collection("carts").document(userId).collection("items").document(productId)

        cartRef.delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }
}
