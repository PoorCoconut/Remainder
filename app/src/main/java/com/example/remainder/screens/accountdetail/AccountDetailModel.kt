package com.example.remainder.screens.accountdetail

import android.content.Context
import com.example.remainder.data.models.Transaction
import com.example.remainder.data.repositories.TransactionRepository
import com.example.remainder.data.repositories.UserProfileRepository

class AccountDetailModel {

    fun getBalance(context: Context, username: String, accountName: String): Double {
        return UserProfileRepository.getAccountBalance(context, username, accountName)
    }

    fun setBalance(context: Context, username: String, accountName: String, newBalance: Double) {
        UserProfileRepository.setAccountBalance(context, username, accountName, newBalance)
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

    fun parseBalance(raw: String): Double? {
        val value = raw.toDoubleOrNull() ?: return null
        return if (value >= 0) value else null
    }
}