package com.example.umt_shop_online.fragments.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.umt_shop_online.R
import com.example.umt_shop_online.model.Product
import com.example.umt_shop_online.viewmodel.MenuViewModel
import com.google.android.material.textfield.TextInputEditText
import android.net.Uri
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import com.bumptech.glide.Glide

class AddEditProductFragment : Fragment() {

    private val viewModel: MenuViewModel by viewModels()
    private var productId: String? = null
    private var productToEdit: Product? = null
    private var selectedImageUris: MutableList<Uri> = mutableListOf()
    private var existingImageUrls: MutableList<String> = mutableListOf()

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri>? ->
        if (uris != null && uris.isNotEmpty()) {
            selectedImageUris.addAll(uris)
            displayImages()
        }
    }

    private fun displayImages() {
        val container = view?.findViewById<android.widget.LinearLayout>(R.id.llImagesContainer)
        container?.removeAllViews()

        // Display existing URLs
        existingImageUrls.forEach { url ->
            val imageView = ImageView(context)
            val params = android.widget.LinearLayout.LayoutParams(300, 300)
            params.setMargins(0, 0, 16, 0)
            imageView.layoutParams = params
            imageView.scaleType = ImageView.ScaleType.CENTER_CROP
            Glide.with(this).load(url).into(imageView)
            container?.addView(imageView)
        }

        // Display selected URIs
        selectedImageUris.forEach { uri ->
            val imageView = ImageView(context)
            val params = android.widget.LinearLayout.LayoutParams(300, 300)
            params.setMargins(0, 0, 16, 0)
            imageView.layoutParams = params
            imageView.scaleType = ImageView.ScaleType.CENTER_CROP
            imageView.setImageURI(uri)
            container?.addView(imageView)
        }
    }

    companion object {
        private const val ARG_PRODUCT_ID = "product_id"

        fun newInstance(productId: String? = null): AddEditProductFragment {
            val fragment = AddEditProductFragment()
            val args = Bundle()
            if (productId != null) {
                args.putString(ARG_PRODUCT_ID, productId)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            productId = it.getString(ARG_PRODUCT_ID)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_edit_product, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val etName = view.findViewById<TextInputEditText>(R.id.etProductName)
        val etPrice = view.findViewById<TextInputEditText>(R.id.etProductPrice)
        val etCategory = view.findViewById<TextInputEditText>(R.id.etProductCategory)
        val etDescription = view.findViewById<TextInputEditText>(R.id.etProductDescription)
        val btnSelectImage = view.findViewById<Button>(R.id.btnSelectImage)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)

        if (productId != null) {
            tvTitle.text = "Edit Product"
            btnSave.text = "Update Product"
        }

        btnSelectImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        viewModel.products.observe(viewLifecycleOwner) { products ->
            // If we are editing, find the product from the list (assuming list is loaded)
            if (productId != null && productToEdit == null) {
                productToEdit = products.find { it.id == productId }
                productToEdit?.let {
                    etName.setText(it.name)
                    etPrice.setText(it.price.toString())
                    etCategory.setText(it.category)
                    etDescription.setText(it.description)
                    
                    existingImageUrls.clear()
                    if (it.imageUrls.isNotEmpty()) {
                        existingImageUrls.addAll(it.imageUrls)
                    } else if (it.imageUrl.isNotEmpty()) {
                        existingImageUrls.add(it.imageUrl)
                    }
                    displayImages()
                }
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            btnSave.isEnabled = !isLoading
        }

        viewModel.operationSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(context, "Product saved successfully", Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
                viewModel.resetOperationStatus()
            }
        }
        
        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
             Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val priceStr = etPrice.text.toString().trim()
            val category = etCategory.text.toString().trim()
            val description = etDescription.text.toString().trim()

            if (name.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(context, "Name and Price are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price = priceStr.toLongOrNull() ?: 0L

            val saveAction = { newImageUrls: List<String> ->
                val allImageUrls = mutableListOf<String>()
                allImageUrls.addAll(existingImageUrls)
                allImageUrls.addAll(newImageUrls)
                
                val mainImageUrl = if (allImageUrls.isNotEmpty()) allImageUrls[0] else ""

                if (productId != null) {
                    // Update
                    val updatedProduct = productToEdit?.copy(
                        name = name,
                        price = price,
                        category = category,
                        description = description,
                        imageUrl = mainImageUrl,
                        imageUrls = allImageUrls
                    ) ?: Product(
                        id = productId!!,
                        name = name,
                        price = price,
                        category = category,
                        description = description,
                        imageUrl = mainImageUrl,
                        imageUrls = allImageUrls
                    )
                    viewModel.updateProduct(updatedProduct)
                } else {
                    // Add
                    val newProduct = Product(
                        name = name,
                        price = price,
                        category = category,
                        description = description,
                        imageUrl = mainImageUrl,
                        imageUrls = allImageUrls
                    )
                    viewModel.addProduct(newProduct)
                }
            }

            if (selectedImageUris.isNotEmpty()) {
                viewModel.uploadImages(selectedImageUris) { urls ->
                    saveAction(urls)
                }
            } else {
                saveAction(emptyList())
            }
        }
        
        // If editing, we need to ensure products are loaded to find the one to edit
        if (productId != null) {
            viewModel.loadProducts()
        }
    }
}
