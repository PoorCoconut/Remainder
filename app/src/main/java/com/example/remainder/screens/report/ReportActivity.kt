package com.example.remainder.screens.report

import android.app.Activity
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.example.remainder.R
import com.example.remainder.utils.NavHelper
import com.example.remainder.utils.getButtonView
import com.example.remainder.utils.toast

class ReportActivity : Activity(), ReportContract.View {

    private lateinit var presenter: ReportContract.Presenter

    private lateinit var textViewMonth: TextView
    private lateinit var buttonPreviousMonth: Button
    private lateinit var buttonNextMonth: Button

    private lateinit var textViewTotalExpense: TextView
    private lateinit var textViewTotalIncome: TextView

    private lateinit var piechartView: PieChartView
    private lateinit var layoutCategoryBreakdown: LinearLayout
    private lateinit var layoutNeedWant: LinearLayout
    private lateinit var textViewNeedAmount: TextView
    private lateinit var textViewWantAmount: TextView
    private lateinit var progressNeed: View
    private lateinit var progressWant: View

    private lateinit var textViewEmpty: TextView
    private lateinit var layoutReportContent: LinearLayout

    private var loggedInUsername: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report)

        loggedInUsername = intent.getStringExtra(NavHelper.EXTRA_USERNAME) ?: ""

        textViewMonth        = findViewById(R.id.textViewMonth)
        buttonPreviousMonth  = getButtonView(R.id.buttonPreviousMonth)
        buttonNextMonth      = getButtonView(R.id.buttonNextMonth)
        textViewTotalExpense = findViewById(R.id.textViewTotalExpense)
        textViewTotalIncome  = findViewById(R.id.textViewTotalIncome)
        piechartView         = findViewById(R.id.piechartView)
        layoutCategoryBreakdown = findViewById(R.id.layoutCategoryBreakdown)
        textViewNeedAmount   = findViewById(R.id.textViewNeedAmount)
        textViewWantAmount   = findViewById(R.id.textViewWantAmount)
        progressNeed         = findViewById(R.id.progressNeed)
        progressWant         = findViewById(R.id.progressWant)
        textViewEmpty        = findViewById(R.id.textViewEmpty)
        layoutReportContent  = findViewById(R.id.layoutReportContent)

        buttonPreviousMonth.setOnClickListener { presenter.onPreviousMonthClicked() }
        buttonNextMonth.setOnClickListener     { presenter.onNextMonthClicked() }

        //BOTTOM NAV BAR====================================================================
        getButtonView(R.id.buttonNavDashboard).setOnClickListener   { NavHelper.goToDashboard(this, loggedInUsername) }
        getButtonView(R.id.buttonNavTransaction).setOnClickListener { NavHelper.goToTransactions(this, loggedInUsername) }
        getButtonView(R.id.buttonNavReport).setOnClickListener      { /* already here */ }
        getButtonView(R.id.buttonNavProfile).setOnClickListener     { NavHelper.goToProfile(this, loggedInUsername) }
        getButtonView(R.id.buttonNavSettings).setOnClickListener    { NavHelper.goToSettings(this, loggedInUsername) }

        presenter = ReportPresenter(this, ReportModel(), applicationContext)
        presenter.onViewReady()
    }

    override fun onResume() {
        super.onResume()
        presenter.onViewReady()
    }

    //CONTRACT

    override fun getLoggedInUsername(): String = loggedInUsername

    override fun showMonthLabel(label: String) {
        textViewMonth.text = label
    }

    override fun showTotalExpense(amount: Double) {
        textViewTotalExpense.text = "₱%.2f".format(amount)
    }

    override fun showTotalIncome(amount: Double) {
        textViewTotalIncome.text = "₱%.2f".format(amount)
    }

    override fun showEmptyState(show: Boolean) {
        textViewEmpty.visibility       = if (show) View.VISIBLE else View.GONE
        layoutReportContent.visibility = if (show) View.GONE    else View.VISIBLE
    }

    override fun showCategoryBreakdown(items: List<CategoryBreakdownItem>) {
        piechartView.setData(items) //Update pie chart
        layoutCategoryBreakdown.removeAllViews() // Rebuild category rows dynamically

        val colors = listOf(
            "#1B4D3E", "#EA580C", "#1E3A8A", "#7C3AED",
            "#DC2626", "#D97706", "#059669", "#DB2777"
        )

        items.forEachIndexed { index, item ->
            val color = colors[index % colors.size]

            //Row: color dot + category name + amount + percentage
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 8, 0, 8)
            }

            //Color dot
            val dot = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(12.dpToPx(), 12.dpToPx()).also {
                    it.topMargin = 4.dpToPx()
                    it.marginEnd = 10.dpToPx()
                }
                setBackgroundColor(Color.parseColor(color))
            }

            //Category name
            val nameText = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                text      = item.category
                textSize  = 14f
                setTextColor(Color.parseColor("#374151"))
            }

            //Percentage
            val pctText = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).also { it.marginEnd = 12.dpToPx() }
                text      = "%.0f%%".format(item.percentage)
                textSize  = 12f
                setTextColor(Color.parseColor("#6B7280"))
            }

            //Amount
            val amountText = TextView(this).apply {
                text      = "₱%.2f".format(item.amount)
                textSize  = 14f
                setTextColor(Color.parseColor("#111827"))
            }

            row.addView(dot)
            row.addView(nameText)
            row.addView(pctText)
            row.addView(amountText)
            layoutCategoryBreakdown.addView(row)
        }
    }

    override fun showTagBreakdown(needAmount: Double, wantAmount: Double) {
        textViewNeedAmount.text = "₱%.2f".format(needAmount)
        textViewWantAmount.text = "₱%.2f".format(wantAmount)

        val total = needAmount + wantAmount
        val needWeight  = if (total > 0) (needAmount / total).toFloat() else 0.5f
        val wantWeight  = if (total > 0) (wantAmount / total).toFloat() else 0.5f

        (progressNeed.layoutParams as LinearLayout.LayoutParams).weight  = needWeight
        (progressWant.layoutParams as LinearLayout.LayoutParams).weight  = wantWeight
        progressNeed.requestLayout()
        progressWant.requestLayout()
    }

    override fun showMessage(message: String) = toast(message)

    private fun Int.dpToPx(): Int = (this * resources.displayMetrics.density).toInt()
}


