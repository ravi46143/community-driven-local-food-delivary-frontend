package com.simats.localfoodies

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class OrderSuccessActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_success)

        // Real data from CheckoutActivity
        val orderId       = intent.getIntExtra("order_id", 0)
        val total         = intent.getDoubleExtra("order_total", 0.0)
        val customerName  = intent.getStringExtra("customer_name") ?: "Customer"
        val address       = intent.getStringExtra("delivery_address") ?: ""
        val itemsSummary  = intent.getStringExtra("items_summary") ?: ""
        val itemsCount    = intent.getIntExtra("items_count", 0)
        val chefId        = intent.getIntExtra("chef_id", -1)
        val paymentMethod = intent.getStringExtra("payment_method") ?: "COD"

        // Bind to views
        try { findViewById<TextView>(R.id.tvOrderId).text = "#$orderId" } catch (_: Exception) {}
        try { findViewById<TextView>(R.id.tvOrderTotal).text = "₹${total.toInt()}" } catch (_: Exception) {}
        try { findViewById<TextView>(R.id.tvCustomerName).text = customerName } catch (_: Exception) {}
        try { findViewById<TextView>(R.id.tvDeliveryAddress).text = address } catch (_: Exception) {}
        try { findViewById<TextView>(R.id.tvItemsSummary).text = itemsSummary } catch (_: Exception) {}
        try { findViewById<TextView>(R.id.tvItemsCount).text = "$itemsCount item${if (itemsCount != 1) "s" else ""}" } catch (_: Exception) {}
        
        try { 
            val tvPayment = findViewById<TextView>(R.id.tvPaymentMethod)
            tvPayment.text = when {
                paymentMethod.startsWith("Razorpay") -> "Razorpay (Online)"
                paymentMethod == "Wallet" -> "Wallet"
                else -> "Cash on Delivery"
            }
        } catch (_: Exception) {}

        // Track Order
        try {
            findViewById<AppCompatButton>(R.id.btnTrackOrder).setOnClickListener {
                val intent = Intent(this, TrackOrderActivity::class.java).apply {
                    putExtra("ORDER_ID", orderId)
                    putExtra("chef_id", chefId)
                }
                startActivity(intent)
            }
        } catch (_: Exception) {}

        // Back Home
        try {
            findViewById<AppCompatButton>(R.id.btnBackHome).setOnClickListener {
                val intent = Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
            }
        } catch (_: Exception) {}
    }
}
