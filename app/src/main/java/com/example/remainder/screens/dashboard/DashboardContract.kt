package com.example.remainder.screens.dashboard

import com.example.remainder.data.models.Transaction
import com.example.remainder.screens.report.CategoryBreakdownItem

interface DashboardContract {

    interface View {
        fun getLoggedInUsername(): String
        fun showGreeting(username: String)
        fun showTimeSpanLabel(label: String)
        fun showTotalIncome(amount: Double)
        fun showTotalExpense(amount: Double)
        fun showNetBalance(amount: Double, isPositive: Boolean)
        fun showRecentTransactions(transactions: List<Transaction>)
        fun showEmptyTransactions(show: Boolean)
        fun showCategoryBreakdown(items: List<CategoryBreakdownItem>)
        fun showEmptyReport(show: Boolean)
        fun showRecommendation(message: String)
        fun showRecommendationSection(show: Boolean)
        fun navigateToAddTransaction()
        fun navigateToTransactions()
        fun showMessage(message: String)
    }

    interface Presenter {
        fun onViewReady()
        fun onResume()
        fun onTodayClicked()
        fun on1WeekClicked()
        fun on1MonthClicked()
        fun onAddTransactionClicked()
        fun onSeeAllTransactionsClicked()
    }
}