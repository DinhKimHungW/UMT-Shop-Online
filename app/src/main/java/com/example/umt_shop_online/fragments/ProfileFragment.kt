package com.example.umt_shop_online.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.umt_shop_online.LoginActivity
import com.example.umt_shop_online.R
import com.example.umt_shop_online.viewmodel.AuthViewModel

class ProfileFragment : Fragment() {

    private lateinit var authViewModel: AuthViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        val tvProfileName = view.findViewById<TextView>(R.id.tvProfileName)
        val tvProfileEmail = view.findViewById<TextView>(R.id.tvProfileEmail)
        val btnMyOrders = view.findViewById<View>(R.id.btnMyOrders)
        val btnSettings = view.findViewById<View>(R.id.btnSettings)
        val btnLogout = view.findViewById<View>(R.id.btnLogout)

        // Observe user data
        authViewModel.firestoreUser.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                tvProfileName.text = user.username
                tvProfileEmail.text = user.email
            } else {
                // Fallback to Firebase User if Firestore data is not yet loaded
                val firebaseUser = authViewModel.user.value
                if (firebaseUser != null) {
                    tvProfileName.text = firebaseUser.displayName ?: "User"
                    tvProfileEmail.text = firebaseUser.email
                }
            }
        }

        // Handle actions
        btnMyOrders.setOnClickListener {
            // Navigate to Order History
             parentFragmentManager.beginTransaction()
                 .replace(R.id.fragment_container, OrderHistoryFragment())
                 .addToBackStack(null)
                 .commit()
        }

        btnSettings.setOnClickListener {
            Toast.makeText(context, "Settings clicked", Toast.LENGTH_SHORT).show()
        }

        btnLogout.setOnClickListener {
            authViewModel.logout()
            val intent = Intent(activity, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}
