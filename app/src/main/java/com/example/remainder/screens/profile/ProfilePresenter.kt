package com.example.remainder.screens.profile

import android.content.Context

class ProfilePresenter(
    private val view: ProfileContract.View,
    private val model: ProfileModel,
    private val context: Context
) : ProfileContract.Presenter {

    override fun onViewReady() = refresh()

    override fun onAddAccountClicked() {
        val name = view.getEnteredAccountName().trim()
        if (name.isEmpty()) { view.showMessage("Account name cannot be empty."); return }
        val added = model.addAccount(context, view.getLoggedInUsername(), name)
        if (added) { view.clearAccountInput(); refresh() }
        else view.showMessage("'$name' already exists.")
    }

    override fun onRemoveAccountClicked(accountName: String) {
        val accounts = model.getAccounts(context, view.getLoggedInUsername())
        if (accounts.size <= 1) { view.showMessage("You must keep at least one account."); return }
        model.removeAccount(context, view.getLoggedInUsername(), accountName)
        refresh()
    }

    override fun onAddCategoryClicked() {
        val name = view.getEnteredCategoryName().trim()
        if (name.isEmpty()) { view.showMessage("Category name cannot be empty."); return }
        val added = model.addCategory(context, view.getLoggedInUsername(), name)
        if (added) { view.clearCategoryInput(); refresh() }
        else view.showMessage("'$name' already exists.")
    }

    override fun onRemoveCategoryClicked(category: String) {
        val categories = model.getCategories(context, view.getLoggedInUsername())
        if (categories.size <= 1) { view.showMessage("You must keep at least one expense category."); return }
        model.removeCategory(context, view.getLoggedInUsername(), category)
        refresh()
    }

    override fun onAddIncomeCategoryClicked() {
        val name = view.getEnteredIncomeCategoryName().trim()
        if (name.isEmpty()) { view.showMessage("Category name cannot be empty."); return }
        val added = model.addIncomeCategory(context, view.getLoggedInUsername(), name)
        if (added) { view.clearIncomeCategoryInput(); refresh() }
        else view.showMessage("'$name' already exists.")
    }

    override fun onRemoveIncomeCategoryClicked(category: String) {
        val categories = model.getIncomeCategories(context, view.getLoggedInUsername())
        if (categories.size <= 1) { view.showMessage("You must keep at least one income category."); return }
        model.removeIncomeCategory(context, view.getLoggedInUsername(), category)
        refresh()
    }

    private fun refresh() {
        val username = view.getLoggedInUsername()
        view.showAccounts(model.getAccounts(context, username))
        view.showCategories(model.getCategories(context, username))
        view.showIncomeCategories(model.getIncomeCategories(context, username))
    }
}
