package com.example.remainder.screens.report

import android.content.Context
import java.util.Calendar

class ReportPresenter(
    private val view: ReportContract.View,
    private val model: ReportModel,
    private val context: Context
) : ReportContract.Presenter {

    private val calendar = Calendar.getInstance()

    override fun onViewReady() = loadAndDisplay()

    override fun onPreviousMonthClicked() {
        calendar.add(Calendar.MONTH, -1)
        loadAndDisplay()
    }

    override fun onNextMonthClicked() {
        calendar.add(Calendar.MONTH, 1)
        loadAndDisplay()
    }

    private fun loadAndDisplay() {
        val year     = calendar.get(Calendar.YEAR)
        val month    = calendar.get(Calendar.MONTH)
        val username = view.getLoggedInUsername()

        view.showMonthLabel(formatMonthLabel(year, month))

        val transactions = model.getTransactionsForMonth(context, username, year, month)

        val hasExpenses = transactions.any { it.type.equals("Expense", ignoreCase = true) }
        view.showEmptyState(!hasExpenses)

        view.showTotalExpense(model.getTotalExpense(transactions))
        view.showTotalIncome(model.getTotalIncome(transactions))
        view.showCategoryBreakdown(model.getCategoryBreakdown(transactions))

        val (need, want) = model.getTagBreakdown(transactions)
        view.showTagBreakdown(need, want)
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