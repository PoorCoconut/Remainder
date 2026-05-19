package com.example.remainder.screens.profile

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.remainder.R
import com.example.remainder.data.models.Account
import com.example.remainder.screens.login.LoginActivity
import com.example.remainder.utils.NavHelper
import com.example.remainder.utils.getButtonView
import com.example.remainder.utils.toast

class ProfileActivity : Activity(), ProfileContract.View {

    private lateinit var presenter: ProfileContract.Presenter

    // Header
    private lateinit var textViewAvatarInitial: TextView
    private lateinit var textViewUsername: TextView
    private lateinit var buttonLogOut: Button

    // Accounts
    private lateinit var recyclerViewAccounts: RecyclerView
    private lateinit var editTextAccountName: EditText
    private lateinit var buttonAddAccount: Button
    private lateinit var accountAdapter: AccountAdapter

    // Expense categories
    private lateinit var recyclerViewCategories: RecyclerView
    private lateinit var editTextCategoryName: EditText
    private lateinit var buttonAddCategory: Button
    private lateinit var categoryAdapter: ChipAdapter

    // Income categories
    private lateinit var recyclerViewIncomeCategories: RecyclerView
    private lateinit var editTextIncomeCategoryName: EditText
    private lateinit var buttonAddIncomeCategory: Button
    private lateinit var incomeCategoryAdapter: ChipAdapter

    private var loggedInUsername: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        loggedInUsername = intent.getStringExtra(NavHelper.EXTRA_USERNAME) ?: ""

        //HEADER====================================================================
        textViewAvatarInitial = findViewById(R.id.textViewAvatarInitial)
        textViewUsername      = findViewById(R.id.textViewUsername)
        buttonLogOut          = getButtonView(R.id.buttonLogOut)

        // Show first letter of username as the avatar initial, uppercase
        textViewAvatarInitial.text = loggedInUsername.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
        textViewUsername.text      = loggedInUsername

        // Log out: clear the entire back stack so Back can't return to a logged-in screen
        buttonLogOut.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        //ACCOUNTS====================================================================
        recyclerViewAccounts = findViewById(R.id.recyclerViewAccounts)
        editTextAccountName  = findViewById(R.id.editTextAccountName)
        buttonAddAccount     = getButtonView(R.id.buttonAddAccount)

        accountAdapter = AccountAdapter(
            items    = emptyList(),
            username = loggedInUsername,
            onRemove = { account -> presenter.onRemoveAccountClicked(account.name) }
        )
        recyclerViewAccounts.layoutManager = LinearLayoutManager(this)
        recyclerViewAccounts.adapter       = accountAdapter
        buttonAddAccount.setOnClickListener { presenter.onAddAccountClicked() }

        //EXPENSE CATEGORIES====================================================================
        recyclerViewCategories = findViewById(R.id.recyclerViewCategories)
        editTextCategoryName   = findViewById(R.id.editTextCategoryName)
        buttonAddCategory      = getButtonView(R.id.buttonAddCategory)

        categoryAdapter = ChipAdapter(emptyList()) { category ->
            presenter.onRemoveCategoryClicked(category)
        }
        recyclerViewCategories.layoutManager = LinearLayoutManager(this)
        recyclerViewCategories.adapter       = categoryAdapter
        buttonAddCategory.setOnClickListener { presenter.onAddCategoryClicked() }

        //INCOME CATEGORIES====================================================================
        recyclerViewIncomeCategories = findViewById(R.id.recyclerViewIncomeCategories)
        editTextIncomeCategoryName   = findViewById(R.id.editTextIncomeCategoryName)
        buttonAddIncomeCategory      = getButtonView(R.id.buttonAddIncomeCategory)

        incomeCategoryAdapter = ChipAdapter(emptyList()) { category ->
            presenter.onRemoveIncomeCategoryClicked(category)
        }
        recyclerViewIncomeCategories.layoutManager = LinearLayoutManager(this)
        recyclerViewIncomeCategories.adapter       = incomeCategoryAdapter
        buttonAddIncomeCategory.setOnClickListener { presenter.onAddIncomeCategoryClicked() }

        //BOTTOM NAV BAR====================================================================
        getButtonView(R.id.buttonNavDashboard).setOnClickListener   { NavHelper.goToDashboard(this, loggedInUsername) }
        getButtonView(R.id.buttonNavTransaction).setOnClickListener { NavHelper.goToTransactions(this, loggedInUsername) }
        getButtonView(R.id.buttonNavReport).setOnClickListener      { NavHelper.goToReport(this, loggedInUsername) }
        getButtonView(R.id.buttonNavProfile).setOnClickListener     {}
        getButtonView(R.id.buttonNavSettings).setOnClickListener    { NavHelper.goToSettings(this, loggedInUsername) }

        presenter = ProfilePresenter(this, ProfileModel(), applicationContext)
        presenter.onViewReady()
    }

    override fun onResume() {
        super.onResume()
        presenter.onViewReady()
    }

    //Contract

    override fun getLoggedInUsername(): String          = loggedInUsername
    override fun getEnteredAccountName(): String        = editTextAccountName.text.toString()
    override fun getEnteredCategoryName(): String       = editTextCategoryName.text.toString()
    override fun getEnteredIncomeCategoryName(): String = editTextIncomeCategoryName.text.toString()

    override fun showAccounts(accounts: List<Account>)          { accountAdapter.submitList(accounts) }
    override fun showCategories(categories: List<String>)       { categoryAdapter.submitList(categories) }
    override fun showIncomeCategories(categories: List<String>) { incomeCategoryAdapter.submitList(categories) }

    override fun showMessage(message: String) = toast(message)
    override fun clearAccountInput()          { editTextAccountName.text.clear() }
    override fun clearCategoryInput()         { editTextCategoryName.text.clear() }
    override fun clearIncomeCategoryInput()   { editTextIncomeCategoryName.text.clear() }
}
