package com.example.remainder.screens.profile

import android.content.Context
import com.example.remainder.data.models.Account
import com.example.remainder.data.repositories.UserProfileRepository

class ProfileModel {

    fun getAccounts(context: Context, username: String): List<Account> {
        return UserProfileRepository.loadProfile(context, username).accounts.toList()
    }

    fun getCategories(context: Context, username: String): List<String> {
        return UserProfileRepository.loadProfile(context, username).categories.toList()
    }

    fun getIncomeCategories(context: Context, username: String): List<String> {
        return UserProfileRepository.loadProfile(context, username).incomeCategories.toList()
    }

    fun addAccount(context: Context, username: String, name: String): Boolean {
        if (name.isBlank()) return false
        return UserProfileRepository.addAccount(context, username, name.trim())
    }

    fun removeAccount(context: Context, username: String, name: String) {
        UserProfileRepository.removeAccount(context, username, name)
    }

    fun addCategory(context: Context, username: String, name: String): Boolean {
        if (name.isBlank()) return false
        return UserProfileRepository.addCategory(context, username, name.trim())
    }

    fun removeCategory(context: Context, username: String, name: String) {
        UserProfileRepository.removeCategory(context, username, name)
    }

    fun addIncomeCategory(context: Context, username: String, name: String): Boolean {
        if (name.isBlank()) return false
        return UserProfileRepository.addIncomeCategory(context, username, name.trim())
    }

    fun removeIncomeCategory(context: Context, username: String, name: String) {
        UserProfileRepository.removeIncomeCategory(context, username, name)
    }
}
