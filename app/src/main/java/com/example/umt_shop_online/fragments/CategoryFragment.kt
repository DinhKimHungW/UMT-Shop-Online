package com.example.umt_shop_online.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.umt_shop_online.R
import com.example.umt_shop_online.adapters.Category
import com.example.umt_shop_online.adapters.CategoryAdapter

class CategoryFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_category, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvCategories = view.findViewById<RecyclerView>(R.id.rvCategories)
        rvCategories.layoutManager = GridLayoutManager(context, 2)

        val categories = listOf(
            Category("Electronics", R.drawable.ic_menu_book), // Placeholder icon
            Category("Fashion", R.drawable.ic_person),
            Category("Home & Living", R.drawable.ic_home),
            Category("Books", R.drawable.ic_menu_book),
            Category("Beauty", R.drawable.ic_person),
            Category("Sports", R.drawable.ic_circle),
            Category("Toys", R.drawable.ic_image_placeholder),
            Category("Others", R.drawable.ic_filter)
        )

        val adapter = CategoryAdapter(categories) { category ->
            // Navigate to ProductListFragment with filter
            val fragment = ProductListFragment.newInstance(category.name)
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        rvCategories.adapter = adapter
    }
}
