package com.example.umt_shop_online

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.umt_shop_online.viewmodel.AuthViewModel

class RegisterActivity : AppCompatActivity() {

    private lateinit var authViewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        // Observe user state
        authViewModel.user.observe(this) { user ->
            if (user != null) {
                Toast.makeText(this, "Registration Success", Toast.LENGTH_SHORT).show()
                // Navigate back to Login or Main? Guide says "Điều hướng về Login" (Navigate to Login)
                finish()
            }
        }

        // Observe error state
        authViewModel.error.observe(this) { errorMsg ->
            if (errorMsg != null) {
                Toast.makeText(this, "Registration Failed: $errorMsg", Toast.LENGTH_SHORT).show()
            }
        }

        // Observe loading state
        authViewModel.isLoading.observe(this) { isLoading ->
            btnRegister.isEnabled = !isLoading
        }

        btnRegister.setOnClickListener {
            val email = etEmail.text.toString()
            val password = etPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            authViewModel.register(email, password)
        }

        tvLogin.setOnClickListener {
            finish()
        }
    }
}
