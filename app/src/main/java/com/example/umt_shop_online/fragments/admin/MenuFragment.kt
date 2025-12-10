package com.example.umt_shop_online.fragments.admin

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.umt_shop_online.R
import com.example.umt_shop_online.adapters.AdminProductAdapter
import com.example.umt_shop_online.viewmodel.MenuViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MenuFragment : Fragment() {

    private val viewModel: MenuViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_menu, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvProducts = view.findViewById<RecyclerView>(R.id.rvProducts)
        val fabAddProduct = view.findViewById<FloatingActionButton>(R.id.fabAddProduct)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)

        rvProducts.layoutManager = GridLayoutManager(context, 2)

        viewModel.products.observe(viewLifecycleOwner) { products ->
            val adapter = AdminProductAdapter(products,
                onEditClick = { product ->
                    // Navigate to Edit Product
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.admin_fragment_container, AddEditProductFragment.newInstance(product.id))
                        .addToBackStack(null)
                        .commit()
                },
                onDeleteClick = { product ->
                    showDeleteConfirmation(product.id, product.name)
                }
            )
            rvProducts.adapter = adapter
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
        }
        
        viewModel.operationSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(context, "Operation successful", Toast.LENGTH_SHORT).show()
                viewModel.resetOperationStatus()
            }
        }

        fabAddProduct.setOnClickListener {
            // Navigate to Add Product
            parentFragmentManager.beginTransaction()
                .replace(R.id.admin_fragment_container, AddEditProductFragment())
                .addToBackStack(null)
                .commit()
        }

        viewModel.loadProducts()
    }

    private fun showDeleteConfirmation(productId: String, productName: String) {
        AlertDialog.Builder(context)
            .setTitle("Delete Product")
            .setMessage("Are you sure you want to delete $productName?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteProduct(productId)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
