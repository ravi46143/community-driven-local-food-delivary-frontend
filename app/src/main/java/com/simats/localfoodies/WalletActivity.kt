package com.simats.localfoodies

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.lifecycleScope
import com.simats.localfoodies.adapters.TransactionAdapter
import com.simats.localfoodies.models.WalletRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

class WalletActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wallet)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val tvBalance = findViewById<TextView>(R.id.tvBalance)
        val btnAddMoney = findViewById<android.view.View>(R.id.btnAddMoney)
        val rvTransactions = findViewById<RecyclerView>(R.id.rvTransactions)

        btnBack.setOnClickListener { finish() }

        // Setup RecyclerView
        rvTransactions.layoutManager = LinearLayoutManager(this)

        // Observe Data
        lifecycleScope.launch {
            WalletRepository.balance.collect { balance ->
                tvBalance.text = "₹$balance"
            }
        }

        lifecycleScope.launch {
            WalletRepository.transactions.collect { transactions ->
                rvTransactions.adapter = TransactionAdapter(transactions)
            }
        }

        // Fetch Data
        val userId = getSharedPreferences("user_prefs", MODE_PRIVATE).getInt("user_id", -1)
        if (userId != -1) {
            WalletRepository.fetchWallet(userId)
        }

        btnAddMoney.setOnClickListener {
            WalletRepository.addMoney(500)
            Toast.makeText(this, "₹500 added to your wallet!", Toast.LENGTH_SHORT).show()
        }
    }
}
