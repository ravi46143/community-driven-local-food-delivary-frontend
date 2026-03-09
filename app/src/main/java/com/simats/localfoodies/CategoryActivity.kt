package com.simats.localfoodies

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.adapters.FoodGridAdapter
import com.simats.localfoodies.network.RetrofitClient
import com.simats.localfoodies.models.Dish
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CategoryActivity : AppCompatActivity() {

    private val apiService = RetrofitClient.instance

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_category)

        val category = intent.getStringExtra("category") ?: "Popular Items"
        setupToolbar(category)
        fetchCategoryItems(category)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupToolbar(category: String) {
        findViewById<TextView>(R.id.tvToolbarTitle).text = category
        findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar).setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun fetchCategoryItems(category: String) {
        val rvItems = findViewById<RecyclerView>(R.id.rvCategoryItems)
        val tvCount = findViewById<TextView>(R.id.tvItemCount)
        rvItems.layoutManager = GridLayoutManager(this, 2)

        apiService.getDishesByCategory(category).enqueue(object : Callback<List<Dish>> {
            override fun onResponse(call: Call<List<Dish>>, response: Response<List<Dish>>) {
                if (response.isSuccessful) {
                    val items = response.body() ?: emptyList()
                    tvCount.text = "${items.size} items found"
                    rvItems.adapter = FoodGridAdapter(items) { dish ->
                        DishDetailsHelper.showDishDetails(this@CategoryActivity, dish)
                    }
                } else {
                    Toast.makeText(this@CategoryActivity, "Failed to load category items", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Dish>>, t: Throwable) {
                Toast.makeText(this@CategoryActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
