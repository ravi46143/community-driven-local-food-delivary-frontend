package com.simats.localfoodies.adapters

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.ChefOrderDetailActivity
import com.simats.localfoodies.R
import com.simats.localfoodies.models.OrderResponse
import com.simats.localfoodies.models.OrderStatusUpdate
import com.simats.localfoodies.network.RetrofitClient
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChefOrderAdapter(
    private var orders: MutableList<OrderResponse>,
    private val onStatusChanged: () -> Unit
) : RecyclerView.Adapter<ChefOrderAdapter.OrderViewHolder>() {

    // Track which order IDs we've already notified for
    private val notifiedOrderIds = mutableSetOf<Int>()

    inner class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvOrderId:     TextView     = itemView.findViewById(R.id.tvOrderId)
        val tvOrderStatus: TextView     = itemView.findViewById(R.id.tvOrderStatus)
        val tvOrderTotal:  TextView     = itemView.findViewById(R.id.tvOrderTotal)
        val tvOrderItems:  TextView     = itemView.findViewById(R.id.tvOrderItems)
        val tvOrderTime:   TextView     = itemView.findViewById(R.id.tvOrderTime)

        // Action containers
        val llPendingActions:  LinearLayout? = try { itemView.findViewById(R.id.llPendingActions) } catch (_: Exception) { null }
        val llAcceptedActions: LinearLayout? = try { itemView.findViewById(R.id.llAcceptedActions) } catch (_: Exception) { null }
        val llPreparingActions:LinearLayout? = try { itemView.findViewById(R.id.llPreparingActions) } catch (_: Exception) { null }
        val llDeliveryActions: LinearLayout? = try { itemView.findViewById(R.id.llDeliveryActions) } catch (_: Exception) { null }

        // Legacy single action container
        val llActions: LinearLayout? = try { itemView.findViewById(R.id.llOrderActions) } catch (_: Exception) { null }

        // Buttons
        val btnAccept:      Button? = try { itemView.findViewById(R.id.btnAcceptOrder) } catch (_: Exception) { null }
        val btnDecline:     Button? = try { itemView.findViewById(R.id.btnDeclineOrder) } catch (_: Exception) { null }
        val btnPreparing:   Button? = try { itemView.findViewById(R.id.btnMarkPreparing) } catch (_: Exception) { null }
        val btnOutForDel:   Button? = try { itemView.findViewById(R.id.btnMarkOutForDelivery) } catch (_: Exception) { null }
        val btnDelivered:   Button? = try { itemView.findViewById(R.id.btnMarkDelivered) } catch (_: Exception) { null }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chef_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        val ctx = holder.itemView.context

        holder.tvOrderId.text    = "Order #${order.id}"
        holder.tvOrderTotal.text = "₹${order.totalAmount.toInt()}"
        holder.tvOrderTime.text  = order.createdAt.take(16).replace("T", "  ")

        val itemsSummary = if (order.items.isNotEmpty()) {
            order.items.joinToString("\n") { "  • ${it.quantity}× Dish #${it.dishId}" }
        } else "Items unavailable"
        holder.tvOrderItems.text = itemsSummary

        // Fire a local notification for new PENDING orders (once per order)
        if (order.status.lowercase() == "pending" && !notifiedOrderIds.contains(order.id)) {
            notifiedOrderIds.add(order.id)
            showNewOrderNotification(ctx, order)
        }

        // Status color
        val (statusColor, statusBg) = when (order.status.lowercase()) {
            "pending"          -> Pair(0xFFE67E22.toInt(), 0xFFFEF9E7.toInt())
            "accepted"         -> Pair(0xFF27AE60.toInt(), 0xFFD5F5E3.toInt())
            "preparing"        -> Pair(0xFF2980B9.toInt(), 0xFFD6EAF8.toInt())
            "out_for_delivery" -> Pair(0xFF8E44AD.toInt(), 0xFFF5EEF8.toInt())
            "delivered"        -> Pair(0xFF1E8449.toInt(), 0xFFD4EFDF.toInt())
            else               -> Pair(0xFFE74C3C.toInt(), 0xFFFDEDEC.toInt())
        }
        holder.tvOrderStatus.text = statusDisplay(order.status)
        holder.tvOrderStatus.setTextColor(statusColor)
        holder.tvOrderStatus.backgroundTintList = android.content.res.ColorStateList.valueOf(statusBg)

        // Hide all action groups first
        holder.llActions?.visibility          = View.GONE
        holder.llPendingActions?.visibility   = View.GONE
        holder.llAcceptedActions?.visibility  = View.GONE
        holder.llPreparingActions?.visibility = View.GONE
        holder.llDeliveryActions?.visibility  = View.GONE

        // Show relevant action buttons based on status
        when (order.status.lowercase()) {
            "pending" -> {
                if (holder.llPendingActions != null) {
                    holder.llPendingActions.visibility = View.VISIBLE
                } else {
                    // Fallback to legacy llOrderActions
                    holder.llActions?.visibility = View.VISIBLE
                }
                holder.btnAccept?.setOnClickListener {
                    updateStatus(ctx, holder, order, position, "accepted")
                }
                holder.btnDecline?.setOnClickListener {
                    updateStatus(ctx, holder, order, position, "declined")
                }
            }
            "accepted" -> {
                if (holder.llAcceptedActions != null) {
                    holder.llAcceptedActions.visibility = View.VISIBLE
                }
                holder.btnPreparing?.setOnClickListener {
                    updateStatus(ctx, holder, order, position, "preparing")
                }
            }
            "preparing" -> {
                if (holder.llPreparingActions != null) {
                    holder.llPreparingActions.visibility = View.VISIBLE
                }
                holder.btnOutForDel?.setOnClickListener {
                    updateStatus(ctx, holder, order, position, "out_for_delivery")
                }
            }
            "out_for_delivery" -> {
                if (holder.llDeliveryActions != null) {
                    holder.llDeliveryActions.visibility = View.VISIBLE
                }
                holder.btnDelivered?.setOnClickListener {
                    updateStatus(ctx, holder, order, position, "delivered")
                }
            }
            // delivered / declined / cancelled → no actions
        }

        // Navigate to details on click
        holder.itemView.setOnClickListener {
            val intent = Intent(ctx, ChefOrderDetailActivity::class.java)
            intent.putExtra("ORDER_DATA", Gson().toJson(order))
            ctx.startActivity(intent)
        }
    }

    private fun statusDisplay(status: String) = when (status.lowercase()) {
        "pending"          -> "⏳ Pending"
        "accepted"         -> "✅ Accepted"
        "preparing"        -> "👨‍🍳 Preparing"
        "out_for_delivery" -> "🛵 Out for Delivery"
        "delivered"        -> "🎉 Delivered"
        "declined"         -> "❌ Declined"
        "cancelled"        -> "❌ Cancelled"
        else               -> status.replaceFirstChar { it.uppercase() }
    }

    private fun updateStatus(
        ctx: Context, holder: OrderViewHolder,
        order: OrderResponse, position: Int, newStatus: String
    ) {
        // Disable all buttons while updating
        listOf(holder.btnAccept, holder.btnDecline, holder.btnPreparing, holder.btnOutForDel, holder.btnDelivered)
            .forEach { it?.isEnabled = false }

        RetrofitClient.instance.updateOrderStatus(order.id, OrderStatusUpdate(newStatus))
            .enqueue(object : Callback<OrderResponse> {
                override fun onResponse(call: Call<OrderResponse>, response: Response<OrderResponse>) {
                    listOf(holder.btnAccept, holder.btnDecline, holder.btnPreparing, holder.btnOutForDel, holder.btnDelivered)
                        .forEach { it?.isEnabled = true }

                    if (response.isSuccessful) {
                        response.body()?.let {
                            orders[position] = it
                            notifyItemChanged(position)
                            onStatusChanged()
                            val msg = when (newStatus) {
                                "accepted"         -> "Order accepted! Start preparing."
                                "preparing"        -> "Marked as Preparing 👨‍🍳"
                                "out_for_delivery" -> "Order is out for delivery 🛵"
                                "delivered"        -> "Order marked as Delivered 🎉"
                                "declined"         -> "Order declined."
                                else               -> "Status updated"
                            }
                            Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(ctx, "Failed to update order status", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: Call<OrderResponse>, t: Throwable) {
                    listOf(holder.btnAccept, holder.btnDecline, holder.btnPreparing, holder.btnOutForDel, holder.btnDelivered)
                        .forEach { it?.isEnabled = true }
                    Toast.makeText(ctx, "Network error", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun showNewOrderNotification(ctx: Context, order: OrderResponse) {
        val channelId = "new_orders"
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "New Orders", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Notifications for new incoming customer orders"
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }

        val itemsText = if (order.items.isNotEmpty())
            order.items.joinToString(", ") { "${it.quantity}× #${it.dishId}" }
        else "Order #${order.id}"

        val notification = NotificationCompat.Builder(ctx, channelId)
            .setSmallIcon(R.drawable.ic_food_plate)
            .setContentTitle("🔔 New Order Received! #${order.id}")
            .setContentText("₹${order.totalAmount.toInt()} — $itemsText")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Order #${order.id}\nTotal: ₹${order.totalAmount.toInt()}\nItems: $itemsText\n\nOpen the app to Accept or Decline!"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        nm.notify(order.id, notification)
    }

    fun updateOrders(newOrders: List<OrderResponse>) {
        orders.clear()
        orders.addAll(newOrders)
        notifyDataSetChanged()
    }

    override fun getItemCount() = orders.size
}
