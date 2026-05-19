package com.example.remainder.screens.accountdetail

import android.content.Context
import com.example.remainder.data.models.Transaction
import com.example.remainder.data.repositories.TransactionRepository
import com.example.remainder.data.repositories.UserProfileRepository
import java.util.UUID

class AccountDetailModel {

    fun getBalance(context: Context, username: String, accountName: String): Double {
        return UserProfileRepository.getAccountBalance(context, username, accountName)
    }

    /**
     * Computes the running balance purely from transaction history.
     * Income → +amount, Expense → -amount, Transfer → ignored.
     */
    fun getTransactionDrivenBalance(
        context: Context,
        username: String,
        accountName: String
    ): Double {
        return TransactionRepository.loadForUser(context, username)
            .filter { it.account.equals(accountName, ignoreCase = true) }
            .sumOf { tx ->
                when {
                    tx.type.equals("Income",  ignoreCase = true) ->  tx.amount
                    tx.type.equals("Expense", ignoreCase = true) -> -tx.amount
                    else -> 0.0
                }
            }
    }

    /**
     * Applies a manual balance adjustment of [inputAmount].
     *
     * The [inputAmount] is treated as a VALUE TO ADD to the current
     * transaction-driven balance — not a target balance to set.
     *
     * Example:
     *   existing transactions → driven balance = -50
     *   user inputs           → 100
     *   new balance           → -50 + 100 = 50
     *
     * To avoid creating ghost transactions, the delta is absorbed by
     * editing the most recent existing Income (if adding) or Expense
     * (if subtracting) transaction for this account. Only if no suitable
     * transaction exists does it create a new one.
     *
     * The stored account balance is always synced to the final driven total.
     */
    fun applyManualInput(
        context: Context,
        username: String,
        accountName: String,
        inputAmount: Double      // the number the user typed — always positive, treated as +delta
    ) {
        // Delta is always positive (we add to whatever the current driven balance is)
        val delta = inputAmount

        // Try to absorb into an existing Income transaction (add = Income side)
        val absorbed = absorbDeltaIntoExistingTransaction(
            context     = context,
            username    = username,
            accountName = accountName,
            delta       = delta
        )

        if (!absorbed) {
            // No suitable existing transaction — create a minimal Income entry
            val adjustment = Transaction(
                id        = UUID.randomUUID().toString(),
                username  = username,
                type      = "Income",
                account   = accountName,
                category  = "Adjustment",
                tag       = "Need",
                amount    = delta,
                notes     = "Manual balance adjustment",
                timestamp = System.currentTimeMillis()
            )
            TransactionRepository.addTransaction(context, adjustment)
        }

        // Sync stored balance to match the new transaction-driven total
        val newBalance = getTransactionDrivenBalance(context, username, accountName)
        UserProfileRepository.setAccountBalance(context, username, accountName, newBalance)
    }

    /**
     * Finds the most recent Income transaction for this account and increases
     * its amount by [delta]. Updates it in place — no new transaction created.
     *
     * Returns true if a transaction was found and updated, false otherwise.
     */
    private fun absorbDeltaIntoExistingTransaction(
        context: Context,
        username: String,
        accountName: String,
        delta: Double
    ): Boolean {
        val all = TransactionRepository.loadForUser(context, username)
            .filter { it.account.equals(accountName, ignoreCase = true) }

        // Prefer the most recent Income transaction to absorb the addition
        val target = all
            .filter { it.type.equals("Income", ignoreCase = true) }
            .maxByOrNull { it.timestamp }
            ?: return false

        val updated = target.copy(amount = target.amount + delta)
        TransactionRepository.updateTransaction(context, updated)
        return true
    }

    fun getTransactionsForAccount(
        context: Context,
        username: String,
        accountName: String
    ): List<Transaction> {
        return TransactionRepository.loadForUser(context, username)
            .filter { it.account.equals(accountName, ignoreCase = true) }
            .sortedByDescending { it.timestamp }
    }

    fun deleteTransaction(context: Context, id: String) {
        TransactionRepository.deleteTransaction(context, id)
    }

    /**
     * Parses the user's raw input. Must be a positive number greater than zero.
     * Returns null if invalid.
     */
    fun parseManualInput(raw: String): Double? {
        val value = raw.toDoubleOrNull() ?: return null
        return if (value > 0) value else null
    }
}