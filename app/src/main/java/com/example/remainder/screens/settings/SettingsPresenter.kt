package com.example.remainder.screens.settings

import android.content.Context
import android.net.Uri

class SettingsPresenter(
    private val view: SettingsContract.View,
    private val model: SettingsModel,
    private val context: Context
) : SettingsContract.Presenter {

    override fun onExportClicked() {
        val username  = view.getLoggedInUsername()
        val timestamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.getDefault())
            .format(java.util.Date())
        view.launchExportFilePicker("remainder_backup_${username}_$timestamp.json")
    }

    override fun onImportClicked() {
        view.launchImportFilePicker()
    }

    override fun onResetClicked() {
        //Ask for confirmation before destroying data
        view.showResetConfirmation()
    }

    override fun onResetConfirmed() {
        model.resetData(context, view.getLoggedInUsername())
        view.showMessage("All data has been reset.")
        view.onResetComplete()
    }

    override fun onExportUriReady(uriString: String) {
        val uri      = Uri.parse(uriString)
        val username = view.getLoggedInUsername()
        val success  = model.exportBackup(context, uri, username)
        if (success) {
            view.showMessage("Backup exported successfully.")
        } else {
            view.showMessage("Export failed. Please try again.")
        }
    }

    override fun onImportUriReady(uriString: String) {
        val uri      = Uri.parse(uriString)
        val username = view.getLoggedInUsername()
        val result   = model.importBackup(context, uri, username)
        result.fold(
            onSuccess = { message -> view.showMessage(message) },
            onFailure = { error   -> view.showMessage("Import failed: ${error.message}") }
        )
    }
}