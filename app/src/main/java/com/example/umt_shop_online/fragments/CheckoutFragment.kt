package com.example.umt_shop_online.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.umt_shop_online.R
import com.example.umt_shop_online.viewmodel.CheckoutViewModel
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class CheckoutFragment : Fragment() {

    private lateinit var checkoutViewModel: CheckoutViewModel
    private lateinit var etAddress: EditText
    private lateinit var rgPaymentMethod: RadioGroup
    private lateinit var tvOrderSummary: TextView
    private lateinit var tvTotalPrice: TextView
    private lateinit var btnPlaceOrder: MaterialButton
    private lateinit var btnBack: ImageView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_checkout, container, false)

        checkoutViewModel = ViewModelProvider(this)[CheckoutViewModel::class.java]

        etAddress = view.findViewById(R.id.etAddress)
        rgPaymentMethod = view.findViewById(R.id.rgPaymentMethod)
        tvOrderSummary = view.findViewById(R.id.tvOrderSummary)
        tvTotalPrice = view.findViewById(R.id.tvTotalPrice)
        btnPlaceOrder = view.findViewById(R.id.btnPlaceOrder)
        btnBack = view.findViewById(R.id.btnBack)

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        checkoutViewModel.cartItems.observe(viewLifecycleOwner) { items ->
            val summary = StringBuilder()
            for (item in items) {
                summary.append("${item.product?.name} x ${item.quantity}\n")
            }
            tvOrderSummary.text = summary.toString()
        }

        checkoutViewModel.totalPrice.observe(viewLifecycleOwner) { total ->
            val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
            tvTotalPrice.text = formatter.format(total)
        }

        checkoutViewModel.orderSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(context, "Order placed successfully!", Toast.LENGTH_LONG).show()
                // Navigate to Order History or Home
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, HomeFragment())
                    .commit()
            }
        }

        checkoutViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            if (errorMsg != null) {
                Toast.makeText(context, "Error: $errorMsg", Toast.LENGTH_SHORT).show()
            }
        }

        btnPlaceOrder.setOnClickListener {
            val address = etAddress.text.toString()
            if (address.isBlank()) {
                etAddress.error = "Address is required"
                return@setOnClickListener
            }

            val paymentMethod = if (rgPaymentMethod.checkedRadioButtonId == R.id.rbCOD) "COD" else "Bank Transfer"
            checkoutViewModel.placeOrder(paymentMethod)
        }

        checkoutViewModel.loadCartItems()

        return view
    }
}
