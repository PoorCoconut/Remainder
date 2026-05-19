package com.example.remainder.data.repositories

import android.content.Context
import com.example.remainder.data.models.Account
import com.example.remainder.data.models.UserProfile
import com.google.gson.Gson

object UserProfileRepository {

    private const val PREFS_NAME = "remainder_profile_prefs"
    private val gson = Gson()

    // ── Core ──────────────────────────────────────────────────────────────

    fun loadProfile(context: Context, username: String): UserProfile {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json  = prefs.getString(profileKey(username), null)
            ?: return UserProfile(username)

        // healNulls() fixes any fields that were null because the saved JSON
        // predates a new field being added (e.g. incomeCategories added later).
        return gson.fromJson(json, UserProfile::class.java).healNulls()
    }

    fun saveProfile(context: Context, profile: UserProfile) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(profileKey(profile.username), gson.toJson(profile)).apply()
    }

    // ── Accounts ──────────────────────────────────────────────────────────

    fun addAccount(context: Context, username: String, accountName: String): Boolean {
        val profile = loadProfile(context, username)
        if (profile.accounts.any { it.name.equals(accountName, ignoreCase = true) }) return false
        profile.accounts.add(Account(accountName))
        saveProfile(context, profile)
        return true
    }

    fun removeAccount(context: Context, username: String, accountName: String) {
        val profile = loadProfile(context, username)
        if (profile.accounts.size <= 1) return
        profile.accounts.removeIf { it.name.equals(accountName, ignoreCase = true) }
        saveProfile(context, profile)
    }

    fun setAccountBalance(context: Context, username: String, accountName: String, newBalance: Double) {
        val profile = loadProfile(context, username)
        val index   = profile.accounts.indexOfFirst { it.name.equals(accountName, ignoreCase = true) }
        if (index == -1) return
        profile.accounts[index] = profile.accounts[index].copy(balance = newBalance)
        saveProfile(context, profile)
    }

    fun adjustAccountBalance(context: Context, username: String, accountName: String, delta: Double) {
        val profile = loadProfile(context, username)
        val index   = profile.accounts.indexOfFirst { it.name.equals(accountName, ignoreCase = true) }
        if (index == -1) return
        val current = profile.accounts[index].balance
        profile.accounts[index] = profile.accounts[index].copy(balance = current + delta)
        saveProfile(context, profile)
    }

    fun getAccountBalance(context: Context, username: String, accountName: String): Double {
        return loadProfile(context, username)
            .accounts
            .firstOrNull { it.name.equals(accountName, ignoreCase = true) }
            ?.balance ?: 0.0
    }

    // ── Expense Categories ────────────────────────────────────────────────

    fun addCategory(context: Context, username: String, category: String): Boolean {
        val profile = loadProfile(context, username)
        if (profile.categories.any { it.equals(category, ignoreCase = true) }) return false
        profile.categories.add(category.trim())
        saveProfile(context, profile)
        return true
    }

    fun removeCategory(context: Context, username: String, category: String) {
        val profile = loadProfile(context, username)
        if (profile.categories.size <= 1) return
        profile.categories.removeIf { it.equals(category, ignoreCase = true) }
        saveProfile(context, profile)
    }

    // ── Income Categories ─────────────────────────────────────────────────

    fun addIncomeCategory(context: Context, username: String, category: String): Boolean {
        val profile = loadProfile(context, username)
        if (profile.incomeCategories.any { it.equals(category, ignoreCase = true) }) return false
        profile.incomeCategories.add(category.trim())
        saveProfile(context, profile)
        return true
    }

    fun removeIncomeCategory(context: Context, username: String, category: String) {
        val profile = loadProfile(context, username)
        if (profile.incomeCategories.size <= 1) return
        profile.incomeCategories.removeIf { it.equals(category, ignoreCase = true) }
        saveProfile(context, profile)
    }

    // ── Reset ─────────────────────────────────────────────────────────────

    fun resetProfile(context: Context, username: String) {
        saveProfile(context, UserProfile(username))
    }

    private fun profileKey(username: String) = "profile_$username"
}