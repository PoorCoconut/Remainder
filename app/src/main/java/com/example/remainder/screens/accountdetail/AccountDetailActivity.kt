package com.example.remainder.screens.accountdetail

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.remainder.R
import com.example.remainder.data.models.Transaction
import com.example.remainder.utils.NavHelper
import com.example.remainder.utils.getButtonView
import com.example.remainder.utils.toast

class AccountDetailActivity : Activity(), AccountDetailContract.View {

    private lateinit var presenter: AccountDetailContract.Presenter

    private lateinit var textViewAccountName: TextView
    private lateinit var textViewBalance: TextView
    private lateinit var editTextBalance: EditText
    private lateinit var buttonSaveBalance: Button
    private lateinit var textViewEmpty: TextView
    private lateinit var recyclerViewTransactions: RecyclerView
    private lateinit var buttonBack: Button

    private lateinit var adapter: AccountTransactionAdapter

    private var loggedInUsername: String = ""
    private var accountName: String      = ""

    companion object {
        const val EXTRA_ACCOUNT_NAME = "extra_account_name"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_account_detail)

        loggedInUsername = intent.getStringExtra(NavHelper.EXTRA_USERNAME) ?: ""
        accountName      = intent.getStringExtra(EXTRA_ACCOUNT_NAME) ?: ""

        textViewAccountName      = findViewById(R.id.textViewAccountName)
        textViewBalance          = findViewById(R.id.textViewBalance)
        editTextBalance          = findViewById(R.id.editTextBalance)
        buttonSaveBalance        = getButtonView(R.id.buttonSaveBalance)
        textViewEmpty            = findViewById(R.id.textViewEmpty)
        recyclerViewTransactions = findViewById(R.id.recyclerViewTransactions)
        buttonBack               = getButtonView(R.id.buttonBack)

        adapter = AccountTransactionAdapter(emptyList()) { tx ->
            presenter.onDeleteTransactionClicked(tx.id)
        }
        recyclerViewTransactions.layoutManager = LinearLayoutManager(this)
        recyclerViewTransactions.adapter       = adapter

        presenter = AccountDetailPresenter(this, AccountDetailModel(), applicationContext)

        buttonSaveBalance.setOnClickListener { presenter.onSaveBalanceClicked() }
        buttonBack.setOnClickListener        { finish() }

        presenter.onViewReady()
    }

    override fun onResume() {
        super.onResume()
        presenter.onViewReady()
    }

    //Contract Stuff

    override fun getLoggedInUsername(): String = loggedInUsername
    override fun getAccountName(): String      = accountName
    override fun getEnteredBalance(): String   = editTextBalance.text.toString()

    override fun showAccountName(name: String) { textViewAccountName.text = name }

    override fun showBalance(balance: Double) {
        textViewBalance.text = "₱%.2f".format(balance)
        textViewBalance.setTextColor(
            if (balance < 0) Color.parseColor("#DC2626") else Color.parseColor("#16A34A")
        )
    }

    override fun showTransactions(transactions: List<Transaction>) {
        // Build the grouped list here using the companion helper
        adapter.submitList(AccountTransactionAdapter.buildGroupedList(transactions))
    }

    override fun showEmptyState(show: Boolean) {
        textViewEmpty.visibility            = if (show) View.VISIBLE else View.GONE
        recyclerViewTransactions.visibility = if (show) View.GONE    else View.VISIBLE
    }

    override fun showMessage(message: String) = toast(message)
    override fun closeScreen()                = finish()
}