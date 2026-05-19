package com.example.remainder.data.models

data class UserProfile(
    val username: String,
    val accounts: MutableList<Account> = mutableListOf(
        Account("Cash"),
        Account("Card"),
        Account("Savings")
    ),
    val categories: MutableList<String> = mutableListOf(
        "Food", "Supplies", "Personal"
    ),
    val incomeCategories: MutableList<String> = mutableListOf(
        "Allowance", "Salary", "Freelance"
    )
) {
    /**
     * Called automatically after Gson constructs this object via reflection.
     * Gson does NOT call constructors or use default parameter values — it
     * sets fields directly. Any field absent from the saved JSON stays null.
     *
     * This function heals those nulls back to safe defaults so no caller
     * ever receives a null list regardless of how old the saved data is.
     *
     * We can't use init{} with data classes and Gson safely, so we expose
     * this as a function called from loadProfile() right after fromJson().
     */
    //Oh! I see lmao!

    //This is really just for safe updates. So that when I update the app, it doesn't crash the app because
    //of pesky corrupted data! Tsk tsk...
    fun healNulls(): UserProfile {
        //Accounts — if null (old data had String list), reset to defaults
        if (accounts == null) {
            return UserProfile(username)
        }
        //categories and incomeCategories may be null on old saves
        val safeCategories = categories ?: mutableListOf("Food", "Supplies", "Personal")
        val safeIncome     = incomeCategories ?: mutableListOf("Allowance", "Salary", "Freelance")

        return copy(
            categories       = safeCategories,
            incomeCategories = safeIncome
        )
    }
}