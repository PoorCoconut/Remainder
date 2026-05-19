package com.example.remainder.screens.addtransaction

import android.content.Context
import com.example.remainder.data.models.Transaction
import com.example.remainder.data.repositories.TransactionRepository
import com.example.remainder.data.repositories.UserProfileRepository
import java.util.UUID

class AddTransactionModel {

    // ── Profile data ──────────────────────────────────────────────────────

    fun getAccountNames(context: Context, username: String): List<String> {
        return UserProfileRepository.loadProfile(context, username).accounts.map { it.name }
    }

    /**
     * Returns the correct category list for the given transaction type.
     * Income   → incomeCategories  (Salary, Allowance, Bonus, …)
     * Expense  → categories        (Food, Supplies, Personal, …)
     * Transfer → no categories needed; caller should not show the picker
     */
    fun getCategories(context: Context, username: String, type: String): List<String> {
        val profile = UserProfileRepository.loadProfile(context, username)
        return if (type.equals("Income", ignoreCase = true)) {
            profile.incomeCategories.toList()
        } else {
            profile.categories.toList()
        }
    }

    // ── Save ──────────────────────────────────────────────────────────────

    fun saveTransaction(
        context: Context,
        username: String,
        type: String,
        account: String,
        category: String,
        tag: String,
        amount: Double,
        notes: String
    ): Transaction {
        return saveTransactionWithTimestamp(
            context   = context,
            username  = username,
            type      = type,
            account   = account,
            category  = category,
            tag       = tag,
            amount    = amount,
            notes     = notes,
            timestamp = System.currentTimeMillis()
        )
    }

    /**
     * Saves a transaction with an explicit timestamp.
     * Used by Transfer saves so both legs share the same timestamp and
     * appear together in the transaction list.
     */
    fun saveTransactionWithTimestamp(
        context: Context,
        username: String,
        type: String,
        account: String,
        category: String,
        tag: String,
        amount: Double,
        notes: String,
        timestamp: Long
    ): Transaction {
        val transaction = Transaction(
            id        = UUID.randomUUID().toString(),
            username  = username,
            type      = type,
            account   = account,
            category  = category,
            tag       = tag,
            amount    = amount,
            notes     = notes,
            timestamp = timestamp
        )
        TransactionRepository.addTransaction(context, transaction)
        applyBalanceDelta(context, username, account, type, amount)
        return transaction
    }

    // ── Edit ──────────────────────────────────────────────────────────────

    fun loadTransaction(context: Context, id: String): Transaction? {
        return TransactionRepository.findById(context, id)
    }

    fun updateTransaction(
        context: Context,
        id: String,
        username: String,
        oldType: String,
        oldAccount: String,
        oldAmount: Double,
        type: String,
        account: String,
        category: String,
        tag: String,
        amount: Double,
        notes: String,
        originalTimestamp: Long
    ): Transaction {
        reverseBalanceDelta(context, username, oldAccount, oldType, oldAmount)

        val updated = Transaction(
            id        = id,
            username  = username,
            type      = type,
            account   = account,
            category  = category,
            tag       = tag,
            amount    = amount,
            notes     = notes,
            timestamp = originalTimestamp
        )
        TransactionRepository.updateTransaction(context, updated)
        applyBalanceDelta(context, username, account, type, amount)
        return updated
    }

    // ── Balance helpers ───────────────────────────────────────────────────

    private fun applyBalanceDelta(
        context: Context, username: String, account: String, type: String, amount: Double
    ) {
        val delta = when {
            type.equals("Income",  ignoreCase = true) ->  amount
            type.equals("Expense", ignoreCase = true) -> -amount
            else -> 0.0
        }
        if (delta != 0.0) {
            UserProfileRepository.adjustAccountBalance(context, username, account, delta)
        }
    }

    private fun reverseBalanceDelta(
        context: Context, username: String, account: String, type: String, amount: Double
    ) {
        val delta = when {
            type.equals("Income",  ignoreCase = true) -> -amount
            type.equals("Expense", ignoreCase = true) ->  amount
            else -> 0.0
        }
        if (delta != 0.0) {
            UserProfileRepository.adjustAccountBalance(context, username, account, delta)
        }
    }

    // ── Expression evaluator ──────────────────────────────────────────────

    fun evaluateExpression(expression: String): Double? {
        return try {
            val result = evalSimple(expression.trim())
            if (result != null && result > 0) result else null
        } catch (e: Exception) { null }
    }

    private fun evalSimple(expr: String): Double? {
        for (i in expr.indices.reversed()) {
            if (i == 0) break
            when (expr[i]) {
                '+' -> { val l = evalSimple(expr.substring(0, i)) ?: return null; val r = expr.substring(i + 1).toDoubleOrNull() ?: return null; return l + r }
                '-' -> { val l = evalSimple(expr.substring(0, i)) ?: return null; val r = expr.substring(i + 1).toDoubleOrNull() ?: return null; return l - r }
                'x' -> { val l = evalSimple(expr.substring(0, i)) ?: return null; val r = expr.substring(i + 1).toDoubleOrNull() ?: return null; return l * r }
                '÷' -> { val l = evalSimple(expr.substring(0, i)) ?: return null; val r = expr.substring(i + 1).toDoubleOrNull() ?: return null; if (r == 0.0) return null; return l / r }
            }
        }
        return expr.toDoubleOrNull()
    }
}