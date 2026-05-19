package com.example.remainder.data.repositories

import android.content.Context
import com.example.remainder.data.models.User
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object UserRepository {

    private const val PREFS_NAME = "remainder_user_prefs"
    private const val KEY_USERS  = "users"
    private const val KEY_NEXT_ID = "next_id"

    private val gson = Gson()

    // ── Internal helpers ──────────────────────────────────────────────────

    private fun loadUsers(context: Context): MutableList<User> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json  = prefs.getString(KEY_USERS, null) ?: return mutableListOf()
        val type  = object : TypeToken<MutableList<User>>() {}.type
        return gson.fromJson(json, type)
    }

    private fun saveUsers(context: Context, users: List<User>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_USERS, gson.toJson(users)).apply()
    }

    private fun loadNextId(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_NEXT_ID, 1)
    }

    private fun saveNextId(context: Context, id: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_NEXT_ID, id).apply()
    }

    // ── Public API ────────────────────────────────────────────────────────

    // Returns null if username is already taken
    fun register(context: Context, username: String, password: String?): User? {
        val users  = loadUsers(context)
        if (users.any { it.username.equals(username, ignoreCase = true) }) return null

        val nextId  = loadNextId(context)
        val newUser = User(id = nextId, username = username, password = password)
        users.add(newUser)

        saveUsers(context, users)
        saveNextId(context, nextId + 1)
        return newUser
    }

    fun findByUsername(context: Context, username: String): User? {
        return loadUsers(context).firstOrNull {
            it.username.equals(username, ignoreCase = true)
        }
    }

    fun getAllUsers(context: Context): List<User> = loadUsers(context)
}