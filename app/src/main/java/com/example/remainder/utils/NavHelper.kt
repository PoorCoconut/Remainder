package com.example.remainder.utils

import android.app.Activity
import android.content.Intent
import com.example.remainder.screens.dashboard.DashboardActivity
import com.example.remainder.screens.profile.ProfileActivity
import com.example.remainder.screens.report.ReportActivity
import com.example.remainder.screens.settings.SettingsActivity
import com.example.remainder.screens.transactions.TransactionsActivity

object NavHelper {

    const val EXTRA_USERNAME = "extra_username"

    fun goToTransactions(from: Activity, username: String) {
        from.startActivity(
            Intent(from, TransactionsActivity::class.java)
                .putExtra(EXTRA_USERNAME, username)
        )
    }

    fun goToDashboard(from: Activity, username: String) {
        from.startActivity(
            Intent(from, DashboardActivity::class.java)
                .putExtra(EXTRA_USERNAME, username)
        )
    }

    fun goToReport(from: Activity, username: String) {
        from.startActivity(
            Intent(from, ReportActivity::class.java)
                .putExtra(EXTRA_USERNAME, username)
        )
    }

    fun goToProfile(from: Activity, username: String) {
        from.startActivity(
            Intent(from, ProfileActivity::class.java)
                .putExtra(EXTRA_USERNAME, username)
        )
    }

    fun goToSettings(from: Activity, username: String) {
        from.startActivity(
            Intent(from, SettingsActivity::class.java)
                .putExtra(EXTRA_USERNAME, username)
        )
    }
}