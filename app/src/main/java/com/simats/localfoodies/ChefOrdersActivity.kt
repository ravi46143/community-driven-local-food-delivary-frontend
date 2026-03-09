package com.simats.localfoodies

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.adapters.ChefOrderAdapter
import com.simats.localfoodies.models.OrderResponse
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChefOrdersActivity : AppCompatActivity() {

    private lateinit var orderAdapter: ChefOrderAdapter
    private var chefId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chef_orders)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

        chefId = getSharedPreferences("user_prefs", MODE_PRIVATE).getInt("chef_id", -1)

        setupOrdersList()
        fetchChefOrders()
    }

    private fun setupOrdersList() {
        val rvOrders = findViewById<RecyclerView>(R.id.rvChefOrders)
        orderAdapter = ChefOrderAdapter(mutableListOf()) {
            // On status changed, refresh orders
            fetchChefOrders()
        }
        rvOrders.layoutManager = LinearLayoutManager(this)
        rvOrders.adapter = orderAdapter
    }

    private fun fetchChefOrders() {
        if (chefId == -1) return

        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val tvEmpty = findViewById<TextView>(R.id.tvEmptyOrders)
        val rvOrders = findViewById<RecyclerView>(R.id.rvChefOrders)

        progressBar.visibility = View.VISIBLE
        tvEmpty.visibility = View.GONE

        RetrofitClient.instance.getChefOrders(chefId).enqueue(object : Callback<List<OrderResponse>> {
            override fun onResponse(call: Call<List<OrderResponse>>, response: Response<List<OrderResponse>>) {
                progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    val orders = response.body() ?: emptyList()
                    if (orders.isEmpty()) {
                        tvEmpty.visibility = View.VISIBLE
                        rvOrders.visibility = View.GONE
                    } else {
                        tvEmpty.visibility = View.GONE
                        rvOrders.visibility = View.VISIBLE
                        orderAdapter.updateOrders(orders)
                    }
                } else {
                    Toast.makeText(this@ChefOrdersActivity, "Failed to load orders", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<List<OrderResponse>>, t: Throwable) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@ChefOrdersActivity, "Network error", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
