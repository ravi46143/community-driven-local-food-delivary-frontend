package com.simats.localfoodies.models

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object WalletRepository {
    private val _balance = MutableStateFlow(0.0)
    val balance: StateFlow<Double> = _balance.asStateFlow()

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    fun clear() {
        _balance.value = 0.0
        _transactions.value = emptyList()
    }

    fun fetchWallet(userId: Int) {
        RetrofitClient.instance.getWalletBalance(userId).enqueue(object : Callback<WalletResponse> {
            override fun onResponse(call: Call<WalletResponse>, response: Response<WalletResponse>) {
                if (response.isSuccessful) {
                    val walletRes = response.body() ?: return
                    _balance.value = walletRes.balance
                    
                    val domainTransactions = walletRes.transactions?.map { res ->
                        Transaction(
                            id = res.id.toString(),
                            title = res.description,
                            dateTime = res.timestamp,
                            amount = res.amount.toString(),
                            type = if (res.type.lowercase() == "credit") TransactionType.CREDIT else TransactionType.DEBIT
                        )
                    } ?: emptyList()
                    
                    _transactions.value = domainTransactions
                }
            }

            override fun onFailure(call: Call<WalletResponse>, t: Throwable) {
                // Handle failure
            }
        })
    }

    fun getBalance() = _balance.value
    fun getTransactions() = _transactions.value

    fun addMoney(amount: Int) {
        // In a real app, this would be an API call
        _balance.value += amount
        val newTransaction = Transaction(
            id = System.currentTimeMillis().toString(),
            title = "Mock: Added Money",
            dateTime = "Just now",
            amount = amount.toString(),
            type = TransactionType.CREDIT
        )
        _transactions.value = listOf(newTransaction) + _transactions.value
    }
}
