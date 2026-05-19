package com.example.remainder.screens.dashboard

import android.content.Context

class DashboardPresenter(
    private val view: DashboardContract.View,
    private val model: DashboardModel,
    private val context: Context
) : DashboardContract.Presenter {

    private var currentSpan: TimeSpan = TimeSpan.TODAY

    override fun onViewReady() {
        view.showGreeting(view.getLoggedInUsername())
        loadAndDisplay()
    }

    override fun onResume() = loadAndDisplay()

    override fun onTodayClicked() {
        currentSpan = TimeSpan.TODAY
        loadAndDisplay()
    }

    override fun on1WeekClicked() {
        currentSpan = TimeSpan.ONE_WEEK
        loadAndDisplay()
    }

    override fun on1MonthClicked() {
        currentSpan = TimeSpan.ONE_MONTH
        loadAndDisplay()
    }

    override fun onAddTransactionClicked() {
        view.navigateToAddTransaction()
    }

    override fun onSeeAllTransactionsClicked() {
        view.navigateToTransactions()
    }

    // ── Private ───────────────────────────────────────────────────────────

    private fun loadAndDisplay() {
        val username = view.getLoggedInUsername()
        val label    = spanLabel(currentSpan)
        view.showTimeSpanLabel(label)

        val transactions = model.getTransactionsForSpan(context, username, currentSpan)

        val income  = model.getTotalIncome(transactions)
        val expense = model.getTotalExpense(transactions)
        val net     = income - expense

        view.showTotalIncome(income)
        view.showTotalExpense(expense)
        view.showNetBalance(net, isPositive = net >= 0.0)

        // ── Recent transactions (max 5) ───────────────────────────────
        val recent = model.getRecentTransactions(transactions)
        view.showEmptyTransactions(recent.isEmpty())
        view.showRecentTransactions(recent)

        // ── Category breakdown ────────────────────────────────────────
        val breakdown = model.getCategoryBreakdown(transactions)
        view.showEmptyReport(breakdown.isEmpty())
        view.showCategoryBreakdown(breakdown)

        // ── Recommendation ────────────────────────────────────────────
        val rec = model.buildRecommendation(transactions)
        if (rec != null) {
            view.showRecommendationSection(true)
            view.showRecommendation(rec)
        } else {
            view.showRecommendationSection(false)
        }
    }

    private fun spanLabel(span: TimeSpan): String = when (span) {
        TimeSpan.TODAY    -> "Today"
        TimeSpan.ONE_WEEK -> "Last 7 Days"
        TimeSpan.ONE_MONTH -> "Last 30 Days"
    }
}