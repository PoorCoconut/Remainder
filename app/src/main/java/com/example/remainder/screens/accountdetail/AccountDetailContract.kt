package com.example.remainder.screens.accountdetail

import com.example.remainder.data.models.Transaction

interface AccountDetailContract {

    interface View {
        fun getLoggedInUsername(): String
        fun getAccountName(): String
        fun getEnteredBalance(): String
        fun showAccountName(name: String)
        fun showBalance(balance: Double)
        fun showTransactions(transactions: List<Transaction>)
        fun showEmptyState(show: Boolean)
        fun showMessage(message: String)
        fun closeScreen()
    }

    interface Presenter {
        fun onViewReady()
        fun onSaveBalanceClicked()
        fun onDeleteTransactionClicked(id: String)
    }
}