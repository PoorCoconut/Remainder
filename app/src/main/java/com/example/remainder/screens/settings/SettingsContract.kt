package com.example.remainder.screens.settings

interface SettingsContract {

    interface View {
        fun getLoggedInUsername(): String
        fun showMessage(message: String)
        fun launchExportFilePicker(suggestedFileName: String)   // ACTION_CREATE_DOCUMENT
        fun launchImportFilePicker()                            // ACTION_OPEN_DOCUMENT
        fun showResetConfirmation()                             // AlertDialog confirmation
        fun onResetComplete()                                   // UI feedback after reset
    }

    interface Presenter {
        fun onExportClicked()
        fun onImportClicked()
        fun onResetClicked()
        fun onResetConfirmed()
        fun onExportUriReady(uriString: String)    // called after file picker returns
        fun onImportUriReady(uriString: String)    // called after file picker returns
    }
}