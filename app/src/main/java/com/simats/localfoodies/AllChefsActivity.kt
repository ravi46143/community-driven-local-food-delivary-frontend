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
import com.simats.localfoodies.adapters.ChefGridAdapter
import com.simats.localfoodies.network.RetrofitClient
import com.simats.localfoodies.models.Chef
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AllChefsActivity : AppCompatActivity() {

    private val apiService = RetrofitClient.instance

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_all_chefs)

        setupToolbar()
        fetchAllChefs()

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

    private fun fetchAllChefs() {
        val rvChefs = findViewById<RecyclerView>(R.id.rvAllChefs)
        val tvCount = findViewById<TextView>(R.id.tvChefCount)
        rvChefs.layoutManager = GridLayoutManager(this, 2)

        apiService.getChefs().enqueue(object : Callback<List<Chef>> {
            override fun onResponse(call: Call<List<Chef>>, response: Response<List<Chef>>) {
                if (response.isSuccessful) {
                    val chefs = response.body() ?: emptyList()
                    tvCount.text = "${chefs.size} cooks found"
                    rvChefs.adapter = ChefGridAdapter(chefs)
                } else {
                    Toast.makeText(this@AllChefsActivity, "Failed to load chefs", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Chef>>, t: Throwable) {
                Toast.makeText(this@AllChefsActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
