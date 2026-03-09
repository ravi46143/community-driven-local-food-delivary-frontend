package com.simats.localfoodies.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.R
import com.simats.localfoodies.models.Transaction
import com.simats.localfoodies.models.TransactionType

class TransactionAdapter(private val transactions: List<Transaction>) :
    RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.ivTypeIcon)
        val title: TextView = view.findViewById(R.id.tvTransactionTitle)
        val date: TextView = view.findViewById(R.id.tvTransactionDate)
        val amount: TextView = view.findViewById(R.id.tvTransactionAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]

        holder.title.text = transaction.title
        holder.date.text = transaction.dateTime

        if (transaction.type == TransactionType.CREDIT) {
            holder.amount.text = "+₹${transaction.amount}"
            holder.amount.setTextColor(android.graphics.Color.parseColor("#2E7D32"))
            holder.icon.setImageResource(R.drawable.ic_nav_cart) // Placeholder for credit
            holder.icon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#E8F5E9")))
            holder.icon.setColorFilter(android.graphics.Color.parseColor("#2E7D32"))
        } else {
            holder.amount.text = "-₹${transaction.amount}"
            holder.amount.setTextColor(android.graphics.Color.parseColor("#D32F2F"))
            holder.icon.setImageResource(R.drawable.ic_nav_cart) // Placeholder for debit
            holder.icon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FFEBEE")))
            holder.icon.setColorFilter(android.graphics.Color.parseColor("#D32F2F"))
        }
    }

    override fun getItemCount() = transactions.size
}
