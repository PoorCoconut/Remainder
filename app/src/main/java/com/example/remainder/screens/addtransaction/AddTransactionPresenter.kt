package com.example.remainder.screens.addtransaction

import android.content.Context

class AddTransactionPresenter(
    private val view: AddTransactionContract.View,
    private val model: AddTransactionModel,
    private val context: Context
) : AddTransactionContract.Presenter {

    private var selectedType: String     = "Expense"
    private var selectedAccount: String  = "Cash"
    private var selectedCategory: String = ""
    private var expression: String       = "0"

    //Default is off (so it is a need)
    private var isWant: Boolean = false

    private var isEditMode: Boolean           = false
    private var editingTransactionId: String? = null
    private var originalTimestamp: Long       = 0L
    private var originalType: String          = ""
    private var originalAccount: String       = ""
    private var originalAmount: Double        = 0.0

    override fun onViewReady(transactionId: String?) {
        val accounts = model.getAccountNames(context, view.getLoggedInUsername())
        selectedAccount = if (accounts.contains("Cash")) "Cash" else accounts.firstOrNull() ?: ""

        if (transactionId != null) {
            val tx = model.loadTransaction(context, transactionId)
            if (tx != null) {
                isEditMode           = true
                editingTransactionId = tx.id
                originalTimestamp    = tx.timestamp
                originalType         = tx.type
                originalAccount      = tx.account
                originalAmount       = tx.amount
                selectedType         = tx.type
                selectedAccount      = tx.account
                selectedCategory     = tx.category
                expression           = "%.2f".format(tx.amount)
                isWant               = tx.tag.equals("Want", ignoreCase = true)

                view.setScreenTitle("Edit Transaction")
                view.setAmountDisplay(expression)
                view.setNotesField(tx.notes)
            }
        } else {
            //Default category is expense
            selectedCategory = model.getCategories(context, view.getLoggedInUsername(), selectedType)
                .firstOrNull() ?: ""
            view.setScreenTitle("Add Transaction")
            view.setAmountDisplay("0")
            view.setNotesField("")
            isWant = false
        }

        view.highlightType(selectedType)
        view.setAccountButtonLabel(selectedAccount)
        view.setCategoryButtonLabel(
            if (selectedCategory.isEmpty()) "Category" else selectedCategory
        )
        applyTypeUI(selectedType)
    }

    override fun onTypeSelected(type: String) {
        //When switching type, reset category to first available in that type's list
        val newCategories = model.getCategories(context, view.getLoggedInUsername(), type)
        selectedCategory = newCategories.firstOrNull() ?: ""
        view.setCategoryButtonLabel(
            if (selectedCategory.isEmpty()) "Category" else selectedCategory
        )

        selectedType = type
        view.highlightType(type)
        applyTypeUI(type)
    }

    override fun onAccountPickerRequested() {
        view.showAccountPicker(model.getAccountNames(context, view.getLoggedInUsername()))
    }

    override fun onAccountSelected(account: String) {
        selectedAccount = account
        view.setAccountButtonLabel(account)
    }

    override fun onCategoryPickerRequested() {
        view.showCategoryPicker(
            model.getCategories(context, view.getLoggedInUsername(), selectedType)
        )
    }

    override fun onCategorySelected(category: String) {
        selectedCategory = category
        view.setCategoryButtonLabel(category)
    }

    override fun onWantToggleClicked() {
        isWant = !isWant
        view.setWantToggle(isWant)
    }

    override fun onDigitPressed(digit: String) {
        expression = if (expression == "0") digit else expression + digit
        view.setAmountDisplay(expression)
    }

    override fun onDotPressed() {
        val lastOpIndex    = expression.indexOfLast { it in listOf('+', '-', 'x', '÷') }
        val currentSegment = if (lastOpIndex >= 0) expression.substring(lastOpIndex + 1) else expression
        if (!currentSegment.contains('.')) {
            expression += "."
            view.setAmountDisplay(expression)
        }
    }

    override fun onBackspacePressed() {
        expression = if (expression.length <= 1) "0" else expression.dropLast(1)
        view.setAmountDisplay(expression)
    }

    override fun onOperatorPressed(op: String) {
        if (expression.isNotEmpty() && expression.last() !in listOf('+', '-', 'x', '÷')) {
            expression += op
            view.setAmountDisplay(expression)
        }
    }

    override fun onEqualsPressed() {
        val result = model.evaluateExpression(expression)
        if (result != null) {
            expression = if (result == result.toLong().toDouble()) result.toLong().toString()
            else "%.2f".format(result)
            view.setAmountDisplay(expression)
        } else {
            view.showMessage("Invalid expression.")
        }
    }

    override fun onSaveClicked() {
        if (selectedAccount.isEmpty())  { view.showMessage("Please choose an account.");  return }
        if (selectedCategory.isEmpty()) { view.showMessage("Please choose a category."); return }

        val amount = model.evaluateExpression(view.getDisplayedAmount())
        if (amount == null) { view.showMessage("Please enter a valid amount greater than zero."); return }

        val notes    = view.getEnteredNotes().trim()
        val username = view.getLoggedInUsername()
        // Income never gets a tag; Expense/Transfer get "Need" or "Want"
        val tag      = if (selectedType.equals("Income", ignoreCase = true)) "" else if (isWant) "Want" else "Need"

        if (isEditMode && editingTransactionId != null) {
            model.updateTransaction(
                context           = context,
                id                = editingTransactionId!!,
                username          = username,
                oldType           = originalType,
                oldAccount        = originalAccount,
                oldAmount         = originalAmount,
                type              = selectedType,
                account           = selectedAccount,
                category          = selectedCategory,
                tag               = tag,
                amount            = amount,
                notes             = notes,
                originalTimestamp = originalTimestamp
            )
            view.showMessage("Transaction updated!")
        } else {
            model.saveTransaction(
                context  = context,
                username = username,
                type     = selectedType,
                account  = selectedAccount,
                category = selectedCategory,
                tag      = tag,
                amount   = amount,
                notes    = notes
            )
            view.showMessage("Transaction saved!")
        }

        view.closeScreen()
    }

    override fun onCancelClicked() = view.closeScreen()

    //Helpers

     //Hides the Want toggle when type is Income, shows it for Expense/Transfer.
     //Also resets the toggle to OFF whenever Income is selected so stale state
     //doesn't bleed across type switches.

    private fun applyTypeUI(type: String) {
        val isIncome = type.equals("Income", ignoreCase = true)
        if (isIncome) {
            isWant = false
            view.setWantToggle(false)
        }
        view.showWantToggle(!isIncome)
    }
}
