package com.example.umt_shop_online.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.umt_shop_online.MyApplication
import com.example.umt_shop_online.R
import com.example.umt_shop_online.models.CartItem
import com.example.umt_shop_online.models.Product
import io.realm.kotlin.ext.query
import java.util.UUID

class DetailFragment : Fragment() {

    private var productId: Long = 0

    companion object {
        private const val ARG_PRODUCT_ID = "product_id"

        fun newInstance(productId: Long): DetailFragment {
            val fragment = DetailFragment()
            val args = Bundle()
            args.putLong(ARG_PRODUCT_ID, productId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            productId = it.getLong(ARG_PRODUCT_ID)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val product = MyApplication.realm.query<Product>("id == $0", productId).first().find()

        if (product != null) {
            view.findViewById<TextView>(R.id.tvDetailName).text = product.name
            view.findViewById<TextView>(R.id.tvDetailPrice).text = "${product.price}đ"
            view.findViewById<TextView>(R.id.tvDetailDescription).text = product.description
            
            val ivImage = view.findViewById<ImageView>(R.id.ivDetailImage)
            if (product.imageUrl.isNotEmpty()) {
                Glide.with(this).load(product.imageUrl).into(ivImage)
            }

            view.findViewById<Button>(R.id.btnDetailAddToCart).setOnClickListener {
                MyApplication.realm.writeBlocking {
                    copyToRealm(CartItem().apply {
                        this.id = System.currentTimeMillis() + (0..1000).random()
                        this.product = query<Product>("id == $0", product.id).first().find()
                        this.quantity = 1
                        this.isSelected = true
                    })
                }
                Toast.makeText(context, "Added to cart", Toast.LENGTH_SHORT).show()
            }
        }

        view.findViewById<Button>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
}
