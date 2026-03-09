package com.simats.localfoodies

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.simats.localfoodies.adapters.MenuAdapter
import com.simats.localfoodies.models.CartManager
import com.simats.localfoodies.models.Chef
import com.simats.localfoodies.models.Dish
import com.simats.localfoodies.models.Review
import com.simats.localfoodies.adapters.ReviewAdapter
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChefDetailActivity : AppCompatActivity() {

    private val apiService = RetrofitClient.instance
    private var chefId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chef_detail)

        chefId = intent.getIntExtra("chef_id", -1)
        if (chefId == -1) {
            Toast.makeText(this, "Chef not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val sys = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom)
            insets
        }

        try {
            findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
                .setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        } catch (_: Exception) {}

        loadChefDetails()
        loadChefMenu()
    }

    private fun bindChefHeader(chef: Chef) {
        try { findViewById<TextView>(R.id.tvChefName).text = chef.kitchenName ?: chef.name } catch (_: Exception) {}
        try { findViewById<TextView>(R.id.tvChefCuisine).text = chef.cuisineType ?: chef.cuisines ?: "" } catch (_: Exception) {}
        try { findViewById<TextView>(R.id.tvChefRating).text = "⭐ ${chef.rating}" } catch (_: Exception) {}
        try { findViewById<TextView>(R.id.tvChefAddress).text = chef.address ?: "" } catch (_: Exception) {}
        try { findViewById<TextView>(R.id.tvChefExperience).text = if (!chef.experience.isNullOrEmpty()) "${chef.experience} yrs exp" else "" } catch (_: Exception) {}
        try {
            val tvStatus = findViewById<TextView>(R.id.tvOnlineStatus)
            if (chef.isOnline) {
                tvStatus.text = "Online"
                tvStatus.setTextColor(getColor(R.color.primary_green))
                tvStatus.setBackgroundResource(R.drawable.bg_online_badge)
                tvStatus.visibility = View.VISIBLE
            } else {
                tvStatus.text = "Offline"
                tvStatus.setTextColor(android.graphics.Color.GRAY)
                tvStatus.setBackgroundResource(R.drawable.bg_chip_unselected_premium)
                tvStatus.visibility = View.VISIBLE
            }
        } catch (_: Exception) {}
        try {
            val ivChef = findViewById<ImageView>(R.id.ivChefImage)
            Glide.with(this).load(chef.imageUrl).placeholder(R.drawable.ic_chef).centerCrop().into(ivChef)
        } catch (_: Exception) {}
    }

    private var currentChef: Chef? = null
    
    private fun loadChefDetails() {
        apiService.getChefDetails(chefId).enqueue(object : Callback<Chef> {
            override fun onResponse(call: Call<Chef>, response: Response<Chef>) {
                if (response.isSuccessful) {
                    val chef = response.body() ?: return
                    currentChef = chef
                    bindChefHeader(chef)
                }
            }
            override fun onFailure(call: Call<Chef>, t: Throwable) {}
        })
    }

    private fun loadChefMenu() {
        val rvMenu = findViewById<RecyclerView>(R.id.rvChefMenu)
        val tvEmpty = try { findViewById<TextView>(R.id.tvEmptyMenu) } catch (_: Exception) { null }

        rvMenu.layoutManager = LinearLayoutManager(this)

        // First try dedicated /dishes/chef/{chef_id} endpoint
        apiService.getDishesByChef(chefId).enqueue(object : Callback<List<Dish>> {
            override fun onResponse(call: Call<List<Dish>>, response: Response<List<Dish>>) {
                if (response.isSuccessful) {
                    val dishes = response.body() ?: emptyList()
                    if (dishes.isEmpty()) {
                        tvEmpty?.visibility = View.VISIBLE
                        rvMenu.visibility = View.GONE
                    } else {
                        tvEmpty?.visibility = View.GONE
                        rvMenu.visibility = View.VISIBLE
                        rvMenu.adapter = CustomerMenuAdapter(dishes) { dish -> showDishBottomSheet(dish) }
                    }
                } else {
                    loadFallbackMenu(rvMenu, tvEmpty)
                }
            }
            override fun onFailure(call: Call<List<Dish>>, t: Throwable) {
                loadFallbackMenu(rvMenu, tvEmpty)
            }
        })
    }

    /** Fallback: filter all dishes by chef_id */
    private fun loadFallbackMenu(rvMenu: RecyclerView, tvEmpty: TextView?) {
        apiService.getDishes().enqueue(object : Callback<List<Dish>> {
            override fun onResponse(call: Call<List<Dish>>, response: Response<List<Dish>>) {
                val myDishes = (response.body() ?: emptyList()).filter { it.chefId == chefId }
                if (myDishes.isEmpty()) {
                    tvEmpty?.visibility = View.VISIBLE
                    rvMenu.visibility = View.GONE
                } else {
                    tvEmpty?.visibility = View.GONE
                    rvMenu.visibility = View.VISIBLE
                    rvMenu.adapter = CustomerMenuAdapter(myDishes) { dish -> showDishBottomSheet(dish) }
                }
            }
            override fun onFailure(call: Call<List<Dish>>, t: Throwable) {}
        })
    }

    private fun showDishBottomSheet(dish: Dish) {
        DishDetailsHelper.showDishDetails(this, dish, currentChef?.isOnline ?: true)
    }
}

/** Adapter for customer-facing menu — shows dish with Add to Cart */
class CustomerMenuAdapter(
    private val dishes: List<Dish>,
    private val onDishClick: (Dish) -> Unit
) : RecyclerView.Adapter<CustomerMenuAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView     = view.findViewById(R.id.tvDishName)
        val category: TextView = view.findViewById(R.id.tvCategoryLabel)
        val price: TextView    = view.findViewById(R.id.tvPrice)
        val foodType: ImageView = view.findViewById(R.id.ivFoodType)
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int) =
        VH(android.view.LayoutInflater.from(parent.context).inflate(R.layout.item_menu_dish, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val dish = dishes[position]
        holder.name.text     = dish.name
        holder.category.text = "· ${dish.category ?: "Main Course"}"
        holder.price.text    = "₹${dish.price.toInt()}"
        holder.foodType.setImageResource(if (dish.isVeg) R.drawable.ic_veg else R.drawable.ic_non_veg)
        holder.itemView.setOnClickListener { onDishClick(dish) }
    }

    override fun getItemCount() = dishes.size
}
