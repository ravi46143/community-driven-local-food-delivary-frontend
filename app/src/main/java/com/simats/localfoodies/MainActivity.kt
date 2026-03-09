package com.simats.localfoodies

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.adapters.HomeAdapter
import com.simats.localfoodies.models.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var tvCartBadge: android.widget.TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // TODO: Replace with actual authentication check
        val isAuthenticated = getSharedPreferences("user_prefs", MODE_PRIVATE).getBoolean("is_logged_in", false)

        if (!isAuthenticated) {
            startActivity(Intent(this, RoleSelectionActivity::class.java))
            finish()
            return
        }

        // Show Home by default, or switch to a tab if instructed
        if (savedInstanceState == null) {
            replaceFragment(HomeFragment())
        }

        tvCartBadge = findViewById(R.id.tvCartBadge)
        setupBottomNavigation()
        observeCart()

        // Handle deep-link to a specific tab (e.g. from RateOrderActivity)
        handleOpenTab()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleOpenTab()
    }

    private fun handleOpenTab() {
        val tab = intent.getStringExtra("open_tab")
        if (tab == "orders") {
            intent.removeExtra("open_tab") // consume so it doesn't re-trigger
            val navOrders = findViewById<android.view.View>(R.id.navOrders)
            val navHome = findViewById<android.view.View>(R.id.navHome)
            val navCart = findViewById<android.view.View>(R.id.navCart)
            val navProfile = findViewById<android.view.View>(R.id.navProfile)
            updateNavUI(navOrders, listOf(navHome, navOrders, navCart, navProfile))
            replaceFragment(OrdersFragment())
        }
    }

    private fun observeCart() {
        lifecycleScope.launch {
            CartManager.cartItems.collectLatest { items ->
                val count = items.sumOf { it.quantity }
                if (count > 0) {
                    tvCartBadge.text = count.toString()
                    tvCartBadge.visibility = android.view.View.VISIBLE
                } else {
                    tvCartBadge.visibility = android.view.View.GONE
                }
            }
        }
    }

    private fun setupBottomNavigation() {
        val navHome = findViewById<android.view.View>(R.id.navHome)
        val navOrders = findViewById<android.view.View>(R.id.navOrders)
        val navCart = findViewById<android.view.View>(R.id.navCart)
        val navProfile = findViewById<android.view.View>(R.id.navProfile)

        val navItems = listOf(navHome, navOrders, navCart, navProfile)

        navHome.setOnClickListener { 
            updateNavUI(navHome, navItems)
            replaceFragment(HomeFragment())
        }
        navOrders.setOnClickListener { 
            updateNavUI(navOrders, navItems)
            replaceFragment(OrdersFragment())
        }
        navCart.setOnClickListener { 
            updateNavUI(navCart, navItems)
            replaceFragment(CartFragment())
        }
        navProfile.setOnClickListener { 
            updateNavUI(navProfile, navItems)
            replaceFragment(ProfileFragment())
        }
    }

    private fun updateNavUI(selectedItem: android.view.View, allItems: List<android.view.View>) {
        allItems.forEach { item ->
            val isSelected = item == selectedItem
            val icon = (item as? ViewGroup)?.getChildAt(0) as? android.widget.ImageView
            val text = (item as? ViewGroup)?.getChildAt(1) as? android.widget.TextView

            if (isSelected) {
                icon?.setColorFilter(androidx.core.content.ContextCompat.getColor(this, R.color.primary_green))
                text?.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.primary_green))
                text?.setTypeface(null, android.graphics.Typeface.BOLD)
            } else {
                icon?.setColorFilter(android.graphics.Color.parseColor("#9E9E9E"))
                text?.setTextColor(android.graphics.Color.parseColor("#9E9E9E"))
                text?.setTypeface(null, android.graphics.Typeface.NORMAL)
            }
        }
    }

    private fun replaceFragment(fragment: androidx.fragment.app.Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
