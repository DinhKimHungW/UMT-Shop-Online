package com.example.umt_shop_online.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.firestore.FirebaseFirestore
import com.example.umt_shop_online.model.User

import com.google.firebase.auth.AuthCredential

class AuthRepository {

    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    fun getCurrentUser(): FirebaseUser? {
        return firebaseAuth.currentUser
    }

    fun login(email: String, password: String): Task<AuthResult> {
        return firebaseAuth.signInWithEmailAndPassword(email, password)
    }

    fun loginWithGoogle(credential: AuthCredential): Task<AuthResult> {
        return firebaseAuth.signInWithCredential(credential)
    }

    fun resetPassword(email: String): Task<Void> {
        return firebaseAuth.sendPasswordResetEmail(email)
    }

    fun register(email: String, password: String): Task<AuthResult> {
        return firebaseAuth.createUserWithEmailAndPassword(email, password)
    }

    fun createUserInFirestore(user: User): Task<Void> {
        // Assuming User model has an 'id' field which corresponds to uid, or we pass uid separately.
        // The guide says users/{uid}.
        // Let's check User model.
        return firestore.collection("users").document(user.id).set(user)
    }

    fun getUserDetails(uid: String): Task<com.google.firebase.firestore.DocumentSnapshot> {
        return firestore.collection("users").document(uid).get()
    }

    fun logout() {
        firebaseAuth.signOut()
    }
}