//For the cool pie chart in the reports tab!
// ── Inline custom View: PieChartView ─────────────────────────────────────────
// Kept here because it is purely a rendering detail of the Report screen.
// No Android dependencies beyond View/Canvas/Paint — fully testable.

class PieChartView(context: android.content.Context, attrs: android.util.AttributeSet? = null)
    : View(context, attrs) {

    private val colors = listOf(
        "#1B4D3E", "#EA580C", "#1E3A8A", "#7C3AED",
        "#DC2626", "#D97706", "#059669", "#DB2777"
    )

    private val paint     = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style       = Paint.Style.STROKE
        strokeWidth = 2f
        color       = Color.WHITE
    }
    private val oval      = RectF()
    private var items: List<CategoryBreakdownItem> = emptyList()

    fun setData(items: List<CategoryBreakdownItem>) {
        this.items = items
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (items.isEmpty()) return

        val cx     = width / 2f
        val cy     = height / 2f
        val radius = minOf(cx, cy) * 0.85f
        oval.set(cx - radius, cy - radius, cx + radius, cy + radius)

        var startAngle = -90f
        items.forEachIndexed { index, item ->
            val sweep = item.percentage * 3.6f   // % → degrees
            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor(colors[index % colors.size])
            canvas.drawArc(oval, startAngle, sweep, true, paint)
            canvas.drawArc(oval, startAngle, sweep, true, strokePaint)
            startAngle += sweep
        }

        // White center hole → donut effect
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        val holeRadius = radius * 0.52f
        canvas.drawCircle(cx, cy, holeRadius, paint)
    }
}