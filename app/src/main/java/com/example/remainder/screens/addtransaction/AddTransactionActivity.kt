package com.example.remainder.screens.addtransaction

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import com.example.remainder.R
import com.example.remainder.utils.NavHelper
import com.example.remainder.utils.getButtonView
import com.example.remainder.utils.toast

class AddTransactionActivity : Activity(), AddTransactionContract.View {

    private lateinit var presenter: AddTransactionPresenter

    private lateinit var buttonCancel: Button
    private lateinit var buttonSave: Button
    private lateinit var textIncome: TextView
    private lateinit var textExpense: TextView
    private lateinit var textTransfer: TextView
    private lateinit var buttonAccount: Button
    private lateinit var buttonCategory: Button
    private lateinit var buttonAccountTo: Button        // Transfer: "To" account
    private lateinit var layoutWantColumn: LinearLayout // Expense only — Want toggle
    private lateinit var layoutTransferRow: LinearLayout // Transfer only — second account slot
    private lateinit var layoutCategoryColumn: LinearLayout // hidden during Transfer
    private lateinit var buttonWantToggle: Button
    private lateinit var editNotes: EditText
    private lateinit var textAmount: TextView
    private lateinit var buttonBackspace: Button
    private lateinit var buttonPlus: Button
    private lateinit var buttonMinus: Button
    private lateinit var buttonMultiply: Button
    private lateinit var buttonDivide: Button
    private lateinit var buttonEqual: Button
    private lateinit var button0: Button
    private lateinit var button1: Button
    private lateinit var button2: Button
    private lateinit var button3: Button
    private lateinit var button4: Button
    private lateinit var button5: Button
    private lateinit var button6: Button
    private lateinit var button7: Button
    private lateinit var button8: Button
    private lateinit var button9: Button
    private lateinit var buttonDot: Button

    private var loggedInUsername: String = ""

    companion object {
        const val EXTRA_TRANSACTION_ID = "extra_transaction_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_transaction)

        loggedInUsername  = intent.getStringExtra(NavHelper.EXTRA_USERNAME) ?: ""
        val transactionId = intent.getStringExtra(EXTRA_TRANSACTION_ID)

        buttonCancel         = getButtonView(R.id.buttonCancel)
        buttonSave           = getButtonView(R.id.buttonSave)
        textIncome           = findViewById(R.id.textIncome)
        textExpense          = findViewById(R.id.textExpense)
        textTransfer         = findViewById(R.id.textTransfer)
        buttonAccount        = getButtonView(R.id.buttonAccount)
        buttonCategory       = getButtonView(R.id.buttonCategory)
        buttonAccountTo      = getButtonView(R.id.buttonAccountTo)
        layoutWantColumn     = findViewById(R.id.layoutWantColumn)
        layoutTransferRow    = findViewById(R.id.layoutTransferRow)
        layoutCategoryColumn = findViewById(R.id.layoutCategoryColumn)
        buttonWantToggle     = getButtonView(R.id.buttonWantToggle)
        editNotes            = findViewById(R.id.editNotes)
        textAmount           = findViewById(R.id.textAmount)
        buttonBackspace      = getButtonView(R.id.buttonBackspace)
        buttonPlus           = getButtonView(R.id.buttonPlus)
        buttonMinus          = getButtonView(R.id.buttonMinus)
        buttonMultiply       = getButtonView(R.id.buttonMultiply)
        buttonDivide         = getButtonView(R.id.buttonDivide)
        buttonEqual          = getButtonView(R.id.buttonEqual)
        button0              = getButtonView(R.id.button0)
        button1              = getButtonView(R.id.button1)
        button2              = getButtonView(R.id.button2)
        button3              = getButtonView(R.id.button3)
        button4              = getButtonView(R.id.button4)
        button5              = getButtonView(R.id.button5)
        button6              = getButtonView(R.id.button6)
        button7              = getButtonView(R.id.button7)
        button8              = getButtonView(R.id.button8)
        button9              = getButtonView(R.id.button9)
        buttonDot            = getButtonView(R.id.buttonDot)

        presenter = AddTransactionPresenter(this, AddTransactionModel(), applicationContext)

        buttonCancel.setOnClickListener  { presenter.onCancelClicked() }
        buttonSave.setOnClickListener    { presenter.onSaveClicked() }

        textIncome.setOnClickListener   { presenter.onTypeSelected("Income") }
        textExpense.setOnClickListener  { presenter.onTypeSelected("Expense") }
        textTransfer.setOnClickListener { presenter.onTypeSelected("Transfer") }

        buttonAccount.setOnClickListener    { presenter.onAccountPickerRequested() }
        buttonCategory.setOnClickListener   { presenter.onCategoryPickerRequested() }
        buttonAccountTo.setOnClickListener  { presenter.onAccountToPickerRequested() }
        buttonWantToggle.setOnClickListener { presenter.onWantToggleClicked() }

        button0.setOnClickListener { presenter.onDigitPressed("0") }
        button1.setOnClickListener { presenter.onDigitPressed("1") }
        button2.setOnClickListener { presenter.onDigitPressed("2") }
        button3.setOnClickListener { presenter.onDigitPressed("3") }
        button4.setOnClickListener { presenter.onDigitPressed("4") }
        button5.setOnClickListener { presenter.onDigitPressed("5") }
        button6.setOnClickListener { presenter.onDigitPressed("6") }
        button7.setOnClickListener { presenter.onDigitPressed("7") }
        button8.setOnClickListener { presenter.onDigitPressed("8") }
        button9.setOnClickListener { presenter.onDigitPressed("9") }
        buttonDot.setOnClickListener       { presenter.onDotPressed() }
        buttonBackspace.setOnClickListener { presenter.onBackspacePressed() }
        buttonPlus.setOnClickListener      { presenter.onOperatorPressed("+") }
        buttonMinus.setOnClickListener     { presenter.onOperatorPressed("-") }
        buttonMultiply.setOnClickListener  { presenter.onOperatorPressed("x") }
        buttonDivide.setOnClickListener    { presenter.onOperatorPressed("÷") }
        buttonEqual.setOnClickListener     { presenter.onEqualsPressed() }

        presenter.onViewReady(transactionId)
    }

