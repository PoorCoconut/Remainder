package com.example.remainder.screens.login

import android.content.Context
import com.example.remainder.data.models.User
import com.example.remainder.data.repositories.UserRepository

class LoginModel(private val context: Context) {

    fun findUser(username: String): User? {
        return UserRepository.findByUsername(context, username)
    }

    fun isPasswordless(user: User): Boolean {
        return user.password == null
    }

    fun verifyPassword(user: User, inputPassword: String): Boolean {
        return user.password == inputPassword
    }
}