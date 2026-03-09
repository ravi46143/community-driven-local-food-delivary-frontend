package com.simats.localfoodies.models

data class Transaction(
    val id: String,
    val title: String,
    val dateTime: String,
    val amount: String,
    val type: TransactionType
)

enum class TransactionType {
    CREDIT, DEBIT
}
