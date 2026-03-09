package com.simats.localfoodies

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import android.widget.Toast
import com.simats.localfoodies.adapters.NotificationAdapter
import com.simats.localfoodies.models.NotificationRepository

class NotificationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val tvUnreadBadge = findViewById<TextView>(R.id.tvUnreadBadge)
        val btnClearAll = findViewById<android.view.View>(R.id.btnClearAll)
        val rvNotifications = findViewById<RecyclerView>(R.id.rvNotifications)

        btnBack.setOnClickListener { finish() }

        // Update Header Badge
        val unreadCount = NotificationRepository.getUnreadCount()
        tvUnreadBadge.text = unreadCount.toString()
        tvUnreadBadge.visibility = if (unreadCount > 0) android.view.View.VISIBLE else android.view.View.GONE

        // Setup List
        rvNotifications.layoutManager = LinearLayoutManager(this)
        
        // Observe Notifications from Repository
        lifecycleScope.launch {
            NotificationRepository.notifications.collect { notifications ->
                rvNotifications.adapter = NotificationAdapter(notifications) { notification ->
                    when (notification.type) {
                        com.simats.localfoodies.models.NotificationType.ORDER,
                        com.simats.localfoodies.models.NotificationType.RATING -> {
                            val orderIdString = if (notification.type == com.simats.localfoodies.models.NotificationType.RATING) {
                                notification.id.replace("rate_", "")
                            } else {
                                notification.id
                            }
                            val orderId = orderIdString.toIntOrNull() ?: return@NotificationAdapter
                            val intent = android.content.Intent(this@NotificationActivity, ChefOrderDetailActivity::class.java)
                            intent.putExtra("ORDER_ID", orderId)
                            startActivity(intent)
                            NotificationRepository.markAsRead(notification.id)
                        }
                        com.simats.localfoodies.models.NotificationType.REVIEW -> {
                            // Link to reviews if implemented, or just mark as read
                            NotificationRepository.markAsRead(notification.id)
                            Toast.makeText(this@NotificationActivity, "Review acknowledged", Toast.LENGTH_SHORT).show()
                        }
                        else -> {
                            NotificationRepository.markAsRead(notification.id)
                        }
                    }
                }
                
                // Show/Hide Clear All button based on notification list size
                btnClearAll.visibility = if (notifications.isNotEmpty()) android.view.View.VISIBLE else android.view.View.GONE
                
                val count = NotificationRepository.getUnreadCount()
                tvUnreadBadge.text = count.toString()
                tvUnreadBadge.visibility = if (count > 0) android.view.View.VISIBLE else android.view.View.GONE
            }
        }

        btnClearAll.setOnClickListener {
            NotificationRepository.clearAll()
        }
    }
}
