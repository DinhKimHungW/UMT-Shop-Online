package com.example.umt_shop_online.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.umt_shop_online.repository.AuthRepository
import com.google.firebase.auth.FirebaseUser

import com.example.umt_shop_online.model.User
import com.google.firebase.Timestamp
import com.google.firebase.auth.GoogleAuthProvider

class AuthViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val _user = MutableLiveData<FirebaseUser?>()
    val user: LiveData<FirebaseUser?> get() = _user

    private val _firestoreUser = MutableLiveData<User?>()
    val firestoreUser: LiveData<User?> get() = _firestoreUser

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error
    
    private val _passwordResetSent = MutableLiveData<Boolean>()
    val passwordResetSent: LiveData<Boolean> get() = _passwordResetSent

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    init {
        _user.value = authRepository.getCurrentUser()
        _user.value?.uid?.let { fetchUserDetails(it) }
    }

    fun fetchUserDetails(uid: String) {
        _isLoading.value = true
        authRepository.getUserDetails(uid)
            .addOnSuccessListener { document ->
                val user = document.toObject(User::class.java)
                _firestoreUser.value = user
                _isLoading.value = false
            }
            .addOnFailureListener { exception ->
                _isLoading.value = false
                _error.value = "Failed to fetch user details: ${exception.message}"
            }
    }

    fun login(email: String, password: String) {
        _isLoading.value = true
        authRepository.login(email, password)
            .addOnSuccessListener { authResult ->
                _user.value = authResult.user
                authResult.user?.uid?.let { fetchUserDetails(it) }
                _error.value = null
            }
            .addOnFailureListener { exception ->
                _user.value = null
                _isLoading.value = false
                _error.value = exception.message
            }
    }

    fun loginWithGoogle(idToken: String) {
        _isLoading.value = true
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        authRepository.loginWithGoogle(credential)
            .addOnSuccessListener { authResult ->
                val firebaseUser = authResult.user
                if (firebaseUser != null) {
                    _user.value = firebaseUser
                    // Check if user exists, if not create
                    authRepository.getUserDetails(firebaseUser.uid).addOnSuccessListener { document ->
                        if (document.exists()) {
                            val user = document.toObject(User::class.java)
                            _firestoreUser.value = user
                            _isLoading.value = false
                            _error.value = null
                        } else {
                            // Create new user
                            val newUser = User(
                                id = firebaseUser.uid,
                                email = firebaseUser.email ?: "",
                                username = firebaseUser.displayName ?: firebaseUser.email?.substringBefore("@") ?: "",
                                createdAt = Timestamp.now(),
                                role = "user"
                            )
                            authRepository.createUserInFirestore(newUser).addOnSuccessListener {
                                _firestoreUser.value = newUser
                                _isLoading.value = false
                                _error.value = null
                            }.addOnFailureListener { e ->
                                _isLoading.value = false
                                _error.value = "Failed to create user: ${e.message}"
                            }
                        }
                    }.addOnFailureListener { e ->
                        _isLoading.value = false
                        _error.value = "Failed to fetch user: ${e.message}"
                    }
                }
            }
            .addOnFailureListener { exception ->
                _user.value = null
                _isLoading.value = false
                _error.value = exception.message
            }
    }

    fun resetPassword(email: String) {
        _isLoading.value = true
        authRepository.resetPassword(email)
            .addOnSuccessListener {
                _isLoading.value = false
                _passwordResetSent.value = true
                _error.value = null
            }
            .addOnFailureListener { exception ->
                _isLoading.value = false
                _passwordResetSent.value = false
                _error.value = exception.message
            }
    }

    fun register(email: String, password: String) {
        _isLoading.value = true
        authRepository.register(email, password)
            .addOnSuccessListener { authResult ->
                val firebaseUser = authResult.user
                if (firebaseUser != null) {
                    val newUser = User(
                        id = firebaseUser.uid,
                        email = email,
                        username = email.substringBefore("@"), // Default username
                        createdAt = Timestamp.now()
                    )
                    authRepository.createUserInFirestore(newUser)
                        .addOnSuccessListener {
                            _user.value = firebaseUser
                            _isLoading.value = false
                            _error.value = null
                        }
                        .addOnFailureListener { e ->
                            _user.value = null // Or keep user but show error?
                            _isLoading.value = false
                            _error.value = "User created but failed to save profile: ${e.message}"
                        }
                } else {
                    _isLoading.value = false
                    _error.value = "Registration failed: User is null"
                }
            }
            .addOnFailureListener { exception ->
                _user.value = null
                _isLoading.value = false
                _error.value = exception.message
            }
    }

    fun logout() {
        authRepository.logout()
        _user.value = null
    }
}
