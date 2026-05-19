package com.example.remainder.data.repositories

import android.content.Context
import com.example.remainder.data.models.Transaction
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object TransactionRepository {

    private const val PREFS_NAME       = "remainder_transaction_prefs"
    private const val KEY_TRANSACTIONS = "transactions"

    private val gson = Gson()

    // ── Core persistence ──────────────────────────────────────────────────

    fun saveTransactions(context: Context, list: List<Transaction>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_TRANSACTIONS, gson.toJson(list)).apply()
    }

    fun loadTransactions(context: Context): MutableList<Transaction> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json  = prefs.getString(KEY_TRANSACTIONS, null) ?: return mutableListOf()
        val type  = object : TypeToken<MutableList<Transaction>>() {}.type
        return gson.fromJson(json, type)
    }

    // ── Convenience writes ────────────────────────────────────────────────

    fun addTransaction(context: Context, transaction: Transaction) {
        val list = loadTransactions(context)
        list.add(transaction)
        saveTransactions(context, list)
    }

    // Replaces the existing transaction that shares the same id
    fun updateTransaction(context: Context, updated: Transaction) {
        val list = loadTransactions(context).map { if (it.id == updated.id) updated else it }
        saveTransactions(context, list)
    }

    fun deleteTransaction(context: Context, id: String) {
        val list = loadTransactions(context).filter { it.id != id }
        saveTransactions(context, list)
    }

    // ── Filtered reads ────────────────────────────────────────────────────

    fun findById(context: Context, id: String): Transaction? {
        return loadTransactions(context).firstOrNull { it.id == id }
    }

    fun loadForUser(context: Context, username: String): List<Transaction> {
        return loadTransactions(context).filter {
            it.username.equals(username, ignoreCase = true)
        }
    }

    fun loadForUserAndMonth(
        context: Context,
        username: String,
        year: Int,
        month: Int       // Calendar.MONTH — 0-indexed (January = 0)
    ): List<Transaction> {
        val cal = java.util.Calendar.getInstance()
        return loadForUser(context, username).filter {
            cal.timeInMillis = it.timestamp
            cal.get(java.util.Calendar.YEAR)  == year &&
                    cal.get(java.util.Calendar.MONTH) == month
        }
    }
}