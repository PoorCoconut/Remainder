package com.example.remainder.data.repositories

import android.content.Context
import android.net.Uri
import com.example.remainder.data.models.BackupData
import com.example.remainder.data.models.Transaction
import com.example.remainder.data.models.UserProfile
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

object BackupRepository {

    private val gson = Gson()

    // ── Export ────────────────────────────────────────────────────────────

    /**
     * Serializes the user's full data snapshot to a JSON string and writes
     * it to the Uri provided by the system file picker (ACTION_CREATE_DOCUMENT).
     * Returns true on success, false on any IO error.
     */
    fun exportToUri(
        context: Context,
        uri: Uri,
        username: String
    ): Boolean {
        return try {
            val transactions = TransactionRepository.loadForUser(context, username)
            val profile      = UserProfileRepository.loadProfile(context, username)
            val backup       = BackupData(
                exportedAt   = System.currentTimeMillis(),
                username     = username,
                transactions = transactions,
                profile      = profile
            )
            val json = gson.toJson(backup)
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                OutputStreamWriter(stream).use { writer -> writer.write(json) }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    // ── Import ────────────────────────────────────────────────────────────

    /**
     * Reads a JSON backup file from the Uri provided by the system file picker
     * (ACTION_OPEN_DOCUMENT), validates it, then overwrites the user's current
     * transactions and profile with the imported data.
     * Returns a Result wrapping a success message or an exception.
     */
    fun importFromUri(
        context: Context,
        uri: Uri,
        currentUsername: String
    ): Result<String> {
        return try {
            val json = context.contentResolver.openInputStream(uri)?.use { stream ->
                BufferedReader(InputStreamReader(stream)).readText()
            } ?: return Result.failure(Exception("Could not open file."))

            val backup = gson.fromJson(json, BackupData::class.java)
                ?: return Result.failure(Exception("Invalid backup file."))

            // Safety check — only allow importing your own backup
            if (!backup.username.equals(currentUsername, ignoreCase = true)) {
                return Result.failure(
                    Exception("This backup belongs to '${backup.username}', not '$currentUsername'.")
                )
            }

            // Overwrite current data with imported data
            TransactionRepository.saveTransactions(context, backup.transactions)
            UserProfileRepository.saveProfile(context, backup.profile)

            Result.success("Imported ${backup.transactions.size} transactions successfully.")
        } catch (e: JsonSyntaxException) {
            Result.failure(Exception("File is not a valid Remainder backup."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Reset ─────────────────────────────────────────────────────────────

    /**
     * Wipes all transactions and resets the profile to defaults for this user.
     */
    fun resetUserData(context: Context, username: String) {
        // Delete all transactions belonging to this user, keep other users' data intact
        val remaining = TransactionRepository.loadTransactions(context)
            .filter { !it.username.equals(username, ignoreCase = true) }
        TransactionRepository.saveTransactions(context, remaining)

        // Reset profile (accounts + categories) back to defaults
        UserProfileRepository.resetProfile(context, username)
    }
}