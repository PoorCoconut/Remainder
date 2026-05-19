package com.example.remainder.screens.transactions

interface TransactionsContract {

    interface View {
        fun getLoggedInUsername(): String
        fun showTransactions(items: List<TransactionListItem>)   // grouped list
        fun showMonthLabel(label: String)
        fun showEmptyState(show: Boolean)
        fun updateSummary(totalIncome: Double, totalExpense: Double)
        fun navigateToAddTransaction()
        fun navigateToEditTransaction(transactionId: String)
        fun showMessage(message: String)
    }

    interface Presenter {
        fun onViewReady()
        fun onPreviousMonthClicked()
        fun onNextMonthClicked()
        fun onAddTransactionClicked()
        fun onTransactionClicked(id: String)
        fun onTransactionLongClicked(id: String)
        fun onResume()
    }
}