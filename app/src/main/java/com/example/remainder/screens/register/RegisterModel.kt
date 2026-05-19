package com.example.remainder.screens.register

import android.content.Context
import com.example.remainder.data.models.User
import com.example.remainder.data.repositories.UserRepository

class RegisterModel(private val context: Context) {

    fun registerUser(username: String, password: String?): User? {
        return UserRepository.register(context, username, password)
    }

    fun isUsernameTaken(username: String): Boolean {
        return UserRepository.findByUsername(context, username) != null
    }
}