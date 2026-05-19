package com.example.remainder.app

import android.app.Application

class CustomApplication : Application() {

    //Global state vars
    var username : String = "test"
    var password : String = "12345"

    override fun onCreate() {
        super.onCreate()
    }
}