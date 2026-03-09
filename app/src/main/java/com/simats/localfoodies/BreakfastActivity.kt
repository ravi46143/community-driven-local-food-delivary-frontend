package com.simats.localfoodies

import android.os.Bundle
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

class BreakfastActivity : AppCompatActivity() {

    private val apiService = RetrofitClient.instance

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_breakfast)

        setupToolbar()
        fetchBreakfastItems()
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupToolbar() {
        findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar).setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun fetchBreakfastItems() {
        val rvBreakfast = findViewById<RecyclerView>(R.id.rvBreakfastItems)
        rvBreakfast.layoutManager = GridLayoutManager(this, 2)

        apiService.getDishesByCategory("Breakfast").enqueue(object : Callback<List<Dish>> {
            override fun onResponse(call: Call<List<Dish>>, response: Response<List<Dish>>) {
                if (response.isSuccessful) {
                    val items = response.body() ?: emptyList()
                    rvBreakfast.adapter = FoodGridAdapter(items) { dish ->
                        DishDetailsHelper.showDishDetails(this@BreakfastActivity, dish)
                    }
                } else {
                    android.widget.Toast.makeText(this@BreakfastActivity, "Failed to load breakfast items", android.widget.Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Dish>>, t: Throwable) {
                android.widget.Toast.makeText(this@BreakfastActivity, "Network Error: ${t.message}", android.widget.Toast.LENGTH_SHORT).show()
            }
        })
    }
}
