package com.example.remainder.screens.transactions

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.remainder.R
import com.example.remainder.screens.addtransaction.AddTransactionActivity
import com.example.remainder.utils.NavHelper
import com.example.remainder.utils.getButtonView
import com.example.remainder.utils.toast

class TransactionsActivity : Activity(), TransactionsContract.View {

    private lateinit var presenter: TransactionsContract.Presenter
    private lateinit var adapter: TransactionAdapter

    private lateinit var textViewMonth: TextView
    private lateinit var buttonPreviousMonth: Button
    private lateinit var buttonNextMonth: Button
    private lateinit var textViewTotalIncome: TextView
    private lateinit var textViewTotalExpense: TextView
    private lateinit var textViewTotalNet: TextView
    private lateinit var recyclerViewTransactions: RecyclerView
    private lateinit var textViewEmpty: TextView
    private lateinit var buttonAddTransaction: Button

    private var loggedInUsername: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transactions)

        loggedInUsername = intent.getStringExtra(NavHelper.EXTRA_USERNAME) ?: ""

        textViewMonth        = findViewById(R.id.textViewMonth)
        buttonPreviousMonth  = getButtonView(R.id.buttonPreviousMonth)
        buttonNextMonth      = getButtonView(R.id.buttonNextMonth)
        textViewTotalIncome  = findViewById(R.id.textViewTotalIncome)
        textViewTotalExpense = findViewById(R.id.textViewTotalExpense)
        textViewTotalNet     = findViewById(R.id.textViewTotalNet)
        recyclerViewTransactions = findViewById(R.id.recyclerViewTransactions)
        textViewEmpty        = findViewById(R.id.textViewEmpty)
        buttonAddTransaction = getButtonView(R.id.buttonAddTransaction)

        adapter = TransactionAdapter(
            items           = emptyList(),
            onItemClick     = { tx -> presenter.onTransactionClicked(tx.id) },
            onItemLongClick = { tx -> presenter.onTransactionLongClicked(tx.id) }
        )
        recyclerViewTransactions.layoutManager = LinearLayoutManager(this)
        recyclerViewTransactions.adapter       = adapter

        presenter = TransactionsPresenter(this, TransactionsModel(), applicationContext)

        buttonPreviousMonth.setOnClickListener  { presenter.onPreviousMonthClicked() }
        buttonNextMonth.setOnClickListener      { presenter.onNextMonthClicked() }
        buttonAddTransaction.setOnClickListener { presenter.onAddTransactionClicked() }

        //BOTTOM NAV BAR====================================================================
        getButtonView(R.id.buttonNavDashboard).setOnClickListener   { NavHelper.goToDashboard(this, loggedInUsername) }
        getButtonView(R.id.buttonNavTransaction).setOnClickListener { }
        getButtonView(R.id.buttonNavReport).setOnClickListener      { NavHelper.goToReport(this, loggedInUsername) }
        getButtonView(R.id.buttonNavProfile).setOnClickListener     { NavHelper.goToProfile(this, loggedInUsername) }
        getButtonView(R.id.buttonNavSettings).setOnClickListener    { NavHelper.goToSettings(this, loggedInUsername) }

        presenter.onViewReady()
    }

    override fun onResume() {
        super.onResume()
        presenter.onResume()
    }

    //Contract

    override fun getLoggedInUsername(): String = loggedInUsername

    override fun showMonthLabel(label: String) { textViewMonth.text = label }

    override fun showEmptyState(show: Boolean) {
        textViewEmpty.visibility            = if (show) View.VISIBLE else View.GONE
        recyclerViewTransactions.visibility = if (show) View.GONE    else View.VISIBLE
    }

    override fun updateSummary(totalIncome: Double, totalExpense: Double) {
        val net = totalIncome - totalExpense
        textViewTotalIncome.text  = "₱%.2f".format(totalIncome)
        textViewTotalExpense.text = "₱%.2f".format(totalExpense)
        textViewTotalNet.text     = "₱%.2f".format(net)
        textViewTotalNet.setTextColor(
            if (net < 0) Color.parseColor("#DC2626") else Color.parseColor("#16A34A")
        )
    }

    override fun showTransactions(items: List<TransactionListItem>) {
        adapter.submitList(items)
    }

    override fun navigateToAddTransaction() {
        startActivity(
            Intent(this, AddTransactionActivity::class.java)
                .putExtra(NavHelper.EXTRA_USERNAME, loggedInUsername)
        )
    }

    override fun navigateToEditTransaction(transactionId: String) {
        startActivity(
            Intent(this, AddTransactionActivity::class.java)
                .putExtra(NavHelper.EXTRA_USERNAME, loggedInUsername)
                .putExtra(AddTransactionActivity.EXTRA_TRANSACTION_ID, transactionId)
        )
    }

    override fun showMessage(message: String) = toast(message)
}