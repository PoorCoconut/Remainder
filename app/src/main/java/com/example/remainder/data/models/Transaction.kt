package com.example.remainder.data.models

data class Transaction(
    val id: String,           //UUID string — unique per transaction
    val username: String,     //Links this transaction to its owner
    val type: String,         //"Income", "Expense", or "Transfer"
    val account: String,      //The type of account it is [Cash, Card, Savings...]
    val category: String,     //The category it is in.
    val tag: String,          //"Need" or "Want"
    val amount: Double,
    val notes: String = "",   //Notes
    val timestamp: Long       //System.currentTimeMillis() — used for month filtering
)