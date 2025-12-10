package com.example.umt_shop_online.repository

import com.example.umt_shop_online.model.Order
import com.example.umt_shop_online.model.Product
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.util.Calendar
import java.util.Date
import android.net.Uri
import com.google.firebase.storage.FirebaseStorage

class AdminRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    fun getDashboardStats(
        onSuccess: (totalRevenue: Long, totalOrders: Int, topProducts: List<Product>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        // For simplicity, we'll fetch all orders and calculate stats client-side.
        // In a real app, you might want to use Cloud Functions or aggregated collections.
        
        val today = Calendar.getInstance()
        today.set(Calendar.HOUR_OF_DAY, 0)
        today.set(Calendar.MINUTE, 0)
        today.set(Calendar.SECOND, 0)
        today.set(Calendar.MILLISECOND, 0)
        val startOfDay = Timestamp(today.time)

        firestore.collection("orders")
            .whereGreaterThanOrEqualTo("createdAt", startOfDay)
            .get()
            .addOnSuccessListener { documents ->
                var totalRevenue: Long = 0
                var totalOrders = documents.size()
                
                // Calculate revenue
                for (doc in documents) {
                    val order = doc.toObject(Order::class.java)
                    totalRevenue += order.totalPrice
                }

                // Get top selling products
                // We need to query products collection sorted by soldCount
                firestore.collection("products")
                    .orderBy("soldCount", Query.Direction.DESCENDING)
                    .limit(5)
                    .get()
                    .addOnSuccessListener { productDocs ->
                        val topProducts = mutableListOf<Product>()
                        for (doc in productDocs) {
                            val product = doc.toObject(Product::class.java)
                            product.id = doc.id
                            topProducts.add(product)
                        }
                        onSuccess(totalRevenue, totalOrders, topProducts)
                    }
                    .addOnFailureListener { onFailure(it) }
            }
            .addOnFailureListener { onFailure(it) }
    }

    // Product Management
    fun getProducts(
        onSuccess: (List<Product>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        firestore.collection("products")
            .orderBy("name")
            .get()
            .addOnSuccessListener { documents ->
                val products = mutableListOf<Product>()
                for (doc in documents) {
                    val product = doc.toObject(Product::class.java)
                    product.id = doc.id
                    products.add(product)
                }
                onSuccess(products)
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun getOrders(
        status: String? = null,
        startDate: Date? = null,
        endDate: Date? = null,
        onSuccess: (List<Order>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        var query: Query = firestore.collection("orders")

        if (status != null) {
            query = query.whereEqualTo("status", status)
        }

        if (startDate != null && endDate != null) {
            query = query.whereGreaterThanOrEqualTo("createdAt", Timestamp(startDate))
                         .whereLessThanOrEqualTo("createdAt", Timestamp(endDate))
        }

        // Note: Composite indexes might be required for status + date queries
        // If index is missing, Firestore will return an error with a link to create it.
        
        query.get()
            .addOnSuccessListener { documents ->
                val orders = mutableListOf<Order>()
                for (doc in documents) {
                    val order = doc.toObject(Order::class.java)
                    order.id = doc.id
                    orders.add(order)
                }
                // Sort in memory to avoid complex index issues for now
                orders.sortByDescending { it.createdAt }
                onSuccess(orders)
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun addProduct(
        product: Product,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        product.createdAt = Timestamp.now()
        product.updatedAt = Timestamp.now()
        
        firestore.collection("products")
            .add(product)
            .addOnSuccessListener { 
                onSuccess() 
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun updateProduct(
        product: Product,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        product.updatedAt = Timestamp.now()
        
        firestore.collection("products").document(product.id)
            .set(product)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun deleteProduct(
        productId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        firestore.collection("products").document(productId)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    // Order Management
    fun getOrders(
        status: String? = null,
        onSuccess: (List<Order>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        var query: Query = firestore.collection("orders")
            .orderBy("createdAt", Query.Direction.DESCENDING)

        if (status != null) {
            query = query.whereEqualTo("status", status)
        }

        query.get()
            .addOnSuccessListener { documents ->
                val orders = mutableListOf<Order>()
                for (doc in documents) {
                    val order = doc.toObject(Order::class.java)
                    order.id = doc.id
                    orders.add(order)
                }
                onSuccess(orders)
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun getOrder(
        orderId: String,
        onSuccess: (Order) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        firestore.collection("orders").document(orderId)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val order = doc.toObject(Order::class.java)
                    order?.id = doc.id
                    if (order != null) {
                        onSuccess(order)
                    } else {
                        onFailure(Exception("Order not found"))
                    }
                } else {
                    onFailure(Exception("Order not found"))
                }
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun updateOrderStatus(
        orderId: String,
        newStatus: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val updates = mapOf(
            "status" to newStatus,
            "updatedAt" to Timestamp.now()
        )

        firestore.collection("orders").document(orderId)
            .update(updates)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun getRevenueStats(
        startDate: Date,
        endDate: Date,
        onSuccess: (Map<String, Long>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val startTimestamp = Timestamp(startDate)
        val endTimestamp = Timestamp(endDate)

        firestore.collection("orders")
            .whereGreaterThanOrEqualTo("createdAt", startTimestamp)
            .whereLessThanOrEqualTo("createdAt", endTimestamp)
            .get()
            .addOnSuccessListener { documents ->
                val revenueMap = mutableMapOf<String, Long>()
                val dateFormat = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())

                for (doc in documents) {
                    val order = doc.toObject(Order::class.java)
                    val dateStr = order.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "Unknown"
                    val currentRevenue = revenueMap.getOrDefault(dateStr, 0L)
                    revenueMap[dateStr] = currentRevenue + order.totalPrice
                }
                onSuccess(revenueMap)
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun uploadProductImage(imageUri: Uri, onSuccess: (String) -> Unit, onFailure: (Exception) -> Unit) {
        val ref = storage.reference.child("products/${System.currentTimeMillis()}.jpg")
        ref.putFile(imageUri)
            .addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { uri ->
                    onSuccess(uri.toString())
                }
            }
            .addOnFailureListener { onFailure(it) }
    }
}
