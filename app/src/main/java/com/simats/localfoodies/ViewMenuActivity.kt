package com.simats.localfoodies

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.adapters.MenuAdapter
import com.simats.localfoodies.models.Dish
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ViewMenuActivity : AppCompatActivity() {

    private lateinit var rvMenu: RecyclerView
    private lateinit var tvEmptyMenu: TextView
    private lateinit var tvMenuSummary: TextView
    private lateinit var tvActiveCount: TextView
    private lateinit var tvTodayOrdersCount: TextView
    private lateinit var tvUnavailableCount: TextView
    private lateinit var tvCountLabel: TextView
    private lateinit var etSearchMenu: android.widget.EditText
    private lateinit var chipGroupCategories: com.google.android.material.chip.ChipGroup
    
    private var allDishes: List<Dish> = emptyList()
    private val apiService = RetrofitClient.instance
    private var adapter: MenuAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_menu)

        rvMenu = findViewById(R.id.rvMenu)
        tvEmptyMenu = findViewById(R.id.tvEmptyMenu)
        tvMenuSummary = findViewById(R.id.tvMenuSummary)
        tvActiveCount = findViewById(R.id.tvActiveCount)
        tvTodayOrdersCount = findViewById(R.id.tvTodayOrdersCount)
        tvUnavailableCount = findViewById(R.id.tvUnavailableCount)
        tvCountLabel = findViewById(R.id.tvCountLabel)
        etSearchMenu = findViewById(R.id.etSearchMenu)
        chipGroupCategories = findViewById(R.id.chipGroupCategories)

        rvMenu.layoutManager = LinearLayoutManager(this)
        adapter = MenuAdapter(emptyList())
        rvMenu.adapter = adapter

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val sys = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom)
            insets
        }

        setupFilters()
        setupSearch()
        findViewById<View>(R.id.btnAddDish).setOnClickListener {
            startActivity(Intent(this, AddDishActivity::class.java))
        }
        
        // Hide toolbar navigation if it's been removed in new layout, or handle back button
        try {
            findViewById<View>(R.id.btnBack)?.setOnClickListener { finish() }
        } catch (_: Exception) {}
    }

    private fun setupFilters() {
        chipGroupCategories.setOnCheckedStateChangeListener { group, checkedIds ->
            filterDishes()
        }
    }

    private fun setupSearch() {
        etSearchMenu.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterDishes()
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun filterDishes() {
        val query = etSearchMenu.text.toString().lowercase()
        val checkedChipId = chipGroupCategories.checkedChipId
        val categoryFilter = if (checkedChipId != View.NO_ID) {
            findViewById<com.google.android.material.chip.Chip>(checkedChipId).text.toString()
        } else "All"

        val filtered = allDishes.filter { dish ->
            val matchesQuery = dish.name.lowercase().contains(query)
            val matchesCategory = categoryFilter == "All" || dish.category == categoryFilter
            matchesQuery && matchesCategory
        }

        adapter?.updateList(filtered)
        tvCountLabel.text = "${filtered.size} dishes"
        tvEmptyMenu.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onResume() {
        super.onResume()
        loadChefDishes()
        loadDashboardStats()
    }

    private fun loadDashboardStats() {
        val sharedPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val chefId = sharedPrefs.getInt("chef_id", -1)
        if (chefId == -1) return

        apiService.getChefStats(chefId).enqueue(object : Callback<com.simats.localfoodies.models.ChefDashboardStats> {
            override fun onResponse(call: Call<com.simats.localfoodies.models.ChefDashboardStats>, response: Response<com.simats.localfoodies.models.ChefDashboardStats>) {
                if (response.isSuccessful) {
                    val stats = response.body()
                    stats?.let {
                        tvActiveCount.text = it.activeDishes.toString()
                        tvTodayOrdersCount.text = it.todayOrders.toString()
                        // tvUnavailableCount is calculated based on total - active in loadChefDishes
                    }
                }
            }
            override fun onFailure(call: Call<com.simats.localfoodies.models.ChefDashboardStats>, t: Throwable) {}
        })
    }

    private fun loadChefDishes() {
        val sharedPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val chefId = sharedPrefs.getInt("chef_id", -1)

        if (chefId == -1) {
            Toast.makeText(this, "Chef session not found. Please log in again.", Toast.LENGTH_SHORT).show()
            return
        }

        apiService.getDishesByChef(chefId).enqueue(object : Callback<List<Dish>> {
            override fun onResponse(call: Call<List<Dish>>, response: Response<List<Dish>>) {
                if (response.isSuccessful) {
                    processDishes(response.body() ?: emptyList())
                } else {
                    loadFallbackDishes(chefId)
                }
            }

            override fun onFailure(call: Call<List<Dish>>, t: Throwable) {
                loadFallbackDishes(chefId)
            }
        })
    }

    private fun loadFallbackDishes(chefId: Int) {
        apiService.getDishes().enqueue(object : Callback<List<Dish>> {
            override fun onResponse(call: Call<List<Dish>>, response: Response<List<Dish>>) {
                val all = response.body() ?: emptyList()
                processDishes(all.filter { it.chefId == chefId })
            }
            override fun onFailure(call: Call<List<Dish>>, t: Throwable) {}
        })
    }

    private fun processDishes(dishes: List<Dish>) {
        allDishes = dishes
        filterDishes()
        
        val activeCount = dishes.count { it.isAvailable }
        tvMenuSummary.text = "${dishes.size} dishes · $activeCount active"
        tvActiveCount.text = activeCount.toString()
        tvUnavailableCount.text = (dishes.size - activeCount).toString()
        tvCountLabel.text = "${dishes.size} dishes"
    }
}
