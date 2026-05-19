package com.example.remainder.screens.report

import android.content.Context
import com.example.remainder.data.models.Transaction
import com.example.remainder.data.repositories.TransactionRepository

class ReportModel {

    fun getTransactionsForMonth(
        context: Context,
        username: String,
        year: Int,
        month: Int
    ): List<Transaction> {
        return TransactionRepository.loadForUserAndMonth(context, username, year, month)
    }

    fun getTotalExpense(transactions: List<Transaction>): Double {
        return transactions
            .filter { it.type.equals("Expense", ignoreCase = true) }
            .sumOf { it.amount }
    }

    fun getTotalIncome(transactions: List<Transaction>): Double {
        return transactions
            .filter { it.type.equals("Income", ignoreCase = true) }
            .sumOf { it.amount }
    }

    /*
     Groups expense transactions by category and returns each category's
     total amount plus its percentage of total expenses.
     Sorted descending by amount so the biggest spender is always first.
     */
    fun getCategoryBreakdown(transactions: List<Transaction>): List<CategoryBreakdownItem> {
        val expenses    = transactions.filter { it.type.equals("Expense", ignoreCase = true) }
        val totalExpense = expenses.sumOf { it.amount }
        if (totalExpense == 0.0) return emptyList()

        return expenses
            .groupBy { it.category }
            .map { (category, txList) ->
                val total = txList.sumOf { it.amount }
                CategoryBreakdownItem(
                    category   = category,
                    amount     = total,
                    percentage = ((total / totalExpense) * 100).toFloat()
                )
            }
            .sortedByDescending { it.amount }
    }

    /*
     Returns the total amounts tagged as "Need" vs "Want" [expenses only tho].
     */
    fun getTagBreakdown(transactions: List<Transaction>): Pair<Double, Double> {
        val expenses = transactions.filter { it.type.equals("Expense", ignoreCase = true) }
        val need = expenses.filter { it.tag.equals("Need", ignoreCase = true) }.sumOf { it.amount }
        val want = expenses.filter { it.tag.equals("Want", ignoreCase = true) }.sumOf { it.amount }
        return Pair(need, want)
    }
}