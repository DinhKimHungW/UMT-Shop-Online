package com.example.umt_shop_online.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.umt_shop_online.R
import com.example.umt_shop_online.viewmodel.ReviewViewModel

class WriteReviewFragment : Fragment() {

    private lateinit var reviewViewModel: ReviewViewModel
    private lateinit var ratingBar: RatingBar
    private lateinit var etComment: EditText
    private lateinit var btnSubmitReview: Button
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
        val view = inflater.inflate(R.layout.fragment_write_review, container, false)

        reviewViewModel = ViewModelProvider(this)[ReviewViewModel::class.java]

        ratingBar = view.findViewById(R.id.ratingBar)
        etComment = view.findViewById(R.id.etComment)
        btnSubmitReview = view.findViewById(R.id.btnSubmitReview)

        reviewViewModel.reviewSubmitted.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(context, "Review submitted successfully!", Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            }
        }

        reviewViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            if (errorMsg != null) {
                Toast.makeText(context, "Error: $errorMsg", Toast.LENGTH_SHORT).show()
            }
        }

        btnSubmitReview.setOnClickListener {
            val rating = ratingBar.rating
            val comment = etComment.text.toString()

            if (rating == 0f) {
                Toast.makeText(context, "Please provide a rating", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (comment.isBlank()) {
                etComment.error = "Comment is required"
                return@setOnClickListener
            }

            productId?.let { id ->
                reviewViewModel.submitReview(id, rating, comment)
            }
        }

        return view
    }

    companion object {
        @JvmStatic
        fun newInstance(productId: String) =
            WriteReviewFragment().apply {
                arguments = Bundle().apply {
                    putString("productId", productId)
                }
            }
    }
}
