package com.example.remainder.screens.addtransaction

interface AddTransactionContract {

    interface View {
        fun getLoggedInUsername(): String
        fun getEnteredNotes(): String
        fun getDisplayedAmount(): String

        fun showMessage(message: String)
        fun setAmountDisplay(value: String)
        fun setNotesField(notes: String)
        fun highlightType(type: String)
        fun setAccountButtonLabel(account: String)
        fun setCategoryButtonLabel(category: String)
        fun setAccountToButtonLabel(account: String)   // Transfer: "To" account label
        fun setScreenTitle(title: String)
        fun closeScreen()

        // Want toggle — visible only when type is Expense
        fun setWantToggle(isWant: Boolean)
        fun showWantToggle(visible: Boolean)

        // Transfer layout — swaps Category + Want column for a second Account picker
        fun showTransferLayout(isTransfer: Boolean)

        fun showAccountPicker(accounts: List<String>)
        fun showCategoryPicker(categories: List<String>)
        fun showAccountToPicker(accounts: List<String>)  // Transfer: "To" picker
    }

    interface Presenter {
        fun onViewReady(transactionId: String?)
        fun onTypeSelected(type: String)
        fun onAccountPickerRequested()
        fun onAccountSelected(account: String)
        fun onCategoryPickerRequested()
        fun onCategorySelected(category: String)
        fun onAccountToPickerRequested()               // Transfer: pick "To" account
        fun onAccountToSelected(account: String)       // Transfer: "To" confirmed
        fun onWantToggleClicked()
        fun onDigitPressed(digit: String)
        fun onDotPressed()
        fun onBackspacePressed()
        fun onOperatorPressed(op: String)
        fun onEqualsPressed()
        fun onSaveClicked()
        fun onCancelClicked()
    }
}