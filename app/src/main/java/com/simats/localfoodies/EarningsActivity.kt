package com.simats.localfoodies

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.models.OrderResponse
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EarningsActivity : AppCompatActivity() {

    private val apiService = RetrofitClient.instance

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_earnings)

        try { findViewById<View>(R.id.btnBack).setOnClickListener { finish() } } catch (_: Exception) {}

        val chefId = getSharedPreferences("user_prefs", MODE_PRIVATE).getInt("chef_id", -1)
        if (chefId == -1) {
            try { findViewById<TextView>(R.id.tvEmptyState).visibility = View.VISIBLE } catch (_: Exception) {}
            return
        }

        loadEarnings(chefId)
    }

    private fun loadEarnings(chefId: Int) {
        val tvLoading   = try { findViewById<TextView>(R.id.tvLoadingState) } catch (_: Exception) { null }
        val tvEmpty     = try { findViewById<TextView>(R.id.tvEmptyState) } catch (_: Exception) { null }
        val rvEarnings  = try { findViewById<RecyclerView>(R.id.rvEarnings) } catch (_: Exception) { null }

        tvLoading?.visibility = View.VISIBLE

        apiService.getChefOrders(chefId).enqueue(object : Callback<List<OrderResponse>> {
            override fun onResponse(call: Call<List<OrderResponse>>, response: Response<List<OrderResponse>>) {
                tvLoading?.visibility = View.GONE

                if (!response.isSuccessful) {
                    tvEmpty?.text = "Failed to load earnings"
                    tvEmpty?.visibility = View.VISIBLE
                    return
                }

                // Only show delivered orders
                val delivered = (response.body() ?: emptyList())
                    .filter { it.status.lowercase() == "delivered" }
                    .sortedByDescending { it.createdAt }

                if (delivered.isEmpty()) {
                    tvEmpty?.visibility = View.VISIBLE
                    tvEmpty?.text = "No delivered orders yet.\nEarnings will appear here once you deliver orders."
                    rvEarnings?.visibility = View.GONE
                    updateSummaryCards(emptyList())
                    return
                }

                tvEmpty?.visibility = View.GONE
                rvEarnings?.visibility = View.VISIBLE

                rvEarnings?.layoutManager = LinearLayoutManager(this@EarningsActivity)
                rvEarnings?.adapter = EarningsAdapter(delivered)

                updateSummaryCards(delivered)
            }

            override fun onFailure(call: Call<List<OrderResponse>>, t: Throwable) {
                tvLoading?.visibility = View.GONE
                tvEmpty?.text = "Network error. Please check your connection."
                tvEmpty?.visibility = View.VISIBLE
            }
        })
    }

    private fun updateSummaryCards(orders: List<OrderResponse>) {
        val total    = orders.sumOf { it.totalAmount }
        val count    = orders.size
        val today    = java.time.LocalDate.now().toString()
        val todayAmt = orders.filter { it.createdAt.startsWith(today) }.sumOf { it.totalAmount }

        try { findViewById<TextView>(R.id.tvTotalEarnings).text = "₹${total.toInt()}" } catch (_: Exception) {}
        try { findViewById<TextView>(R.id.tvTotalOrders).text = "$count Delivered" } catch (_: Exception) {}
        try { findViewById<TextView>(R.id.tvTodayEarnings).text = "₹${todayAmt.toInt()}" } catch (_: Exception) {}
    }
}

/** RecyclerView adapter for each delivered order earnings row */
class EarningsAdapter(private val orders: List<OrderResponse>) :
    RecyclerView.Adapter<EarningsAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvOrderId:   TextView = view.findViewById(R.id.tvEarOrderId)
        val tvDate:      TextView = view.findViewById(R.id.tvEarDate)
        val tvItems:     TextView = view.findViewById(R.id.tvEarItems)
        val tvAmount:    TextView = view.findViewById(R.id.tvEarAmount)
        val tvStatus:    TextView = view.findViewById(R.id.tvEarStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_earnings_row, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val order = orders[position]
        holder.tvOrderId.text = "#${order.id}"
        holder.tvDate.text    = order.createdAt.take(10)
        holder.tvAmount.text  = "₹${order.totalAmount.toInt()}"
        holder.tvStatus.text  = "✅ Delivered"
        holder.tvStatus.setTextColor(0xFF27AE60.toInt())

        val itemText = if (order.items.isNotEmpty())
            order.items.joinToString(", ") { "${it.quantity}× Dish #${it.dishId}" }
        else "Order items"
        holder.tvItems.text = itemText
    }

    override fun getItemCount() = orders.size
}
