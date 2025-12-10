package com.example.umt_shop_online.repository

import com.example.umt_shop_online.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.Normalizer

// Extension function để chuyển đổi chuỗi có dấu thành không dấu
fun String.removeVietnameseDiacritics(): String {
    val normalized = Normalizer.normalize(this, Normalizer.Form.NFD)
    val pattern = "\\p{InCombiningDiacriticalMarks}+".toRegex()
    return pattern.replace(normalized, "")
        .replace("Đ", "D")
        .replace("đ", "d")
        .lowercase()
}

class ProductRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val productsCollection = firestore.collection("products")

    fun getProducts(onSuccess: (List<Product>) -> Unit, onFailure: (Exception) -> Unit) {
        productsCollection.orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    onFailure(e)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val products = snapshot.toObjects(Product::class.java)
                    // Manually set ID because toObjects doesn't map document ID automatically unless using @DocumentId which is not available in standard data class without extra setup or custom mapper
                    // Actually, let's iterate to set ID
                    val productList = mutableListOf<Product>()
                    for (doc in snapshot.documents) {
                        val product = doc.toObject(Product::class.java)
                        if (product != null) {
                            product.id = doc.id
                            productList.add(product)
                        }
                    }
                    onSuccess(productList)
                }
            }
    }

    fun getFeaturedProduct(onSuccess: (Product?) -> Unit, onFailure: (Exception) -> Unit) {
        productsCollection.whereEqualTo("isFeatured", true).limit(1)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    val doc = documents.documents[0]
                    val product = doc.toObject(Product::class.java)
                    product?.id = doc.id
                    onSuccess(product)
                } else {
                    // Fallback: Get the most recent product if no featured product exists
                    productsCollection.orderBy("createdAt", Query.Direction.DESCENDING).limit(1)
                        .get()
                        .addOnSuccessListener { fallbackDocs ->
                            if (!fallbackDocs.isEmpty) {
                                val doc = fallbackDocs.documents[0]
                                val product = doc.toObject(Product::class.java)
                                product?.id = doc.id
                                onSuccess(product)
                            } else {
                                onSuccess(null)
                            }
                        }
                        .addOnFailureListener { 
                            onSuccess(null) // Ignore fallback error
                        }
                }
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }

    fun getProductById(productId: String, onSuccess: (Product?) -> Unit, onFailure: (Exception) -> Unit) {
        productsCollection.document(productId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val product = document.toObject(Product::class.java)
                    product?.id = document.id
                    onSuccess(product)
                } else {
                    onSuccess(null)
                }
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }

    fun searchProducts(keyword: String, onSuccess: (List<Product>) -> Unit, onFailure: (Exception) -> Unit) {
        // Tải tất cả sản phẩm và lọc trên client với tìm kiếm không dấu
        productsCollection.get()
            .addOnSuccessListener { documents ->
                val productList = mutableListOf<Product>()
                
                // Chuyển keyword sang không dấu và lowercase
                val normalizedKeyword = keyword.removeVietnameseDiacritics().trim()
                
                for (doc in documents) {
                    val product = doc.toObject(Product::class.java)
                    product.id = doc.id
                    
                    // Chuyển tên sản phẩm sang không dấu và lowercase
                    val normalizedProductName = product.name.removeVietnameseDiacritics()
                    
                    // Kiểm tra xem tên sản phẩm có chứa keyword không
                    if (normalizedProductName.contains(normalizedKeyword)) {
                        productList.add(product)
                    }
                }
                
                onSuccess(productList)
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }
    
    fun getFilteredProducts(
        category: String? = null,
        sortBy: String? = null, // "price_asc", "price_desc", "newest"
        onSuccess: (List<Product>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        var query: Query = productsCollection

        if (!category.isNullOrEmpty() && category != "All") {
            query = query.whereEqualTo("category", category)
        }

        when (sortBy) {
            "price_asc" -> query = query.orderBy("price", Query.Direction.ASCENDING)
            "price_desc" -> query = query.orderBy("price", Query.Direction.DESCENDING)
            "newest" -> query = query.orderBy("createdAt", Query.Direction.DESCENDING)
            else -> {
                // Only apply default sort if no category filter is applied, 
                // to avoid requiring a composite index (category + createdAt)
                if (category.isNullOrEmpty() || category == "All") {
                    query = query.orderBy("createdAt", Query.Direction.DESCENDING)
                }
            }
        }

        query.get()
            .addOnSuccessListener { documents ->
                val productList = mutableListOf<Product>()
                for (doc in documents) {
                    val product = doc.toObject(Product::class.java)
                    product.id = doc.id
                    productList.add(product)
                }
                onSuccess(productList)
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }

    // For seeding data
    fun addProduct(product: Product) {
        productsCollection.add(product)
    }
}