    // ── AddTransactionContract.View ───────────────────────────────────────

    override fun getLoggedInUsername(): String = loggedInUsername
    override fun getEnteredNotes(): String     = editNotes.text.toString()
    override fun getDisplayedAmount(): String  = textAmount.text.toString()

    override fun setAmountDisplay(value: String)          { textAmount.text = value }
    override fun setAccountButtonLabel(account: String)   { buttonAccount.text = account }
    override fun setCategoryButtonLabel(category: String) { buttonCategory.text = category }
    override fun setAccountToButtonLabel(account: String) { buttonAccountTo.text = account }
    override fun setNotesField(notes: String)             { editNotes.setText(notes) }

    override fun setScreenTitle(title: String) {
        buttonSave.text = if (title.contains("Edit")) "✓ UPDATE" else "✓ SAVE"
    }

    override fun setWantToggle(isWant: Boolean) {
        if (isWant) {
            buttonWantToggle.backgroundTintList =
                android.content.res.ColorStateList.valueOf(Color.parseColor("#EA580C"))
            buttonWantToggle.text     = "  ●"
            buttonWantToggle.textSize = 12f
            buttonWantToggle.setTextColor(Color.WHITE)
        } else {
            buttonWantToggle.backgroundTintList =
                android.content.res.ColorStateList.valueOf(Color.parseColor("#D1D5DB"))
            buttonWantToggle.text     = "●  "
            buttonWantToggle.textSize = 12f
            buttonWantToggle.setTextColor(Color.WHITE)
        }
    }

    override fun showWantToggle(visible: Boolean) {
        layoutWantColumn.visibility = if (visible) View.VISIBLE else View.GONE
    }

    /**
     * Swaps between the normal [Category][Want] columns and the Transfer
     * [→ AccountTo] row.
     *
     * isTransfer = true  → hide category + want, show "To" account button
     * isTransfer = false → show category (+ want handled separately), hide "To"
     */
    override fun showTransferLayout(isTransfer: Boolean) {
        layoutCategoryColumn.visibility = if (isTransfer) View.GONE    else View.VISIBLE
        layoutTransferRow.visibility    = if (isTransfer) View.VISIBLE  else View.GONE
        // Want is always hidden during Transfer (handled by showWantToggle separately)
        if (isTransfer) layoutWantColumn.visibility = View.GONE
    }

    override fun showMessage(message: String) = toast(message)
    override fun closeScreen()                = finish()

    override fun showAccountPicker(accounts: List<String>) {
        AlertDialog.Builder(this)
            .setTitle("From Account")
            .setItems(accounts.toTypedArray()) { _, i -> presenter.onAccountSelected(accounts[i]) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun showCategoryPicker(categories: List<String>) {
        AlertDialog.Builder(this)
            .setTitle("Choose Category")
            .setItems(categories.toTypedArray()) { _, i -> presenter.onCategorySelected(categories[i]) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun showAccountToPicker(accounts: List<String>) {
        AlertDialog.Builder(this)
            .setTitle("To Account")
            .setItems(accounts.toTypedArray()) { _, i -> presenter.onAccountToSelected(accounts[i]) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun highlightType(type: String) {
        val active   = Color.parseColor("#1B4D3E")
        val inactive = Color.parseColor("#888888")
        textIncome.setTextColor(  if (type == "Income")   active else inactive)
        textExpense.setTextColor( if (type == "Expense")  active else inactive)
        textTransfer.setTextColor(if (type == "Transfer") active else inactive)
        textIncome.setTypeface(null,   if (type == "Income")   Typeface.BOLD else Typeface.NORMAL)
        textExpense.setTypeface(null,  if (type == "Expense")  Typeface.BOLD else Typeface.NORMAL)
        textTransfer.setTypeface(null, if (type == "Transfer") Typeface.BOLD else Typeface.NORMAL)
    }
}