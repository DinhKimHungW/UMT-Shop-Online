package com.example.umt_shop_online.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.umt_shop_online.R
import com.example.umt_shop_online.model.Product
import com.example.umt_shop_online.repository.CartRepository
import com.example.umt_shop_online.repository.ProductRepository
import java.text.NumberFormat
import java.util.Locale

class ProductDetailFragment : Fragment() {

    private lateinit var vpProductImages: androidx.viewpager2.widget.ViewPager2
    private lateinit var tvProductName: TextView
    private lateinit var tvProductPrice: TextView
    private lateinit var tvProductDescription: TextView
    private lateinit var btnAddToCart: Button
    private lateinit var btnBack: ImageButton
    private val productRepository = ProductRepository()
    private val cartRepository = CartRepository()
    private var productId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            productId = it.getString("productId")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_product_detail, container, false)

        vpProductImages = view.findViewById(R.id.vpProductImages)
        tvProductName = view.findViewById(R.id.tvProductName)
        tvProductPrice = view.findViewById(R.id.tvProductPrice)
        tvProductDescription = view.findViewById(R.id.tvProductDescription)
        btnAddToCart = view.findViewById(R.id.btnAddToCart)
        btnBack = view.findViewById(R.id.btnBack)

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnAddToCart.setOnClickListener {
            productId?.let { id ->
                cartRepository.addToCart(id, 1,
                    onSuccess = {
                        Toast.makeText(context, "Added to Cart", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { e ->
                        Toast.makeText(context, "Failed to add to cart: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        view.findViewById<Button>(R.id.btnWriteReview).setOnClickListener {
            productId?.let { id ->
                val fragment = WriteReviewFragment.newInstance(id)
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        }

        productId?.let { id ->
            loadProductDetails(id)
        }

        return view
    }

    private fun loadProductDetails(id: String) {
        productRepository.getProductById(id,
            onSuccess = { product ->
                if (product != null) {
                    displayProduct(product)
                } else {
                    Toast.makeText(context, "Product not found", Toast.LENGTH_SHORT).show()
                }
            },
            onFailure = { e ->
                Toast.makeText(context, "Error loading product: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun displayProduct(product: Product) {
        tvProductName.text = product.name
        
        val format = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
        tvProductPrice.text = format.format(product.price)
        
        tvProductDescription.text = product.description

        val images = if (product.imageUrls.isNotEmpty()) product.imageUrls else listOf(product.imageUrl)
        val adapter = ImageAdapter(images)
        vpProductImages.adapter = adapter
    }

    inner class ImageAdapter(private val images: List<String>) : androidx.recyclerview.widget.RecyclerView.Adapter<ImageAdapter.ImageViewHolder>() {
        
        inner class ImageViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
            val imageView: ImageView = itemView as ImageView
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
            val imageView = ImageView(parent.context)
            imageView.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            imageView.scaleType = ImageView.ScaleType.CENTER_CROP
            return ImageViewHolder(imageView)
        }

        override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
            Glide.with(holder.imageView)
                .load(images[position])
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .into(holder.imageView)
        }

        override fun getItemCount(): Int = images.size
    }

    companion object {
        @JvmStatic
        fun newInstance(productId: String) =
            ProductDetailFragment().apply {
                arguments = Bundle().apply {
                    putString("productId", productId)
                }
            }
    }
}
