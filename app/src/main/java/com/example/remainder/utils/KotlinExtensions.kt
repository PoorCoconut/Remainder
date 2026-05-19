package com.example.remainder.utils

import android.app.Activity
import android.content.Intent
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.example.remainder.app.CustomApplication

//Gets the CustomApplication instance
fun Activity.app(): CustomApplication = application as CustomApplication

//Shortens Toast messages
fun Activity.toast(msg: String) {
    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}

//Shortens Intent navigation
fun Activity.start(toClass: Class<*>) {
    startActivity(Intent(this, toClass))
}

//Directly extracts the string value from an EditText
fun Activity.getEditTextValue(id: Int): String {
    return findViewById<EditText>(id).text.toString()
}

//Grabs a Button view directly
fun Activity.getButtonView(id: Int): Button {
    return findViewById(id)
}