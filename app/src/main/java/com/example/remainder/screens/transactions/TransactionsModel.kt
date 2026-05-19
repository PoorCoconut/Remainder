package com.example.remainder.screens.transactions

import android.content.Context
import com.example.remainder.data.models.Transaction
import com.example.remainder.data.repositories.TransactionRepository

class TransactionsModel {

    fun getTransactionsForMonth(
        context: Context,
        username: String,
        year: Int,
        month: Int
    ): List<Transaction> {
        return TransactionRepository.loadForUserAndMonth(context, username, year, month)
    }

    fun deleteTransaction(context: Context, id: String) {
        TransactionRepository.deleteTransaction(context, id)
    }

    //Income (ADDS TO TOTAL)
    fun getTotalIncome(transactions: List<Transaction>): Double {
        return transactions
            .filter { it.type.equals("Income", ignoreCase = true) }
            .sumOf { it.amount }
    }

    //Expense (SUBTRACTS TO TOTAL)
    fun getTotalExpense(transactions: List<Transaction>): Double {
        return transactions
            .filter { it.type.equals("Expense", ignoreCase = true) }
            .sumOf { it.amount }
    }
}