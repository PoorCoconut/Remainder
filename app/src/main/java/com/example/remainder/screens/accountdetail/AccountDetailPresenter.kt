package com.example.remainder.screens.accountdetail

import android.content.Context

class AccountDetailPresenter(
    private val view: AccountDetailContract.View,
    private val model: AccountDetailModel,
    private val context: Context
) : AccountDetailContract.Presenter {

    override fun onViewReady() {
        val username    = view.getLoggedInUsername()
        val accountName = view.getAccountName()

        view.showAccountName(accountName)
        view.showBalance(model.getBalance(context, username, accountName))
        loadTransactions()
    }

    override fun onSaveBalanceClicked() {
        val raw = view.getEnteredBalance().trim()
        val newBalance = model.parseBalance(raw)

        if (newBalance == null) {
            view.showMessage("Please enter a valid balance (0 or greater).")
            return
        }

        model.setBalance(context, view.getLoggedInUsername(), view.getAccountName(), newBalance)
        view.showBalance(newBalance)
        view.showMessage("Balance updated.")
    }

    override fun onDeleteTransactionClicked(id: String) {
        model.deleteTransaction(context, id)
        loadTransactions()
        view.showMessage("Transaction deleted.")
    }

    private fun loadTransactions() {
        val transactions = model.getTransactionsForAccount(
            context     = context,
            username    = view.getLoggedInUsername(),
            accountName = view.getAccountName()
        )
        view.showEmptyState(transactions.isEmpty())
        view.showTransactions(transactions)
    }
}