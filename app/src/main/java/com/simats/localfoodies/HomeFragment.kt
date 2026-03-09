package com.simats.localfoodies

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.simats.localfoodies.network.RetrofitClient
import com.simats.localfoodies.models.*
import com.simats.localfoodies.adapters.HomeAdapter
import com.simats.localfoodies.adapters.ReviewAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.content.Intent

class HomeFragment : Fragment() {

    private lateinit var swipeRefresh: androidx.swiperefreshlayout.widget.SwipeRefreshLayout
    private lateinit var layoutShimmer: View
    private lateinit var rvContent: RecyclerView
    private lateinit var tvLocation: TextView
    private lateinit var etSearch: EditText
    private lateinit var ivFilter: View
    private val apiService = RetrofitClient.instance

    private var currentLat: Double = 13.0827 // Default Chennai
    private var currentLng: Double = 80.2707

    private var originalSections = mutableListOf<Section>()
    private var currentSearchQuery = ""
    private var currentFilter: FilterCriteria? = null

    private val mapResultLauncher = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()) { result ->
        android.util.Log.d("HomeFragment", "Map result received: ${result.resultCode}")
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val data = result.data
            val lat = data?.getDoubleExtra("lat", currentLat) ?: currentLat
            val lng = data?.getDoubleExtra("lng", currentLng) ?: currentLng
            val address = data?.getStringExtra("address") ?: "Current Location"

            android.util.Log.d("HomeFragment", "Selected Location: $lat, $lng - $address")
            
            currentLat = lat
            currentLng = lng
            tvLocation.text = address
            
            // Save to SharedPreferences for persistence
            saveLocationToPrefs(lat, lng, address)
            
            // Save to Database for persistence
            saveLocationToDatabase(lat, lng, address)

            // Refresh content for new location
            fetchHomeContent()
        }
    }

    private fun saveLocationToDatabase(lat: Double, lng: Double, address: String) {
        val userId = requireContext().getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE).getInt("user_id", -1)
        if (userId == -1) return

        val addressRequest = AddressRequest(
            user_id = userId,
            label = "Current Selection",
            address_line = address,
            landmark = null,
            area = null,
            city = address.split(",").lastOrNull()?.trim() ?: "Unknown",
            state = null,
            pincode = "000000", // Default as we don't always get it from geocoder
            latitude = lat,
            longitude = lng
        )

        apiService.addAddress(addressRequest).enqueue(object : Callback<AddressResponse> {
            override fun onResponse(call: Call<AddressResponse>, response: Response<AddressResponse>) {
                if (response.isSuccessful) {
                    android.util.Log.d("HomeFragment", "Location saved to database successfully")
                } else {
                    android.util.Log.e("HomeFragment", "Failed to save location to database: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<AddressResponse>, t: Throwable) {
                android.util.Log.e("HomeFragment", "Network error saving location: ${t.message}")
            }
        })
    }

    private fun saveLocationToPrefs(lat: Double, lng: Double, address: String) {
        val prefs = requireContext().getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().apply {
            putFloat("last_lat", lat.toFloat())
            putFloat("last_lng", lng.toFloat())
            putString("last_address", address)
            apply()
        }
        android.util.Log.d("HomeFragment", "Saved location to prefs")
    }

    private fun loadSavedLocation() {
        val prefs = requireContext().getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
        val userId = prefs.getInt("user_id", -1)
        
        // Initial load from prefs for immediate display
        currentLat = prefs.getFloat("last_lat", 13.0827f).toDouble()
        currentLng = prefs.getFloat("last_lng", 80.2707f).toDouble()
        val savedAddress = prefs.getString("last_address", "chettipedu, Chennai")
        tvLocation.text = savedAddress
        
        // If logged in, sync from database to get the most recent "Current Selection"
        if (userId != -1) {
            apiService.getAddresses(userId).enqueue(object : Callback<List<AddressResponse>> {
                override fun onResponse(call: Call<List<AddressResponse>>, response: Response<List<AddressResponse>>) {
                    if (response.isSuccessful) {
                        val addresses = response.body() ?: emptyList()
                        // Find the latest "Current Selection" address
                        val currentSelection = addresses.filter { it.label == "Current Selection" }.lastOrNull()
                        
                        currentSelection?.let { addr ->
                            val lat = addr.latitude ?: currentLat
                            val lng = addr.longitude ?: currentLng
                            val addressStr = addr.address_line
                            
                            // Only update if different from what's already showing
                            if (addressStr != tvLocation.text.toString()) {
                                currentLat = lat
                                currentLng = lng
                                tvLocation.text = addressStr
                                
                                // Sync local prefs too
                                saveLocationToPrefs(lat, lng, addressStr)
                                
                                // Refresh content if location actually changed
                                fetchHomeContent()
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<List<AddressResponse>>, t: Throwable) {
                    android.util.Log.e("HomeFragment", "Failed to sync location from DB: ${t.message}")
                }
            })
        }
        
        android.util.Log.d("HomeFragment", "Loaded saved location: $currentLat, $currentLng - $savedAddress")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)
        
        swipeRefresh = view.findViewById(R.id.swipeRefresh)
        layoutShimmer = view.findViewById(R.id.layoutShimmer)
        rvContent = view.findViewById(R.id.rvMainContent)
        rvContent.layoutManager = LinearLayoutManager(requireContext())
        tvLocation = view.findViewById(R.id.tvLocation)
        etSearch = view.findViewById(R.id.etSearch)
        ivFilter = view.findViewById(R.id.ivFilter)

        setupRefreshLogic()
        setupSearchLogic()
        loadSavedLocation()
        fetchHomeContent()

        ivFilter.setOnClickListener {
            val filterBottomSheet = FilterBottomSheetFragment { criteria ->
                currentFilter = criteria
                applyAllFilters()
            }
            filterBottomSheet.show(parentFragmentManager, "FilterBottomSheet")
        }

        view.findViewById<View>(R.id.tvLocation)?.setOnClickListener {
            mapResultLauncher.launch(Intent(requireContext(), MapSelectionActivity::class.java))
        }

        view.findViewById<View>(R.id.ivLocationIcon)?.setOnClickListener {
            mapResultLauncher.launch(Intent(requireContext(), MapSelectionActivity::class.java))
        }

        view.findViewById<View>(R.id.tvBreakfastCategory)?.setOnClickListener {
            startActivity(Intent(requireContext(), BreakfastActivity::class.java))
        }

        return view
    }

    private fun setupSearchLogic() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearchQuery = s?.toString() ?: ""
                applyAllFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun applyAllFilters() {
        val filteredSections = mutableListOf<Section>()
        
        for (section in originalSections) {
            val filteredItems = section.items.filter { item ->
                val matchesSearch = when (item) {
                    is Dish -> item.name.contains(currentSearchQuery, ignoreCase = true)
                    is Chef -> item.name.contains(currentSearchQuery, ignoreCase = true) || item.kitchenName?.contains(currentSearchQuery, ignoreCase = true) == true
                    else -> true
                }

                val matchesCriteria = currentFilter?.let { filter ->
                    when (item) {
                        is Dish -> {
                            val priceOk = item.price >= filter.minPrice && item.price <= filter.maxPrice
                            val typeOk = when {
                                filter.isVeg && !item.isVeg -> false
                                filter.isNonVeg && item.isVeg -> false
                                // Simplified egg logic if not explicitly in model, or check category
                                else -> true
                            }
                            val cuisineOk = if (filter.cuisines.isNotEmpty()) {
                                filter.cuisines.any { it.equals(item.cuisine, ignoreCase = true) }
                            } else true
                            
                            priceOk && typeOk && cuisineOk
                        }
                        else -> true // Apply filters mostly to meals
                    }
                } ?: true

                matchesSearch && matchesCriteria
            }

            if (filteredItems.isNotEmpty()) {
                filteredSections.add(Section(section.title, section.type, filteredItems))
            }
        }
        
        updateHomeUI(filteredSections)
    }

    private fun setupRefreshLogic() {
        swipeRefresh.setOnRefreshListener {
            fetchHomeContent()
        }
    }

    private fun showLoading(isLoading: Boolean) {
        android.util.Log.d("HomeFragment", "showLoading: $isLoading")
        if (isLoading) {
            layoutShimmer.visibility = View.VISIBLE
            swipeRefresh.visibility = View.GONE
        } else {
            layoutShimmer.visibility = View.GONE
            swipeRefresh.visibility = View.VISIBLE
            swipeRefresh.isRefreshing = false
        }
    }

    private fun fetchHomeContent() {
        android.util.Log.d("HomeFragment", "fetchHomeContent starting...")
        showLoading(true)
        
        apiService.getNearbyChefs(currentLat, currentLng, 15.0).enqueue(object : Callback<List<Chef>> {
            override fun onResponse(call: Call<List<Chef>>, response: Response<List<Chef>>) {
                val chefs = response.body() ?: emptyList()
                android.util.Log.d("HomeFragment", "getNearbyChefs success: ${chefs.size} chefs")
                if (chefs.isNotEmpty()) {
                    loadDishes(chefs)
                } else {
                    android.util.Log.d("HomeFragment", "No nearby chefs, fetching all...")
                    // Fallback to all chefs if nearby is empty
                    apiService.getChefs().enqueue(object : Callback<List<Chef>> {
                        override fun onResponse(call: Call<List<Chef>>, response: Response<List<Chef>>) {
                            val allChefs = response.body() ?: emptyList()
                            android.util.Log.d("HomeFragment", "getChefs success: ${allChefs.size} chefs")
                            loadDishes(allChefs)
                        }
                        override fun onFailure(call: Call<List<Chef>>, t: Throwable) {
                            android.util.Log.e("HomeFragment", "getChefs failed: ${t.message}")
                            loadDishes(emptyList()) // Continue to dishes even if chefs fail
                        }
                    })
                }
            }

            override fun onFailure(call: Call<List<Chef>>, t: Throwable) {
                android.util.Log.e("HomeFragment", "getNearbyChefs failed: ${t.message}")
                apiService.getChefs().enqueue(object : Callback<List<Chef>> {
                    override fun onResponse(call: Call<List<Chef>>, response: Response<List<Chef>>) {
                        loadDishes(response.body() ?: emptyList())
                    }
                    override fun onFailure(call: Call<List<Chef>>, t: Throwable) {
                        loadDishes(emptyList())
                    }
                })
            }
        })
    }

    private fun loadDishes(chefs: List<Chef>) {
        val sections = mutableListOf<Section>()
        if (chefs.isNotEmpty()) {
            sections.add(Section("Top Home Cooks Near You", SectionType.CHEFS, chefs))
        }

        // Fetching different categories one after another for now.
        // We could use a counter/latch to know when all are done, but keeping it simpler for reliability.
        apiService.getDishesByCategory("Breakfast").enqueue(object : Callback<List<Dish>> {
            override fun onResponse(call: Call<List<Dish>>, response: Response<List<Dish>>) {
                val breakfast = response.body() ?: emptyList()
                if (breakfast.isNotEmpty()) sections.add(Section("Healthy Breakfasts", SectionType.MEALS_HORIZONTAL, breakfast))
                
                fetchMainCourse(sections)
            }
            override fun onFailure(call: Call<List<Dish>>, t: Throwable) {
                fetchMainCourse(sections)
            }
        })
    }

    private fun fetchMainCourse(sections: MutableList<Section>) {
        apiService.getDishesByCategory("Main Course").enqueue(object : Callback<List<Dish>> {
            override fun onResponse(call: Call<List<Dish>>, response: Response<List<Dish>>) {
                val mainDishes = response.body() ?: emptyList()
                if (mainDishes.isNotEmpty()) sections.add(Section("Popular Main Course", SectionType.MEALS_GRID, mainDishes))
                fetchStarters(sections)
            }
            override fun onFailure(call: Call<List<Dish>>, t: Throwable) {
                fetchStarters(sections)
            }
        })
    }

    private fun fetchStarters(sections: MutableList<Section>) {
        apiService.getDishesByCategory("Starters").enqueue(object : Callback<List<Dish>> {
            override fun onResponse(call: Call<List<Dish>>, response: Response<List<Dish>>) {
                val starters = response.body() ?: emptyList()
                if (starters.isNotEmpty()) sections.add(Section("Tasty Starters", SectionType.MEALS_HORIZONTAL, starters))
                fetchDesserts(sections)
            }
            override fun onFailure(call: Call<List<Dish>>, t: Throwable) {
                fetchDesserts(sections)
            }
        })
    }

    private fun fetchDesserts(sections: MutableList<Section>) {
        // Changed "Dessert" to "Desserts" to match AddDishActivity and common naming
        apiService.getDishesByCategory("Desserts").enqueue(object : Callback<List<Dish>> {
            override fun onResponse(call: Call<List<Dish>>, response: Response<List<Dish>>) {
                val desserts = response.body() ?: emptyList()
                if (desserts.isNotEmpty()) sections.add(Section("Sweet Cravings", SectionType.MEALS_HORIZONTAL, desserts))
                fetchAllDishes(sections)
            }
            override fun onFailure(call: Call<List<Dish>>, t: Throwable) {
                fetchAllDishes(sections)
            }
        })
    }

    private fun fetchAllDishes(sections: MutableList<Section>) {
        // Final fallback: Show everything as "Fresh from Kitchens"
        apiService.getDishes().enqueue(object : Callback<List<Dish>> {
            override fun onResponse(call: Call<List<Dish>>, response: Response<List<Dish>>) {
                val allDishes = response.body() ?: emptyList()
                if (allDishes.isEmpty() && sections.size <= 1) { // 1 if only Chefs section (possibly empty)
                    android.util.Log.d("HomeFragment", "API returned no data, adding mock content for display")
                    addMockData(sections)
                }
                
                originalSections = sections
                android.util.Log.d("HomeFragment", "Total sections built: ${sections.size}")
                applyAllFilters()
            }
            override fun onFailure(call: Call<List<Dish>>, t: Throwable) {
                android.util.Log.e("HomeFragment", "getDishes failed: ${t.message}")
                if (sections.size <= 1) addMockData(sections)
                originalSections = sections
                applyAllFilters()
            }
        })
    }

    private fun addMockData(sections: MutableList<Section>) {
        val mockDishes = listOf(
            Dish(101, 1, "Classic Veg Thali", 150.0, 4.5, true, "Main Course", "https://images.unsplash.com/photo-1546069901-ba9599a7e63c", "Popular"),
            Dish(102, 2, "Homemade Pasta", 220.0, 4.8, true, "Main Course", "https://images.unsplash.com/photo-1473093226795-af9932fe5856", "Chef choice"),
            Dish(103, 3, "Fruit Salad", 80.0, 4.2, true, "Breakfast", "https://images.unsplash.com/photo-1512621776951-a57141f2eefd", "Healthy")
        )
        sections.add(Section("Fresh Kitchen Specialties", SectionType.MEALS_GRID, mockDishes))
    }

    private fun updateHomeUI(sections: List<Section>) {
        android.util.Log.d("HomeFragment", "updateHomeUI with ${sections.size} sections")
        showLoading(false)
        if (sections.isEmpty() && currentSearchQuery.isEmpty()) {
            android.widget.Toast.makeText(requireContext(), "Searching for kitchens...", android.widget.Toast.LENGTH_SHORT).show()
        }
        
        rvContent.adapter = HomeAdapter(sections, { dish ->
            showDishDetails(dish)
        }, { section ->
            val intent = if (section.type == SectionType.CHEFS) {
                Intent(requireContext(), AllChefsActivity::class.java)
            } else {
                Intent(requireContext(), CategoryActivity::class.java).apply {
                    val category = when(section.title) {
                        "Healthy Breakfasts" -> "Breakfast"
                        "Popular Main Course" -> "Main Course"
                        "Sweet Cravings" -> "Desserts"
                        "Tasty Starters" -> "Starters"
                        "Fresh from Kitchens" -> "All"
                        else -> section.title
                    }
                    putExtra("category", category)
                }
            }
            startActivity(intent)
        })
    }

    private fun showDishDetails(dish: Dish) {
        DishDetailsHelper.showDishDetails(requireContext(), dish)
    }
}
