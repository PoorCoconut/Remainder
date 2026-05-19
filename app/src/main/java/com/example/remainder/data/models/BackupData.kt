package com.example.remainder.data.models

/**
 * Full snapshot of a single user's data.
 * This is what gets serialized to JSON when exporting,
 * and deserialized when importing.
 */
data class BackupData(
    val version: Int = 1,               //schema version — for forward compatibility
    val exportedAt: Long,               //timestamp of when the export was made
    val username: String,
    val transactions: List<Transaction>,
    val profile: UserProfile
)