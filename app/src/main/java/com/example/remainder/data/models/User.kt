package com.example.remainder.data.models

data class User(
    val id: Int,
    val username: String,
    val password: String? = null  //If null then no password was set. This lets us setup password-less accounts
)