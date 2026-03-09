package com.simats.localfoodies

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.lifecycleScope
import com.simats.localfoodies.adapters.OrderAdapter
import com.simats.localfoodies.models.Order
import com.simats.localfoodies.models.OrderStatus

class OrdersFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_orders, container, false)
        val sharedPrefs = requireActivity().getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
        val userId = sharedPrefs.getInt("user_id", -1)
        if (userId != -1) {
            com.simats.localfoodies.models.OrderRepository.fetchOrders(userId)
        }
        setupOrders(view)
        return view
    }

    private fun setupOrders(view: View) {
        val rvOrders = view.findViewById<RecyclerView>(R.id.rvOrders)
        val tvActiveTab = view.findViewById<android.widget.TextView>(R.id.tvActiveTab)
        val tvHistoryTab = view.findViewById<android.widget.TextView>(R.id.tvHistoryTab)
        
        var currentFilter = listOf(OrderStatus.DELIVERED, OrderStatus.CANCELLED)

        fun updateUI(orders: List<Order>) {
            val activeCount = orders.count { it.status == OrderStatus.ACTIVE }
            val historyCount = orders.count { it.status != OrderStatus.ACTIVE }

            tvActiveTab.text = "Active\n($activeCount)"
            tvHistoryTab.text = "History ($historyCount)"

            val filtered = orders.filter { it.status in currentFilter }
            rvOrders.adapter = com.simats.localfoodies.adapters.OrderAdapter(filtered) { order ->
                val intent = android.content.Intent(requireContext(), com.simats.localfoodies.TrackOrderActivity::class.java)
                intent.putExtra("ORDER_ID", order.id)
                intent.putExtra("KITCHEN_NAME", order.kitchenName)
                intent.putExtra("ORDER_STATUS", order.rawStatus)
                intent.putExtra("DELIVERY_ADDRESS", order.deliveryAddress)
                startActivity(intent)
            }
        }

        // Observe changes
        viewLifecycleOwner.lifecycleScope.launchWhenStarted {
            com.simats.localfoodies.models.OrderRepository.orders.collect { orders ->
                updateUI(orders)
            }
        }

        tvActiveTab.setOnClickListener {
            currentFilter = listOf(OrderStatus.ACTIVE)
            updateTabUI(tvActiveTab, tvHistoryTab)
            updateUI(com.simats.localfoodies.models.OrderRepository.orders.value)
        }

        tvHistoryTab.setOnClickListener {
            currentFilter = listOf(OrderStatus.DELIVERED, OrderStatus.CANCELLED)
            updateTabUI(tvHistoryTab, tvActiveTab)
            updateUI(com.simats.localfoodies.models.OrderRepository.orders.value)
        }

        rvOrders.layoutManager = LinearLayoutManager(requireContext())
        tvHistoryTab.performClick()
    }

    private fun updateTabUI(selected: android.widget.TextView, unselected: android.widget.TextView) {
        selected.setBackgroundResource(R.drawable.bg_nav_item_selected)
        selected.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#4CAF50")))
        selected.setTextColor(android.graphics.Color.WHITE)
        selected.setTypeface(null, android.graphics.Typeface.BOLD)
        
        unselected.setBackgroundResource(R.drawable.bg_search_bar)
        unselected.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#F5F5F5")))
        unselected.setTextColor(android.graphics.Color.parseColor("#757575"))
        unselected.setTypeface(null, android.graphics.Typeface.NORMAL)
    }
}

