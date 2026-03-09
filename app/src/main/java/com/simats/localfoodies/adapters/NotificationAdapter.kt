package com.simats.localfoodies.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.R
import com.simats.localfoodies.models.Notification
import com.simats.localfoodies.models.NotificationType

class NotificationAdapter(
    private val notifications: List<Notification>,
    private val onItemClick: (Notification) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    class NotificationViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.ivIcon)
        val title: TextView = view.findViewById(R.id.tvTitle)
        val message: TextView = view.findViewById(R.id.tvMessage)
        val time: TextView = view.findViewById(R.id.tvTime)
        val status: ImageView = view.findViewById(R.id.ivStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_notification, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        val notification = notifications[position]
        
        holder.itemView.setOnClickListener { onItemClick(notification) }

        holder.title.text = notification.title
        holder.message.text = notification.message
        holder.time.text = notification.time

        when (notification.type) {
            NotificationType.ORDER -> {
                holder.icon.setImageResource(R.drawable.ic_nav_orders)
                holder.icon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FFF3E0")))
                holder.icon.setColorFilter(android.graphics.Color.parseColor("#FF9800"))
            }
            NotificationType.OFFER -> {
                holder.icon.setImageResource(R.drawable.ic_nav_offers)
                holder.icon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#F3E5F5")))
                holder.icon.setColorFilter(android.graphics.Color.parseColor("#9C27B0"))
            }
            NotificationType.SYSTEM -> {
                holder.icon.setImageResource(R.drawable.ic_shield_check)
                holder.icon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#E8F5E9")))
                holder.icon.setColorFilter(android.graphics.Color.parseColor("#4CAF50"))
            }
            NotificationType.REVIEW -> {
                holder.icon.setImageResource(R.drawable.ic_chat)
                holder.icon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#E1F5FE")))
                holder.icon.setColorFilter(android.graphics.Color.parseColor("#0288D1"))
            }
            NotificationType.RATING -> {
                holder.icon.setImageResource(R.drawable.ic_star_rating)
                holder.icon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FFFDE7")))
                holder.icon.setColorFilter(android.graphics.Color.parseColor("#FBC02D"))
            }
        }

        if (notification.isRead) {
            holder.status.setImageResource(R.drawable.ic_status_check)
            holder.status.setColorFilter(android.graphics.Color.parseColor("#BDBDBD"))
        } else {
            holder.status.setImageResource(R.drawable.ic_status_check) // Using same drawable but tinting green dot style
            holder.status.setBackgroundResource(R.drawable.bg_badge_secondary)
            holder.status.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#4CAF50")))
            holder.status.setImageDrawable(null)
            val params = holder.status.layoutParams
            params.width = 10.dpToPx()
            params.height = 10.dpToPx()
            holder.status.layoutParams = params
        }
    }

    private fun Int.dpToPx(): Int = (this * android.content.res.Resources.getSystem().displayMetrics.density).toInt()

    override fun getItemCount() = notifications.size
}
