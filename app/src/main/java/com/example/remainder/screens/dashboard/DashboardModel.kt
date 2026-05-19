package com.example.remainder.screens.dashboard

import android.content.Context
import com.example.remainder.data.models.Transaction
import com.example.remainder.data.repositories.TransactionRepository
import com.example.remainder.screens.report.CategoryBreakdownItem
import java.util.Calendar

enum class TimeSpan { TODAY, ONE_WEEK, ONE_MONTH }

class DashboardModel {

    // ── Data fetching ─────────────────────────────────────────────────────

    fun getTransactionsForSpan(
        context: Context,
        username: String,
        span: TimeSpan
    ): List<Transaction> {
        val all = TransactionRepository.loadForUser(context, username)
        val cutoff = getCutoffMillis(span)
        return all.filter { it.timestamp >= cutoff }
    }

    fun getRecentTransactions(transactions: List<Transaction>, limit: Int = 5): List<Transaction> {
        return transactions.sortedByDescending { it.timestamp }.take(limit)
    }

    // ── Aggregations ──────────────────────────────────────────────────────

    fun getTotalIncome(transactions: List<Transaction>): Double {
        return transactions
            .filter { it.type.equals("Income", ignoreCase = true) }
            .sumOf { it.amount }
    }

    fun getTotalExpense(transactions: List<Transaction>): Double {
        return transactions
            .filter { it.type.equals("Expense", ignoreCase = true) }
            .sumOf { it.amount }
    }

    fun getCategoryBreakdown(transactions: List<Transaction>): List<CategoryBreakdownItem> {
        val expenses = transactions.filter { it.type.equals("Expense", ignoreCase = true) }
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

    // ── Recommendations ───────────────────────────────────────────────────

    /**
     * Generates a contextual nudge for the user.
     * Priority:
     *   1. If "Want" spending is over 40% of total expense → warn to cut Wants
     *   2. If there are no income transactions → remind to log income
     *   3. If they're in the green → encourage them
     *   4. Fallback generic tip
     */
    fun buildRecommendation(transactions: List<Transaction>): String? {
        if (transactions.isEmpty()) return null

        val expenses = transactions.filter { it.type.equals("Expense", ignoreCase = true) }
        val totalExpense = expenses.sumOf { it.amount }
        val wantExpense  = expenses.filter { it.tag.equals("Want", ignoreCase = true) }.sumOf { it.amount }
        val totalIncome  = transactions.filter { it.type.equals("Income", ignoreCase = true) }.sumOf { it.amount }

        if (totalExpense > 0.0 && wantExpense / totalExpense > 0.40) {
            val wantPct = ((wantExpense / totalExpense) * 100).toInt()
            val topWant = expenses
                .filter { it.tag.equals("Want", ignoreCase = true) }
                .groupBy { it.category }
                .maxByOrNull { (_, list) -> list.sumOf { it.amount } }
            val categoryNote = topWant?.let { " Most of it goes to ${it.key}." } ?: ""
            return "⚠\uFE0F $wantPct% of your spending is on Wants.$categoryNote Try cutting back to save more."
        }

        if (totalIncome == 0.0 && expenses.isNotEmpty()) {
            return "\uD83D\uDCB0 You haven't logged any income yet. Add an income entry to track your net balance accurately."
        }

        val net = totalIncome - totalExpense
        if (net > 0.0 && totalIncome > 0.0) {
            return "\uD83C\uDF1F Great job! You're spending less than you earn. Keep it up!"
        }

        return "\uD83D\uDCA1 Tip: Review your Want-tagged expenses — small cuts there add up fast."
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private fun getCutoffMillis(span: TimeSpan): Long {
        val cal = Calendar.getInstance()
        when (span) {
            TimeSpan.TODAY    -> {
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
            }
            TimeSpan.ONE_WEEK -> cal.add(Calendar.DAY_OF_YEAR, -7)
            TimeSpan.ONE_MONTH -> cal.add(Calendar.MONTH, -1)
        }
        return cal.timeInMillis
    }
}