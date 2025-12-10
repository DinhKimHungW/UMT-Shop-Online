package com.example.umt_shop_online

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.umt_shop_online.viewmodel.AuthViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

class LoginActivity : AppCompatActivity() {

    private lateinit var authViewModel: AuthViewModel
    private lateinit var etUsername: EditText
    private lateinit var cbRememberMe: CheckBox

    private val googleSignInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            account?.idToken?.let { idToken ->
                authViewModel.loginWithGoogle(idToken)
            }
        } catch (e: ApiException) {
            Toast.makeText(this, "Google Sign-In Failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        etUsername = findViewById(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnGoogleLogin = findViewById<Button>(R.id.btnGoogleLogin)
        val tvRegister = findViewById<TextView>(R.id.tvRegister)
        val tvForgotPassword = findViewById<TextView>(R.id.tvForgotPassword)
        cbRememberMe = findViewById(R.id.cbRememberMe)

        // Load saved email
        val sharedPref = getPreferences(Context.MODE_PRIVATE)
        val savedEmail = sharedPref.getString("saved_email", null)
        if (savedEmail != null) {
            etUsername.setText(savedEmail)
            cbRememberMe.isChecked = true
        }

        // Observe user state
        // We wait for firestoreUser to determine role
        authViewModel.firestoreUser.observe(this) { user ->
            if (user != null) {
                Toast.makeText(this, "Login Success", Toast.LENGTH_SHORT).show()
                if (user.role == "admin") {
                    startActivity(Intent(this, AdminActivity::class.java))
                } else {
                    startActivity(Intent(this, MainActivity::class.java))
                }
                finish()
            }
        }

        // Observe error state
        authViewModel.error.observe(this) { errorMsg ->
            if (errorMsg != null) {
                Toast.makeText(this, "Login Failed: $errorMsg", Toast.LENGTH_SHORT).show()
            }
        }

        // Observe password reset sent
        authViewModel.passwordResetSent.observe(this) { sent ->
            if (sent) {
                Toast.makeText(this, "Password reset email sent.", Toast.LENGTH_SHORT).show()
            }
        }

        // Observe loading state
        authViewModel.isLoading.observe(this) { isLoading ->
            btnLogin.isEnabled = !isLoading
            btnGoogleLogin.isEnabled = !isLoading
        }

        btnLogin.setOnClickListener {
            val email = etUsername.text.toString()
            val password = etPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Save email if Remember Me is checked
            if (cbRememberMe.isChecked) {
                with(sharedPref.edit()) {
                    putString("saved_email", email)
                    apply()
                }
            } else {
                with(sharedPref.edit()) {
                    remove("saved_email")
                    apply()
                }
            }

            // Admin check (hardcoded for demo)
            if (email == "admin" && password == "admin") {
                 startActivity(Intent(this, AdminActivity::class.java))
                 finish()
                 return@setOnClickListener
            }

            authViewModel.login(email, password)
        }

        btnGoogleLogin.setOnClickListener {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build()
            val googleSignInClient = GoogleSignIn.getClient(this, gso)
            googleSignInLauncher.launch(googleSignInClient.signInIntent)
        }

        tvForgotPassword.setOnClickListener {
            showForgotPasswordDialog()
        }

        tvRegister.setOnClickListener {
            // Navigate to RegisterActivity
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun showForgotPasswordDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Reset Password")
        val input = EditText(this)
        input.hint = "Enter your email"
        input.inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        builder.setView(input)

        builder.setPositiveButton("Send") { _, _ ->
            val email = input.text.toString()
            if (email.isNotEmpty()) {
                authViewModel.resetPassword(email)
            } else {
                Toast.makeText(this, "Please enter email", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }

        builder.show()
    }
}
