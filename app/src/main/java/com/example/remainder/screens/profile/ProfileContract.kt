package com.example.remainder.screens.profile

import com.example.remainder.data.models.Account

interface ProfileContract {

    interface View {
        fun getLoggedInUsername(): String
        fun getEnteredAccountName(): String
        fun getEnteredCategoryName(): String
        fun getEnteredIncomeCategoryName(): String
        fun showAccounts(accounts: List<Account>)
        fun showCategories(categories: List<String>)
        fun showIncomeCategories(categories: List<String>)
        fun showMessage(message: String)
        fun clearAccountInput()
        fun clearCategoryInput()
        fun clearIncomeCategoryInput()
    }

    interface Presenter {
        fun onViewReady()
        fun onAddAccountClicked()
        fun onRemoveAccountClicked(accountName: String)
        fun onAddCategoryClicked()
        fun onRemoveCategoryClicked(category: String)
        fun onAddIncomeCategoryClicked()
        fun onRemoveIncomeCategoryClicked(category: String)
    }
}
