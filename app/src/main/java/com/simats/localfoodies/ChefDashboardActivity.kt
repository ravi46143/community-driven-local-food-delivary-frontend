package com.simats.localfoodies

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.materialswitch.MaterialSwitch
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import com.simats.localfoodies.adapters.ChefOrderAdapter
import com.simats.localfoodies.models.ChefDashboardStats
import com.simats.localfoodies.models.OrderResponse
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChefDashboardActivity : AppCompatActivity() {

    private lateinit var orderAdapter: ChefOrderAdapter
    private var chefId = -1
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private val pollRunnable = object : Runnable {
        override fun run() {
            fetchChefStats()
            checkForNewOrders()
            fetchRecentOrders() // Also refresh orders list
            handler.postDelayed(this, 30000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chef_dashboard)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        chefId = getSharedPreferences("user_prefs", MODE_PRIVATE).getInt("chef_id", -1)

        setupOrdersList() // Setup RecyclerView
        setupOnlineToggle()
        setupNavigation()
        observeNotifications()
    }

    private fun setupOrdersList() {
        val rvOrders = findViewById<RecyclerView>(R.id.rvRecentOrders)
        orderAdapter = ChefOrderAdapter(mutableListOf()) {
            fetchRecentOrders() // Refresh on status change
        }
        rvOrders?.layoutManager = LinearLayoutManager(this)
        rvOrders?.adapter = orderAdapter
    }

    private fun setupNavigation() {
        findViewById<View>(R.id.btnBack)?.setOnClickListener { finish() }

        // Notifications
        findViewById<View>(R.id.btnNotifications)?.setOnClickListener {
            startActivity(android.content.Intent(this, NotificationActivity::class.java))
        }

        // View All Orders
        findViewById<View>(R.id.tvViewAllOrders)?.setOnClickListener {
            startActivity(android.content.Intent(this, ChefOrdersActivity::class.java))
        }

        // Quick Actions - Add Dish
        findViewById<View>(R.id.btnAddDishQuick)?.setOnClickListener {
            startActivity(android.content.Intent(this, AddDishActivity::class.java))
        }

        findViewById<View>(R.id.btnViewMenuQuick)?.setOnClickListener {
             startActivity(android.content.Intent(this, ViewMenuActivity::class.java))
         }


        // Edit Profile
        findViewById<View>(R.id.btnEditProfileQuick)?.setOnClickListener {
            startActivity(android.content.Intent(this, EditProfileActivity::class.java))
        }

        // Stats Cards Navigation
        findViewById<View>(R.id.cardTodayOrders)?.setOnClickListener {
            startActivity(android.content.Intent(this, ChefOrdersActivity::class.java))
        }

        findViewById<View>(R.id.cardRating)?.setOnClickListener {
            startActivity(android.content.Intent(this, ChefReviewsActivity::class.java))
        }

        findViewById<View>(R.id.cardTodayEarnings)?.setOnClickListener {
            startActivity(android.content.Intent(this, EarningsActivity::class.java))
        }

        // Logout - clears ALL session data
        findViewById<View>(R.id.btnLogout)?.setOnClickListener {
            getSharedPreferences("user_prefs", MODE_PRIVATE).edit().clear().apply()
            val intent = android.content.Intent(this, RoleSelectionActivity::class.java)
            intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun fetchChefStats() {
        if (chefId == -1) return

        RetrofitClient.instance.getChefStats(chefId).enqueue(object : Callback<ChefDashboardStats> {
            override fun onResponse(call: Call<ChefDashboardStats>, response: Response<ChefDashboardStats>) {
                if (response.isSuccessful) {
                    response.body()?.let { updateStatsUI(it) }
                }
            }
            override fun onFailure(call: Call<ChefDashboardStats>, t: Throwable) {}
        })
    }


    private fun updateStatsUI(stats: ChefDashboardStats) {
        findViewById<TextView>(R.id.tvTodayOrders)?.text = stats.todayOrders.toString()
        findViewById<TextView>(R.id.tvTodayEarnings)?.text = "₹${stats.todayEarnings.toInt()}"
        findViewById<TextView>(R.id.tvRating)?.text = "${String.format("%.1f", stats.rating)} ★"
        
        // Check for new reviews
        val repo = com.simats.localfoodies.models.NotificationRepository
        if (repo.lastReviewCount != -1 && stats.reviewCount > repo.lastReviewCount) {
            repo.addNotification(com.simats.localfoodies.models.Notification(
                id = "rev_${System.currentTimeMillis()}",
                title = "New Review Received!",
                message = "You have received a new review. Current total: ${stats.reviewCount}",
                time = "Just now",
                isRead = false,
                type = com.simats.localfoodies.models.NotificationType.REVIEW
            ))
        }
        repo.lastReviewCount = stats.reviewCount

        // Initialize online toggle switch state
        val onlineSwitch = findViewById<MaterialSwitch>(R.id.switchOnlineStatus)
        onlineSwitch?.let {
            // Unset listener to avoid recursive API call
            it.setOnCheckedChangeListener(null)
            it.isChecked = stats.isOnline
            // Re-set the listener
            setupOnlineToggle()
        }
    }

    private fun updateProfileUI() {
        val sharedPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val kitchenName = sharedPrefs.getString("kitchen_name", "Chef")
        val imageUrl = sharedPrefs.getString("user_image", null)
        
        findViewById<TextView>(R.id.tvWelcomeMessage)?.text = "Welcome back, $kitchenName!"
        
        val ivKitchen = findViewById<android.widget.ImageView>(R.id.ivKitchenImage)
        val fullImageUrl = com.simats.localfoodies.utils.ImageUtils.getFullUrl(imageUrl)
        if (ivKitchen != null && !fullImageUrl.isNullOrEmpty()) {
            com.bumptech.glide.Glide.with(this)
                .load(fullImageUrl)
                .placeholder(R.drawable.food_thali)
                .circleCrop()
                .into(ivKitchen)
        }
    }

    override fun onResume() {
         super.onResume()
         updateProfileUI()
         fetchChefStats()
         fetchRecentOrders()
         handler.post(pollRunnable)
     }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(pollRunnable)
    }

    private fun observeNotifications() {
        lifecycleScope.launch {
            com.simats.localfoodies.models.NotificationRepository.notifications.collect {
                val unreadCount = com.simats.localfoodies.models.NotificationRepository.getUnreadCount()
                val badge = findViewById<View>(R.id.notificationBadge)
                badge?.visibility = if (unreadCount > 0) View.VISIBLE else View.GONE
            }
        }
    }

    private fun fetchRecentOrders() {
        if (chefId == -1) return

        RetrofitClient.instance.getChefOrders(chefId).enqueue(object : Callback<List<OrderResponse>> {
            override fun onResponse(call: Call<List<OrderResponse>>, response: Response<List<OrderResponse>>) {
                if (response.isSuccessful) {
                    val orders = response.body() ?: emptyList()
                    // Show only non-delivered/cancelled orders on dashboard to keep it clean
                    val activeOrders = orders.filter { 
                        it.status.lowercase() !in listOf("delivered", "cancelled", "declined") 
                    }.take(5) // Limit to 5 for dashboard

                    if (activeOrders.isEmpty()) {
                        findViewById<View>(R.id.tvEmptyRecentOrders)?.visibility = View.VISIBLE
                        findViewById<View>(R.id.rvRecentOrders)?.visibility = View.GONE
                    } else {
                        findViewById<View>(R.id.tvEmptyRecentOrders)?.visibility = View.GONE
                        findViewById<View>(R.id.rvRecentOrders)?.visibility = View.VISIBLE
                        orderAdapter.updateOrders(activeOrders)
                    }
                }
            }
            override fun onFailure(call: Call<List<OrderResponse>>, t: Throwable) {}
        })
    }

    private fun checkForNewOrders() {
        if (chefId == -1) return

        RetrofitClient.instance.getChefOrders(chefId).enqueue(object : Callback<List<OrderResponse>> {
            override fun onResponse(call: Call<List<OrderResponse>>, response: Response<List<OrderResponse>>) {
                if (response.isSuccessful) {
                    val orders = response.body() ?: return
                    if (orders.isEmpty()) return

                    val repo = com.simats.localfoodies.models.NotificationRepository
                    
                    // Check for NEW orders
                    val latestOrder = orders.maxByOrNull { it.id } ?: return
                    if (repo.lastOrderId != -1 && latestOrder.id > repo.lastOrderId) {
                        repo.addNotification(com.simats.localfoodies.models.Notification(
                            id = latestOrder.id.toString(),
                            title = "New Order #${latestOrder.id}",
                            message = "You have received a new order from ${latestOrder.customerName ?: "Customer"}",
                            time = "Just now",
                            isRead = false,
                            type = com.simats.localfoodies.models.NotificationType.ORDER
                        ))
                    }
                    repo.lastOrderId = latestOrder.id

                    // Check for new RATINGS on existing orders
                    orders.forEach { order ->
                        if (order.customerRating != null && order.customerRating > 0) {
                            // We use a specific ID for rating notification like "rate_{orderId}"
                            val ratingId = "rate_${order.id}"
                            // Check if this notification already exists in the repo
                            val alreadyNotified = repo.notifications.value.any { it.id == ratingId }
                            if (!alreadyNotified) {
                                repo.addNotification(com.simats.localfoodies.models.Notification(
                                    id = ratingId,
                                    title = "Order Rated! ★${order.customerRating}",
                                    message = "Customer ${order.customerName ?: ""} rated Order #${order.id}",
                                    time = "Just now",
                                    isRead = false,
                                    type = com.simats.localfoodies.models.NotificationType.RATING
                                ))
                            }
                        }
                    }
                }
            }
            override fun onFailure(call: Call<List<OrderResponse>>, t: Throwable) {}
        })
    }

    private fun setupOnlineToggle() {
        val onlineSwitch = findViewById<MaterialSwitch>(R.id.switchOnlineStatus)
        onlineSwitch?.setOnCheckedChangeListener { _, isChecked ->
            if (chefId == -1) return@setOnCheckedChangeListener
            
            RetrofitClient.instance.updateChefStatus(chefId, isChecked).enqueue(object : Callback<com.simats.localfoodies.models.GenericResponse> {
                override fun onResponse(
                    call: Call<com.simats.localfoodies.models.GenericResponse>,
                    response: Response<com.simats.localfoodies.models.GenericResponse>
                ) {
                    if (response.isSuccessful) {
                        val status = if (isChecked) "Online" else "Offline"
                        Toast.makeText(this@ChefDashboardActivity, "Kitchen is now $status", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@ChefDashboardActivity, "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                        onlineSwitch.isChecked = !isChecked
                    }
                }
                override fun onFailure(call: Call<com.simats.localfoodies.models.GenericResponse>, t: Throwable) {
                    Toast.makeText(this@ChefDashboardActivity, "Connection Failed", Toast.LENGTH_SHORT).show()
                    onlineSwitch.isChecked = !isChecked
                }
            })
        }
    }
}
