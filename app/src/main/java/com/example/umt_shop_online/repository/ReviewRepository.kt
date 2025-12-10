package com.example.umt_shop_online.repository

import com.example.umt_shop_online.model.Review
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ReviewRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun addReview(productId: String, rating: Float, comment: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val userId = auth.currentUser?.uid ?: return

        val review = Review(
            userId = userId,
            productId = productId,
            rating = rating,
            comment = comment,
            createdAt = Timestamp.now()
        )

        firestore.collection("reviews").add(review)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun getReviews(productId: String, onSuccess: (List<Review>) -> Unit, onFailure: (Exception) -> Unit) {
        firestore.collection("reviews")
            .whereEqualTo("productId", productId)
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                val reviews = mutableListOf<Review>()
                for (doc in documents) {
                    val review = doc.toObject(Review::class.java)
                    review.id = doc.id
                    reviews.add(review)
                }
                onSuccess(reviews)
            }
            .addOnFailureListener { onFailure(it) }
    }
}
