package com.simats.localfoodies

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.simats.localfoodies.adapters.ReviewAdapter
import com.simats.localfoodies.models.CartManager
import com.simats.localfoodies.models.Dish
import com.simats.localfoodies.models.Review
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object DishDetailsHelper {
    fun showDishDetails(context: Context, dish: Dish, isChefOnline: Boolean = true) {
        val dialog = BottomSheetDialog(context, R.style.BottomSheetDialogTheme)
        val view = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_dish_details, null)
        
        val ivImage: ImageView = view.findViewById(R.id.ivDishDetailImage)
        val tvName: TextView = view.findViewById(R.id.tvDishDetailName)
        val tvPrice: TextView = view.findViewById(R.id.tvDishDetailPrice)
        val tvRating: TextView = view.findViewById(R.id.tvDishDetailRating)
        val tvDescription: TextView = view.findViewById(R.id.tvDishDescription)
        val rvReviews: RecyclerView = view.findViewById(R.id.rvReviews)
        
        val btnAdd: View = view.findViewById(R.id.btnAddToCart)
        val tvAddToCartLabel: TextView = view.findViewById(R.id.tvAddToCartLabel)
        val tvAddToCartPrice: TextView = view.findViewById(R.id.tvAddToCartPrice)
        val btnDecrease: View = view.findViewById(R.id.btnDecrease)
        val btnIncrease: View = view.findViewById(R.id.btnIncrease)
        val tvQty: TextView = view.findViewById(R.id.tvQuantityCount)

        var quantity = 1
        
        fun updateButton() {
            tvQty.text = quantity.toString()
            tvAddToCartPrice.text = "₹${(dish.price * quantity).toInt()}"
        }

        updateButton()

        btnDecrease.setOnClickListener {
            if (quantity > 1) {
                quantity--
                updateButton()
            }
        }

        btnIncrease.setOnClickListener {
            quantity++
            updateButton()
        }

        tvName.text = dish.name
        tvPrice.text = "₹${dish.price}"
        tvRating.text = dish.rating.toString()
        tvDescription.text = dish.description ?: "Special homemade ${dish.name} prepared with love and hygiene."

        Glide.with(context).load(dish.imageUrl).placeholder(R.drawable.ic_food_plate).into(ivImage)

        rvReviews.layoutManager = LinearLayoutManager(context)
        
        RetrofitClient.instance.getDishReviews(dish.id).enqueue(object : Callback<List<Review>> {
            override fun onResponse(call: Call<List<Review>>, response: Response<List<Review>>) {
                if (response.isSuccessful) {
                    val reviews = response.body() ?: emptyList()
                    rvReviews.adapter = ReviewAdapter(reviews)
                    view.findViewById<TextView>(R.id.tvReviewCount).text = "(${reviews.size} Reviews)"
                }
            }
            override fun onFailure(call: Call<List<Review>>, t: Throwable) {}
        })

        if (!isChefOnline) {
            btnAdd.isEnabled = false
            btnAdd.alpha = 0.5f
            tvAddToCartLabel.text = "Kitchen Offline"
            tvAddToCartPrice.visibility = View.GONE
            view.findViewById<View>(R.id.llQuantitySelector).visibility = View.GONE
        }

        btnAdd.setOnClickListener {
            if (!isChefOnline) {
                Toast.makeText(context, "Kitchen is currently offline", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            CartManager.addItem(dish, quantity)
            Toast.makeText(context, "${dish.name} ($quantity) added to cart", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.setContentView(view)
        dialog.show()
    }
}
