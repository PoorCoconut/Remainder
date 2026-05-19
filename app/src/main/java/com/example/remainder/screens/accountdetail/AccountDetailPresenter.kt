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
        val inputAmount = model.parseManualInput(raw)

        if (inputAmount == null) {
            view.showMessage("Please enter a valid amount greater than zero.")
            return
        }

        val username    = view.getLoggedInUsername()
        val accountName = view.getAccountName()

        val balanceBefore = model.getTransactionDrivenBalance(context, username, accountName)

        model.applyManualInput(
            context     = context,
            username    = username,
            accountName = accountName,
            inputAmount = inputAmount
        )

        val balanceAfter = model.getBalance(context, username, accountName)

        view.showBalance(balanceAfter)
        loadTransactions()

        view.showMessage(
            "Added ₱%.2f → balance updated from ₱%.2f to ₱%.2f"
                .format(inputAmount, balanceBefore, balanceAfter)
        )
    }

    override fun onDeleteTransactionClicked(id: String) {
        model.deleteTransaction(context, id)

        // Recompute and sync stored balance after deletion
        val username    = view.getLoggedInUsername()
        val accountName = view.getAccountName()
        val recomputed  = model.getTransactionDrivenBalance(context, username, accountName)
        UserProfileRepository_sync(context, username, accountName, recomputed)

        loadTransactions()
        view.showBalance(model.getBalance(context, username, accountName))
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

    // Thin helper so the presenter doesn't import the repository directly
    private fun UserProfileRepository_sync(
        context: Context,
        username: String,
        accountName: String,
        balance: Double
    ) {
        com.example.remainder.data.repositories.UserProfileRepository
            .setAccountBalance(context, username, accountName, balance)
    }
}