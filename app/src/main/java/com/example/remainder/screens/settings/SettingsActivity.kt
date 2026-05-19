package com.example.remainder.screens.settings

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import com.example.remainder.R
import com.example.remainder.utils.NavHelper
import com.example.remainder.utils.getButtonView
import com.example.remainder.utils.toast

class SettingsActivity : Activity(), SettingsContract.View {

    private lateinit var presenter: SettingsContract.Presenter

    private lateinit var buttonExport: Button
    private lateinit var buttonImport: Button
    private lateinit var buttonReset: Button

    private var loggedInUsername: String = ""

    companion object {
        private const val REQUEST_EXPORT = 1001
        private const val REQUEST_IMPORT = 1002
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        loggedInUsername = intent.getStringExtra(NavHelper.EXTRA_USERNAME) ?: ""

        buttonExport = getButtonView(R.id.buttonExportBackup)
        buttonImport = getButtonView(R.id.buttonImportBackup)
        buttonReset  = getButtonView(R.id.buttonResetData)

        presenter = SettingsPresenter(this, SettingsModel(), applicationContext)

        buttonExport.setOnClickListener { presenter.onExportClicked() }
        buttonImport.setOnClickListener { presenter.onImportClicked() }
        buttonReset.setOnClickListener  { presenter.onResetClicked() }

        //BOTTOM NAV BAR====================================================================
        getButtonView(R.id.buttonNavDashboard).setOnClickListener   { NavHelper.goToDashboard(this, loggedInUsername) }
        getButtonView(R.id.buttonNavTransaction).setOnClickListener { NavHelper.goToTransactions(this, loggedInUsername) }
        getButtonView(R.id.buttonNavReport).setOnClickListener      { NavHelper.goToReport(this, loggedInUsername) }
        getButtonView(R.id.buttonNavProfile).setOnClickListener     { NavHelper.goToProfile(this, loggedInUsername) }
        getButtonView(R.id.buttonNavSettings).setOnClickListener    { /* already here */ }
    }

    //Contract

    override fun getLoggedInUsername(): String = loggedInUsername

    override fun showMessage(message: String) = toast(message)

    override fun launchExportFilePicker(suggestedFileName: String) {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type     = "application/json"
            putExtra(Intent.EXTRA_TITLE, suggestedFileName)
        }
        startActivityForResult(intent, REQUEST_EXPORT)
    }

    override fun launchImportFilePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/json"
        }
        startActivityForResult(intent, REQUEST_IMPORT)
    }

    override fun showResetConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Reset All Data")
            .setMessage("This will permanently delete all your transactions and reset your accounts and categories to defaults! This action CAN NOT be undone.\n\nAre you REALLY sure?")
            .setPositiveButton("RESET") { _, _ -> presenter.onResetConfirmed() }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    override fun onResetComplete() {
    }

    //File Picker Results

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val uri: Uri = data?.data ?: return

        when (requestCode) {
            REQUEST_EXPORT -> presenter.onExportUriReady(uri.toString())
            REQUEST_IMPORT -> presenter.onImportUriReady(uri.toString())
        }
    }
}