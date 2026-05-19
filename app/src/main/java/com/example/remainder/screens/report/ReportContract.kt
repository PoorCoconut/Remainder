package com.example.remainder.screens.report

interface ReportContract {

    interface View {
        fun getLoggedInUsername(): String
        fun showMonthLabel(label: String)
        fun showTotalExpense(amount: Double)
        fun showTotalIncome(amount: Double)
        fun showCategoryBreakdown(items: List<CategoryBreakdownItem>)
        fun showTagBreakdown(needAmount: Double, wantAmount: Double)
        fun showEmptyState(show: Boolean)
        fun showMessage(message: String)
    }

    interface Presenter {
        fun onViewReady()
        fun onPreviousMonthClicked()
        fun onNextMonthClicked()
    }
}

data class CategoryBreakdownItem(
    val category: String,
    val amount: Double,
    val percentage: Float
)