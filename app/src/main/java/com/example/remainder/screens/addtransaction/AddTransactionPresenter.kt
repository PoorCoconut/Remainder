package com.example.remainder.screens.addtransaction

import android.content.Context

class AddTransactionPresenter(
    private val view: AddTransactionContract.View,
    private val model: AddTransactionModel,
    private val context: Context
) : AddTransactionContract.Presenter {

    private var selectedType: String     = "Expense"
    private var selectedAccount: String  = "Cash"
    private var selectedAccountTo: String = ""      // Transfer only — the destination account
    private var selectedCategory: String = ""
    private var expression: String       = "0"
    private var isWant: Boolean          = false    // default: Need

    private var isEditMode: Boolean           = false
    private var editingTransactionId: String? = null
    private var originalTimestamp: Long       = 0L
    private var originalType: String          = ""
    private var originalAccount: String       = ""
    private var originalAmount: Double        = 0.0

    override fun onViewReady(transactionId: String?) {
        val accounts = model.getAccountNames(context, view.getLoggedInUsername())
        selectedAccount = if (accounts.contains("Cash")) "Cash" else accounts.firstOrNull() ?: ""

        // Default "To" account for Transfer: second account, or same if only one exists
        selectedAccountTo = accounts.firstOrNull { it != selectedAccount } ?: selectedAccount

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

                // For an existing Transfer, restore the "To" account from notes if encoded,
                // otherwise fall back to default second account
                if (tx.type.equals("Transfer", ignoreCase = true)) {
                    selectedAccountTo = parseTransferDestination(tx.notes)
                        ?: accounts.firstOrNull { it != selectedAccount }
                                ?: selectedAccount
                }

                view.setScreenTitle("Edit Transaction")
                view.setAmountDisplay(expression)
                view.setNotesField(
                    if (tx.type.equals("Transfer", ignoreCase = true))
                        stripTransferMetadata(tx.notes)
                    else
                        tx.notes
                )
            }
        } else {
            selectedCategory = model.getCategories(context, view.getLoggedInUsername(), selectedType)
                .firstOrNull() ?: ""
            view.setScreenTitle("Add Transaction")
            view.setAmountDisplay("0")
            view.setNotesField("")
            isWant = false
        }

        view.highlightType(selectedType)
        view.setAccountButtonLabel(selectedAccount)
        view.setAccountToButtonLabel(selectedAccountTo)
        view.setCategoryButtonLabel(
            if (selectedCategory.isEmpty()) "Category" else selectedCategory
        )
        applyTypeUI(selectedType)
    }

    override fun onTypeSelected(type: String) {
        if (!type.equals("Transfer", ignoreCase = true)) {
            // Reset category to first available for this type
            val newCategories = model.getCategories(context, view.getLoggedInUsername(), type)
            selectedCategory = newCategories.firstOrNull() ?: ""
            view.setCategoryButtonLabel(
                if (selectedCategory.isEmpty()) "Category" else selectedCategory
            )
        }

        selectedType = type
        view.highlightType(type)
        applyTypeUI(type)
    }

    // ── From account ──────────────────────────────────────────────────────

    override fun onAccountPickerRequested() {
        view.showAccountPicker(model.getAccountNames(context, view.getLoggedInUsername()))
    }

    override fun onAccountSelected(account: String) {
        selectedAccount = account
        view.setAccountButtonLabel(account)

        // If "From" is now the same as "To", auto-shift "To" to a different account
        if (selectedAccount == selectedAccountTo) {
            val accounts = model.getAccountNames(context, view.getLoggedInUsername())
            selectedAccountTo = accounts.firstOrNull { it != selectedAccount } ?: selectedAccountTo
            view.setAccountToButtonLabel(selectedAccountTo)
        }
    }

    // ── To account (Transfer only) ────────────────────────────────────────

    override fun onAccountToPickerRequested() {
        view.showAccountToPicker(model.getAccountNames(context, view.getLoggedInUsername()))
    }

    override fun onAccountToSelected(account: String) {
        if (account == selectedAccount) {
            view.showMessage("\"From\" and \"To\" accounts can't be the same.")
            return
        }
        selectedAccountTo = account
        view.setAccountToButtonLabel(account)
    }

    // ── Category ──────────────────────────────────────────────────────────

    override fun onCategoryPickerRequested() {
        view.showCategoryPicker(
            model.getCategories(context, view.getLoggedInUsername(), selectedType)
        )
    }

    override fun onCategorySelected(category: String) {
        selectedCategory = category
        view.setCategoryButtonLabel(category)
    }

    // ── Want toggle ───────────────────────────────────────────────────────

    override fun onWantToggleClicked() {
        isWant = !isWant
        view.setWantToggle(isWant)
    }

    // ── Numpad ────────────────────────────────────────────────────────────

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

    // ── Save ──────────────────────────────────────────────────────────────

    override fun onSaveClicked() {
        val isTransfer = selectedType.equals("Transfer", ignoreCase = true)

        if (selectedAccount.isEmpty()) {
            view.showMessage("Please choose an account.")
            return
        }
        if (isTransfer && selectedAccountTo.isEmpty()) {
            view.showMessage("Please choose a destination account.")
            return
        }
        if (isTransfer && selectedAccount == selectedAccountTo) {
            view.showMessage("\"From\" and \"To\" accounts can't be the same.")
            return
        }
        if (!isTransfer && selectedCategory.isEmpty()) {
            view.showMessage("Please choose a category.")
            return
        }

        val amount = model.evaluateExpression(view.getDisplayedAmount())
        if (amount == null) {
            view.showMessage("Please enter a valid amount greater than zero.")
            return
        }

        val rawNotes = view.getEnteredNotes().trim()
        val username = view.getLoggedInUsername()
        val tag      = when {
            isTransfer                                     -> ""
            selectedType.equals("Income", ignoreCase = true) -> ""
            isWant                                         -> "Want"
            else                                           -> "Need"
        }

        if (isTransfer) {
            saveTransfer(username, amount, rawNotes, tag)
        } else if (isEditMode && editingTransactionId != null) {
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
                notes             = rawNotes,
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
                notes    = rawNotes
            )
            view.showMessage("Transaction saved!")
        }

        view.closeScreen()
    }

    override fun onCancelClicked() = view.closeScreen()

    // ── Transfer save ─────────────────────────────────────────────────────

    /**
     * A Transfer is stored as two linked transactions:
     *   1. Expense on the "From" account  (money leaves)
     *   2. Income  on the "To"   account  (money arrives)
     *
     * Both share the same timestamp so they appear together in the list.
     * The destination account is encoded in the notes as a suffix so it can
     * be restored when editing: "[notes] →To: <accountName>"
     */
    private fun saveTransfer(username: String, amount: Double, rawNotes: String, tag: String) {
        val ts            = System.currentTimeMillis()
        val notesWithMeta = buildTransferNotes(rawNotes, selectedAccountTo)

        model.saveTransactionWithTimestamp(
            context   = context,
            username  = username,
            type      = "Expense",
            account   = selectedAccount,
            category  = "Transfer",
            tag       = tag,
            amount    = amount,
            notes     = notesWithMeta,
            timestamp = ts
        )
        model.saveTransactionWithTimestamp(
            context   = context,
            username  = username,
            type      = "Income",
            account   = selectedAccountTo,
            category  = "Transfer",
            tag       = tag,
            amount    = amount,
            notes     = buildTransferNotes(rawNotes, selectedAccount, isIncoming = true),
            timestamp = ts
        )

        view.showMessage("Transferred ₱%.2f from $selectedAccount to $selectedAccountTo".format(amount))
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private fun applyTypeUI(type: String) {
        val isTransfer = type.equals("Transfer", ignoreCase = true)
        val isIncome   = type.equals("Income",   ignoreCase = true)

        if (isIncome || isTransfer) {
            isWant = false
            view.setWantToggle(false)
        }
        // Want toggle: only Expense
        view.showWantToggle(!isIncome && !isTransfer)
        // Transfer layout: swap Category+Want for second Account picker
        view.showTransferLayout(isTransfer)
    }

    /** Encodes destination/source into notes for round-trip restoration. */
    private fun buildTransferNotes(
        rawNotes: String,
        otherAccount: String,
        isIncoming: Boolean = false
    ): String {
        val prefix = if (isIncoming) "→From" else "→To"
        val meta   = "$prefix:$otherAccount"
        return if (rawNotes.isEmpty()) meta else "$rawNotes $meta"
    }

    /** Extracts the destination account name from encoded transfer notes. */
    private fun parseTransferDestination(notes: String): String? {
        val marker = "→To:"
        val idx    = notes.lastIndexOf(marker)
        if (idx == -1) return null
        return notes.substring(idx + marker.length).trim()
    }

    /** Strips the encoded transfer metadata from notes before showing to user. */
    private fun stripTransferMetadata(notes: String): String {
        return notes
            .replace(Regex("\\s*→To:[^\\s]+"), "")
            .replace(Regex("\\s*→From:[^\\s]+"), "")
            .trim()
    }
}