package com.simats.localfoodies

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.simats.localfoodies.models.*
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TrackOrderActivity : AppCompatActivity() {

    private val apiService = RetrofitClient.instance
    private val handler = Handler(Looper.getMainLooper())
    private var orderId = 0

    // Poll every 10 seconds for live status
    private val pollRunnable = object : Runnable {
        override fun run() {
            fetchOrderStatus()
            handler.postDelayed(this, 10_000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_track_order)

        orderId = intent.getIntExtra("ORDER_ID", intent.getIntExtra("order_id", 0))

        if (orderId == 0) {
            Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        try { findViewById<TextView>(R.id.tvOrderId).text = "Order #$orderId" } catch (_: Exception) {}
        try { findViewById<View>(R.id.btnBack).setOnClickListener { finish() } } catch (_: Exception) {}

        // Initial UI if status passed
        val initialStatus = intent.getStringExtra("ORDER_STATUS")
        if (initialStatus != null) {
            updateStatusUIWithDetails(OrderDetailResponse(
                order_id = orderId,
                status = initialStatus,
                total_amount = 0.0,
                created_at = "",
                customer = CustomerDetail("", "", ""),
                delivery_address = null,
                items = emptyList()
            ))
        }

        handler.post(pollRunnable)
    }

    override fun onResume() {
        super.onResume()
        fetchOrderStatus()
    }


    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(pollRunnable)
    }

    private fun fetchOrderStatus() {
        apiService.getOrderDetails(orderId).enqueue(object : Callback<OrderDetailResponse> {
            override fun onResponse(call: Call<OrderDetailResponse>, response: Response<OrderDetailResponse>) {
                if (response.isSuccessful) {
                    response.body()?.let { updateStatusUIWithDetails(it) }
                }
            }
            override fun onFailure(call: Call<OrderDetailResponse>, t: Throwable) {}
        })
    }

    private fun updateStatusUIWithDetails(details: OrderDetailResponse) {
        val status = details.status.trim().lowercase()
        val stepReached = when (status) {
            "pending", "accepted" -> 1
            "preparing"          -> 2
            "out_for_delivery"   -> 3
            "delivered"          -> 4
            else                 -> 1
        }

        // Header
        try {
            findViewById<TextView>(R.id.tvStatusBadge).text = status.replace("_", " ").replaceFirstChar { it.uppercase() }
            findViewById<TextView>(R.id.tvArrivalTime).text = when(stepReached) {
                1 -> "25 min away"
                2 -> "15 min away"
                3 -> "5 min away"
                4 -> "Arrived"
                else -> "Updating..."
            }
        } catch (_: Exception) {}

        // Cook Details
        try {
            val kitchenName = intent.getStringExtra("KITCHEN_NAME") ?: details.kitchenName ?: "Kitchen #$orderId"
            findViewById<TextView>(R.id.tvPartnerName).text = kitchenName
            
            // Show kitchen city if available
            val city = if (details.items.isNotEmpty()) "Nearby Primary Area" else "Local Area"
            findViewById<TextView>(R.id.tvCurrentLocation).text = city
            
            val randomDist = listOf("400m", "700m", "900m", "1.1 km").random()
            findViewById<TextView>(R.id.tvDistance).text = if (stepReached >= 4) "0 km" else randomDist
            findViewById<TextView>(R.id.tvMapBadge).text = if (stepReached >= 4) "Arrived" else "Approx. $randomDist away"
            
            findViewById<View>(R.id.btnCallPartner).setOnClickListener {
                val phone = details.chefPhone ?: "1234567890" // Using database phone with fallback
                val intent = android.content.Intent(android.content.Intent.ACTION_DIAL, android.net.Uri.parse("tel:$phone"))
                startActivity(intent)
            }
        } catch (_: Exception) {}

        // Order Summary & Billing Breakdown
        if (details.items.isNotEmpty()) {
            try {
                val container = findViewById<android.widget.LinearLayout>(R.id.llOrderItemsContainer)
                container.removeAllViews()
                val inflater = android.view.LayoutInflater.from(this)
                
                var itemTotal = 0.0
                details.items.forEach { item ->
                    val itemView = inflater.inflate(R.layout.item_order_detail_item, container, false)
                    itemView.findViewById<TextView>(R.id.tvItemName).text = item.dish_name
                    itemView.findViewById<TextView>(R.id.tvItemQty).text = "Qty: ${item.quantity}"
                    itemView.findViewById<TextView>(R.id.tvItemPrice).text = "₹${item.price.toInt()}"
                    container.addView(itemView)
                    itemTotal += (item.price * item.quantity)
                }
                
                findViewById<TextView>(R.id.tvItemTotal).text = "₹${itemTotal.toInt()}"
                findViewById<TextView>(R.id.tvDeliveryFee).text = "₹${details.deliveryFee?.toInt() ?: 30}"
                findViewById<TextView>(R.id.tvPlatformFee).text = "₹${details.platformFee?.toInt() ?: 21}"
                findViewById<TextView>(R.id.tvTotalAmount).text = "₹${details.total_amount.toInt()}"
                
                findViewById<TextView>(R.id.tvPaymentStatusDetail).text = when {
                    details.paymentMethod?.startsWith("Razorpay") == true -> "Paid via Razorpay"
                    details.paymentMethod == "Wallet" -> "Paid via Wallet"
                    else -> "Cash on Delivery"
                }

                // Delivery Address
                findViewById<TextView>(R.id.tvDeliveryAddressFull).text = details.delivery_address?.let { 
                    "${it.address_line}, ${it.city}" 
                } ?: "No address provided"

            } catch (_: Exception) {}
        } else {
            // Show fallback address from intent if possible
            val fallbackAddr = intent.getStringExtra("DELIVERY_ADDRESS")
            if (fallbackAddr != null) {
                findViewById<TextView>(R.id.tvDeliveryAddressFull).text = fallbackAddr
            }
        }

        // Timeline
        for (i in 1..4) {
            updateTimelineStep(i, stepReached >= i, stepReached)
        }

        if (status == "delivered" || status == "cancelled" || status == "declined") {
            handler.removeCallbacks(pollRunnable)
        }
    }

    private fun updateStatusUI(order: OrderResponse) {
        // Build preliminary details from OrderResponse
        val details = OrderDetailResponse(
            order_id = order.id,
            status = order.status,
            total_amount = order.totalAmount,
            created_at = order.createdAt,
            customer = CustomerDetail(order.customerName ?: "", order.customerPhone ?: "", ""),
            delivery_address = AddressDetail(order.deliveryAddress, null, null, null),
            items = order.items.map { OrderItemDetail(it.dishName ?: "Item", it.quantity, it.price) },
            customerNote = order.customerNote,
            paymentMethod = order.paymentMethod,
            deliveryFee = order.deliveryFee,
            platformFee = order.platformFee,
            kitchenName = intent.getStringExtra("KITCHEN_NAME"),
            chefPhone = order.chefPhone
        )
        updateStatusUIWithDetails(details)
    }


    private fun updateTimelineStep(stepIndex: Int, isCompleted: Boolean, stepReached: Int) {
        try {
            val iconId = resources.getIdentifier("ivStep$stepIndex", "id", packageName)
            val lineId = resources.getIdentifier("vLine$stepIndex", "id", packageName)
            val titleId = resources.getIdentifier("tvStep${stepIndex}Title", "id", packageName)
            
            val icon = findViewById<ImageView>(iconId)
            val title = findViewById<TextView>(titleId)
            
            if (isCompleted) {
                icon.backgroundTintList = android.content.res.ColorStateList.valueOf(ContextCompat.getColor(this, R.color.primary_green))
                icon.setImageResource(R.drawable.ic_status_check)
                icon.imageTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
                title.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
                if (lineId != 0) {
                    val line = findViewById<View>(lineId)
                    val nextStepReached = (stepReached > stepIndex)
                    if (nextStepReached) {
                        line.setBackgroundColor(ContextCompat.getColor(this, R.color.primary_green))
                    } else {
                        line.setBackgroundColor(0xFFEEEEEE.toInt())
                    }
                    line.alpha = 1.0f
                }
            } else {
                icon.backgroundTintList = android.content.res.ColorStateList.valueOf(0xFFEEEEEE.toInt())
                icon.imageTintList = android.content.res.ColorStateList.valueOf(0xFFBDBDBD.toInt())
                title.setTextColor(0xFFBDBDBD.toInt())
                if (lineId != 0) {
                    val line = findViewById<View>(lineId)
                    line.setBackgroundColor(0xFFEEEEEE.toInt())
                }
            }
        } catch (_: Exception) {}
    }
}
