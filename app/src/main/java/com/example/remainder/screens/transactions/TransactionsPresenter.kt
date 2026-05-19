package com.example.remainder.screens.transactions

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TransactionsPresenter(
    private val view: TransactionsContract.View,
    private val model: TransactionsModel,
    private val context: Context
) : TransactionsContract.Presenter {

    private val calendar  = Calendar.getInstance()
    private val dayFormat = SimpleDateFormat("EEE, MMM d", Locale.getDefault()) // "Mon, May 19"

    override fun onViewReady() = loadAndDisplay()
    override fun onResume()    = loadAndDisplay()

    override fun onPreviousMonthClicked() {
        calendar.add(Calendar.MONTH, -1)
        loadAndDisplay()
    }

    override fun onNextMonthClicked() {
        calendar.add(Calendar.MONTH, 1)
        loadAndDisplay()
    }

    override fun onAddTransactionClicked() = view.navigateToAddTransaction()

    override fun onTransactionClicked(id: String)     = view.navigateToEditTransaction(id)

    override fun onTransactionLongClicked(id: String) {
        model.deleteTransaction(context, id)
        loadAndDisplay()
        view.showMessage("Transaction deleted.")
    }

    // ── Core ──────────────────────────────────────────────────────────────

    private fun loadAndDisplay() {
        val year     = calendar.get(Calendar.YEAR)
        val month    = calendar.get(Calendar.MONTH)
        val username = view.getLoggedInUsername()

        view.showMonthLabel(formatMonthLabel(year, month))

        val transactions = model.getTransactionsForMonth(context, username, year, month)

        view.showEmptyState(transactions.isEmpty())
        view.showTransactions(buildGroupedList(transactions))
        view.updateSummary(
            totalIncome  = model.getTotalIncome(transactions),
            totalExpense = model.getTotalExpense(transactions)
        )
    }

    /**
     * Sorts transactions newest-first, then inserts a DateHeader whenever
     * the day changes. Result looks like:
     *
     *   DateHeader("Mon, May 19")
     *   TransactionRow(tx3)
     *   TransactionRow(tx2)
     *   DateHeader("Sun, May 18")
     *   TransactionRow(tx1)
     */
    private fun buildGroupedList(
        transactions: List<com.example.remainder.data.models.Transaction>
    ): List<TransactionListItem> {

        val sorted = transactions.sortedByDescending { it.timestamp }
        val result = mutableListOf<TransactionListItem>()

        var lastDayKey = ""   // "20260519" — changes when the date changes

        for (tx in sorted) {
            val cal = Calendar.getInstance().apply { timeInMillis = tx.timestamp }
            val dayKey = "%04d%02d%02d".format(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            )
            if (dayKey != lastDayKey) {
                lastDayKey = dayKey
                result.add(
                    TransactionListItem.DateHeader(
                        dayFormat.format(Date(tx.timestamp))
                    )
                )
            }
            result.add(TransactionListItem.TransactionRow(tx))
        }

        return result
    }

    private fun formatMonthLabel(year: Int, month: Int): String {
        val names = arrayOf(
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
        )
        return "${names[month]} $year"
    }
}