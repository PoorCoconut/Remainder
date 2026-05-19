package com.example.remainder.screens.dashboard

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.example.remainder.R
import com.example.remainder.data.models.Transaction
import com.example.remainder.screens.addtransaction.AddTransactionActivity
import com.example.remainder.screens.report.CategoryBreakdownItem
import com.example.remainder.utils.NavHelper
import com.example.remainder.utils.getButtonView
import com.example.remainder.utils.toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardActivity : Activity(), DashboardContract.View {

    private lateinit var presenter: DashboardContract.Presenter

    // Greeting
    private lateinit var textViewGreeting: TextView

    // Time-span filter buttons
    private lateinit var buttonFilterToday: Button
    private lateinit var buttonFilterWeek: Button
    private lateinit var buttonFilterMonth: Button

    // Time span label
    private lateinit var textViewSpanLabel: TextView

    // Summary cards
    private lateinit var textViewSummaryIncome: TextView
    private lateinit var textViewSummaryExpense: TextView
    private lateinit var textViewSummaryNet: TextView

    // Recommendation
    private lateinit var layoutRecommendation: LinearLayout
    private lateinit var textViewRecommendation: TextView

    // Recent transactions
    private lateinit var textViewEmptyTransactions: TextView
    private lateinit var layoutRecentTransactions: LinearLayout
    private lateinit var buttonSeeAllTransactions: Button

    // Category report
    private lateinit var textViewEmptyReport: TextView
    private lateinit var layoutCategoryReport: LinearLayout

    // FAB / Add
    private lateinit var buttonAddTransaction: Button

    private var loggedInUsername: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        loggedInUsername = intent.getStringExtra(NavHelper.EXTRA_USERNAME) ?: ""

        // Bind views
        textViewGreeting          = findViewById(R.id.textViewGreeting)
        buttonFilterToday         = getButtonView(R.id.buttonFilterToday)
        buttonFilterWeek          = getButtonView(R.id.buttonFilterWeek)
        buttonFilterMonth         = getButtonView(R.id.buttonFilterMonth)
        textViewSpanLabel         = findViewById(R.id.textViewSpanLabel)
        textViewSummaryIncome     = findViewById(R.id.textViewSummaryIncome)
        textViewSummaryExpense    = findViewById(R.id.textViewSummaryExpense)
        textViewSummaryNet        = findViewById(R.id.textViewSummaryNet)
        layoutRecommendation      = findViewById(R.id.layoutRecommendation)
        textViewRecommendation    = findViewById(R.id.textViewRecommendation)
        textViewEmptyTransactions = findViewById(R.id.textViewEmptyTransactions)
        layoutRecentTransactions  = findViewById(R.id.layoutRecentTransactions)
        buttonSeeAllTransactions  = getButtonView(R.id.buttonSeeAllTransactions)
        textViewEmptyReport       = findViewById(R.id.textViewEmptyReport)
        layoutCategoryReport      = findViewById(R.id.layoutCategoryReport)
        buttonAddTransaction      = getButtonView(R.id.buttonAddTransaction)

        // Filter listeners
        buttonFilterToday.setOnClickListener  { presenter.onTodayClicked();  highlightFilter(buttonFilterToday) }
        buttonFilterWeek.setOnClickListener   { presenter.on1WeekClicked();  highlightFilter(buttonFilterWeek) }
        buttonFilterMonth.setOnClickListener  { presenter.on1MonthClicked(); highlightFilter(buttonFilterMonth) }

        buttonSeeAllTransactions.setOnClickListener { presenter.onSeeAllTransactionsClicked() }
        buttonAddTransaction.setOnClickListener     { presenter.onAddTransactionClicked() }

        // ── Bottom nav ────────────────────────────────────────────────
        getButtonView(R.id.buttonNavDashboard).setOnClickListener   { /* already here */ }
        getButtonView(R.id.buttonNavTransaction).setOnClickListener { NavHelper.goToTransactions(this, loggedInUsername) }
        getButtonView(R.id.buttonNavReport).setOnClickListener      { NavHelper.goToReport(this, loggedInUsername) }
        getButtonView(R.id.buttonNavProfile).setOnClickListener     { NavHelper.goToProfile(this, loggedInUsername) }
        getButtonView(R.id.buttonNavSettings).setOnClickListener    { NavHelper.goToSettings(this, loggedInUsername) }

        highlightFilter(buttonFilterToday)

        presenter = DashboardPresenter(this, DashboardModel(), applicationContext)
        presenter.onViewReady()
    }

    override fun onResume() {
        super.onResume()
        presenter.onResume()
    }

    // ── DashboardContract.View ────────────────────────────────────────────

    override fun getLoggedInUsername(): String = loggedInUsername

    override fun showGreeting(username: String) {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 12 -> "Good morning"
            hour < 18 -> "Good afternoon"
            else      -> "Good evening"
        }
        textViewGreeting.text = "$greeting, $username!"
    }

    override fun showTimeSpanLabel(label: String) {
        textViewSpanLabel.text = label
    }

    override fun showTotalIncome(amount: Double) {
        textViewSummaryIncome.text = "₱%.2f".format(amount)
    }

    override fun showTotalExpense(amount: Double) {
        textViewSummaryExpense.text = "₱%.2f".format(amount)
    }

    override fun showNetBalance(amount: Double, isPositive: Boolean) {
        textViewSummaryNet.text = "₱%.2f".format(amount)
        textViewSummaryNet.setTextColor(
            if (isPositive) Color.parseColor("#10B981") else Color.parseColor("#EB5E28")
        )
    }

    override fun showRecentTransactions(transactions: List<Transaction>) {
        layoutRecentTransactions.removeAllViews()
        val fmt = SimpleDateFormat("MMM d", Locale.getDefault())
        transactions.forEach { tx ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 10, 0, 10)
            }

            // Date + category column
            val leftCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val dateText = TextView(this).apply {
                text      = fmt.format(Date(tx.timestamp))
                textSize  = 11f
                setTextColor(Color.parseColor("#6B7280"))
            }
            val categoryText = TextView(this).apply {
                text      = "${tx.category} • ${tx.tag}"
                textSize  = 13f
                setTextColor(Color.parseColor("#111827"))
            }
            leftCol.addView(dateText)
            leftCol.addView(categoryText)

            // Amount column
            val isExpense = tx.type.equals("Expense", ignoreCase = true)
            val amountText = TextView(this).apply {
                text = if (isExpense) "-₱%.2f".format(tx.amount) else "+₱%.2f".format(tx.amount)
                textSize = 14f
                setTextColor(
                    if (isExpense) Color.parseColor("#EB5E28") else Color.parseColor("#10B981")
                )
            }

            row.addView(leftCol)
            row.addView(amountText)

            // Divider
            val divider = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1
                ).also { it.topMargin = 2.dpToPx() }
                setBackgroundColor(Color.parseColor("#F3F4F6"))
            }

            layoutRecentTransactions.addView(row)
            layoutRecentTransactions.addView(divider)
        }
    }

    override fun showEmptyTransactions(show: Boolean) {
        textViewEmptyTransactions.visibility = if (show) View.VISIBLE else View.GONE
        layoutRecentTransactions.visibility  = if (show) View.GONE    else View.VISIBLE
        buttonSeeAllTransactions.visibility  = if (show) View.GONE    else View.VISIBLE
    }

    override fun showCategoryBreakdown(items: List<CategoryBreakdownItem>) {
        layoutCategoryReport.removeAllViews()

        // Updated colors to match the new brand palette
        val colors = listOf(
            "#1B3668", "#EB5E28", "#F09B22", "#7C3AED",
            "#DC2626", "#D97706", "#059669", "#DB2777"
        )
        items.forEachIndexed { index, item ->
            val color = colors[index % colors.size]

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 6, 0, 6)
            }

            val dot = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(10.dpToPx(), 10.dpToPx()).also {
                    it.topMargin = 4.dpToPx()
                    it.marginEnd = 8.dpToPx()
                }
                setBackgroundColor(Color.parseColor(color))
            }
            val nameText = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                text     = item.category
                textSize = 13f
                setTextColor(Color.parseColor("#374151"))
            }
            val pctText = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).also { it.marginEnd = 10.dpToPx() }
                text     = "%.0f%%".format(item.percentage)
                textSize = 11f
                setTextColor(Color.parseColor("#6B7280"))
            }
            val amountText = TextView(this).apply {
                text     = "₱%.2f".format(item.amount)
                textSize = 13f
                setTextColor(Color.parseColor("#111827"))
            }

            row.addView(dot)
            row.addView(nameText)
            row.addView(pctText)
            row.addView(amountText)
            layoutCategoryReport.addView(row)
        }
    }

    override fun showEmptyReport(show: Boolean) {
        textViewEmptyReport.visibility  = if (show) View.VISIBLE else View.GONE
        layoutCategoryReport.visibility = if (show) View.GONE    else View.VISIBLE
    }

    override fun showRecommendation(message: String) {
        textViewRecommendation.text = message
    }

    override fun showRecommendationSection(show: Boolean) {
        layoutRecommendation.visibility = if (show) View.VISIBLE else View.GONE
    }

    override fun navigateToAddTransaction() {
        val intent = Intent(this, AddTransactionActivity::class.java)
        intent.putExtra(NavHelper.EXTRA_USERNAME, loggedInUsername)
        startActivity(intent)
    }

    override fun navigateToTransactions() {
        NavHelper.goToTransactions(this, loggedInUsername)
    }

    override fun showMessage(message: String) = toast(message)

    // ── Helpers ───────────────────────────────────────────────────────────

    private fun highlightFilter(active: Button) {
        val all = listOf(buttonFilterToday, buttonFilterWeek, buttonFilterMonth)
        all.forEach { btn ->
            // Use backgroundTintList instead of setBackgroundColor to keep rounded corners!
            btn.backgroundTintList = android.content.res.ColorStateList.valueOf(
                if (btn == active) Color.parseColor("#EB5E28") else Color.parseColor("#2D4A86")
            )
            btn.setTextColor(
                if (btn == active) Color.WHITE else Color.parseColor("#D1D5DB")
            )
        }
    }

    private fun Int.dpToPx(): Int = (this * resources.displayMetrics.density).toInt()
}