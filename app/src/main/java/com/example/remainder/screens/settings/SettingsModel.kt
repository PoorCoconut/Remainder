package com.example.remainder.screens.settings

import android.content.Context
import android.net.Uri
import com.example.remainder.data.repositories.BackupRepository

class SettingsModel {

    fun exportBackup(context: Context, uri: Uri, username: String): Boolean {
        return BackupRepository.exportToUri(context, uri, username)
    }

    fun importBackup(context: Context, uri: Uri, username: String): Result<String> {
        return BackupRepository.importFromUri(context, uri, username)
    }

    fun resetData(context: Context, username: String) {
        BackupRepository.resetUserData(context, username)
    }
}