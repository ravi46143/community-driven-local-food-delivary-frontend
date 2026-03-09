package com.simats.localfoodies

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import com.simats.localfoodies.models.*
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChefOrderDetailActivity : AppCompatActivity() {

    private var orderId: Int = -1
    private var orderResponse: OrderResponse? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chef_order_detail)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val orderJson = intent.getStringExtra("ORDER_DATA")
        if (orderJson != null) {
            orderResponse = Gson().fromJson(orderJson, OrderResponse::class.java)
            orderId = orderResponse?.id ?: -1
            // Show preliminary data while fetching details
            orderResponse?.let { setupBasicUI(it) }
        } else {
            orderId = intent.getIntExtra("ORDER_ID", -1)
        }

        if (orderId != -1) {
            fetchOrderDetails()
        } else {
            finish()
        }
    }

    private fun fetchOrderDetails() {
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        progressBar?.visibility = View.VISIBLE

        RetrofitClient.instance.getOrderDetails(orderId).enqueue(object : Callback<OrderDetailResponse> {
            override fun onResponse(call: Call<OrderDetailResponse>, response: Response<OrderDetailResponse>) {
                progressBar?.visibility = View.GONE
                if (response.isSuccessful) {
                    response.body()?.let { setupDetailedUI(it) }
                } else {
                    Toast.makeText(this@ChefOrderDetailActivity, "Failed to load order details", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<OrderDetailResponse>, t: Throwable) {
                progressBar?.visibility = View.GONE
                Toast.makeText(this@ChefOrderDetailActivity, "Network error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupBasicUI(order: OrderResponse) {
        findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }
        updateStatusBanner(order.status)
        findViewById<TextView>(R.id.tvCustomerName).text = order.customerName ?: "Loading..."
        findViewById<TextView>(R.id.tvCustomerPhone).text = order.customerPhone ?: "..."
        findViewById<TextView>(R.id.tvAddressFull).text = order.deliveryAddress ?: "Loading location..."
        findViewById<TextView>(R.id.tvCustomerPaid).text = "₹${order.totalAmount.toInt()}"
        
        val tvPayment = findViewById<TextView>(R.id.tvPaymentMethod)
        tvPayment?.text = when {
            order.paymentMethod?.startsWith("Razorpay") == true -> "Razorpay"
            order.paymentMethod == "Wallet" -> "Wallet"
            else -> "Cash on Delivery"
        }
        
        // Handle customer note visibility
        val cvNote = findViewById<View>(R.id.cvCustomerNote)
        if (!order.customerNote.isNullOrBlank()) {
            cvNote.visibility = View.VISIBLE
            findViewById<TextView>(R.id.tvCustomerNote).text = order.customerNote
        } else {
            cvNote.visibility = View.GONE
        }
        
        setupActions(order.status)
    }

    private fun setupDetailedUI(details: OrderDetailResponse) {
        findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

        // Status Banner
        updateStatusBanner(details.status)

        // Customer Info
        findViewById<TextView>(R.id.tvCustomerName).text = details.customer.name
        findViewById<TextView>(R.id.tvCustomerPhone).text = details.customer.phone
        findViewById<TextView>(R.id.tvCustomerRating).text = "★ 4.8" // Fixed or from another source if available
        
        findViewById<View>(R.id.btnCallCustomer).setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${details.customer.phone}"))
            startActivity(intent)
        }

        // Delivery Address
        val address = details.delivery_address
        val addressText = if (address != null) {
            "${address.address_line}\n${address.city}"
        } else {
            "No address provided"
        }
        findViewById<TextView>(R.id.tvAddressFull).text = addressText

        // Order Items
        val container = findViewById<LinearLayout>(R.id.llOrderItemsContainer)
        container.removeAllViews()
        val inflater = LayoutInflater.from(this)

        details.items.forEach { item ->
            val itemView = inflater.inflate(R.layout.item_order_detail_item, container, false)
            itemView.findViewById<TextView>(R.id.tvItemName).text = item.dish_name
            itemView.findViewById<TextView>(R.id.tvItemQty).text = "Qty: ${item.quantity}"
            itemView.findViewById<TextView>(R.id.tvItemPrice).text = "₹${item.price.toInt()}"
            container.addView(itemView)
        }

        // Bill Details
        findViewById<TextView>(R.id.tvItemTotal).text = "₹${details.total_amount.toInt()}"
        findViewById<TextView>(R.id.tvCustomerPaid).text = "₹${details.total_amount.toInt()}"
        
        val tvPaymentDetail = findViewById<TextView>(R.id.tvPaymentMethod)
        tvPaymentDetail?.text = when {
            details.paymentMethod?.startsWith("Razorpay") == true -> "Razorpay"
            details.paymentMethod == "Wallet" -> "Wallet"
            else -> "Cash on Delivery"
        }
        
        // Use placeholder fees for now as they aren't in the new detailed API
        findViewById<TextView>(R.id.tvDeliveryFee).text = "₹30"
        findViewById<TextView>(R.id.tvPlatformFee).text = "₹21"
        
        val earnings = details.total_amount * 0.85 // 85% of total
        findViewById<TextView>(R.id.tvChefEarnings).text = "₹${earnings.toInt()}"

        // Customer Note in detailed UI
        val cvNote = findViewById<View>(R.id.cvCustomerNote)
        if (!details.customerNote.isNullOrBlank()) {
            cvNote.visibility = View.VISIBLE
            findViewById<TextView>(R.id.tvCustomerNote).text = details.customerNote
        } else {
            cvNote.visibility = View.GONE
        }

        // Action Buttons
        setupActions(details.status)
    }

    private fun updateStatusBanner(status: String) {
        val statusTitle = findViewById<TextView>(R.id.tvStatusTitle)
        val statusSubtitle = findViewById<TextView>(R.id.tvStatusSubtitle)
        
        when (status.lowercase()) {
            "pending" -> {
                statusTitle.text = "Order Received"
                statusSubtitle.text = "Accept and start cooking immediately"
            }
            "accepted" -> {
                statusTitle.text = "Order Accepted"
                statusSubtitle.text = "Start preparing the food"
            }
            "preparing" -> {
                statusTitle.text = "Food Being Prepared"
                statusSubtitle.text = "Kitchen is busy! Cook with love."
            }
            "out_for_delivery" -> {
                statusTitle.text = "Out for Delivery"
                statusSubtitle.text = "Our partner is on the way"
            }
            "delivered" -> {
                statusTitle.text = "Handed Over"
                statusSubtitle.text = "Great job! Customer is enjoying your food."
            }
            else -> {
                statusTitle.text = "Status: ${status.replaceFirstChar { it.uppercase() }}"
                statusSubtitle.text = "Details updated in real-time"
            }
        }
    }

    private fun setupActions(status: String) {
        val btnPrimary = findViewById<Button>(R.id.btnPrimaryAction)
        val btnDecline = findViewById<Button>(R.id.btnDeclineOrder)

        when (status.lowercase()) {
            "pending" -> {
                btnPrimary.text = "Accept Order"
                btnDecline.visibility = View.VISIBLE
                btnPrimary.setOnClickListener { updateStatus("accepted") }
                btnDecline.setOnClickListener { updateStatus("declined") }
            }
            "accepted" -> {
                btnPrimary.text = "Start Preparing"
                btnDecline.visibility = View.GONE
                btnPrimary.setOnClickListener { updateStatus("preparing") }
            }
            "preparing" -> {
                btnPrimary.text = "Mark Out for Delivery"
                btnDecline.visibility = View.GONE
                btnPrimary.setOnClickListener { updateStatus("out_for_delivery") }
            }
            "out_for_delivery" -> {
                btnPrimary.text = "Mark as Delivered"
                btnDecline.visibility = View.GONE
                btnPrimary.setOnClickListener { updateStatus("delivered") }
            }
            else -> {
                findViewById<View>(R.id.btnPrimaryAction).parent.let {
                    (it as View).visibility = View.GONE
                }
            }
        }
    }

    private fun updateStatus(newStatus: String) {
        val btnPrimary = findViewById<Button>(R.id.btnPrimaryAction)
        btnPrimary.isEnabled = false
        
        RetrofitClient.instance.updateOrderStatus(orderId, OrderStatusUpdate(newStatus))
            .enqueue(object : Callback<OrderResponse> {
                override fun onResponse(call: Call<OrderResponse>, response: Response<OrderResponse>) {
                    btnPrimary.isEnabled = true
                    if (response.isSuccessful) {
                        fetchOrderDetails() // Refresh details after status update
                        Toast.makeText(this@ChefOrderDetailActivity, "Status updated to $newStatus", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@ChefOrderDetailActivity, "Update failed", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<OrderResponse>, t: Throwable) {
                    btnPrimary.isEnabled = true
                    Toast.makeText(this@ChefOrderDetailActivity, "Network error", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
