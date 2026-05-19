package com.example.remainder.screens.login

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import com.example.remainder.R
import com.example.remainder.screens.register.RegisterActivity
import com.example.remainder.utils.NavHelper
import com.example.remainder.utils.getButtonView
import com.example.remainder.utils.start
import com.example.remainder.utils.toast

class LoginActivity : Activity(), LoginContract.View {

    private lateinit var presenter: LoginContract.Presenter

    private lateinit var editTextUsername: EditText
    private lateinit var editTextPassword: EditText
    private lateinit var textViewPasswordLabel: TextView
    private lateinit var buttonLogin: Button
    private lateinit var buttonRegister: Button

    private var isPasswordStepActive = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        presenter = LoginPresenter(this, LoginModel(applicationContext))

        editTextUsername      = findViewById(R.id.editTextUsername)
        editTextPassword      = findViewById(R.id.editTextPassword)
        textViewPasswordLabel = findViewById(R.id.textViewPasswordLabel)
        buttonLogin           = getButtonView(R.id.buttonLogin)
        buttonRegister        = getButtonView(R.id.buttonRegister)

        hidePasswordField()

        buttonLogin.setOnClickListener {
            if (isPasswordStepActive) presenter.onPasswordSubmitted()
            else                      presenter.onLoginButtonClicked()
        }

        buttonRegister.setOnClickListener { start(RegisterActivity::class.java) }
    }

    // ── LoginContract.View ────────────────────────────────────────────────

    override fun getEnteredUsername(): String = editTextUsername.text.toString()
    override fun getEnteredPassword(): String = editTextPassword.text.toString()
    override fun showMessage(message: String) = toast(message)

    override fun showPasswordField() {
        isPasswordStepActive = true
        textViewPasswordLabel.visibility = View.VISIBLE
        editTextPassword.visibility      = View.VISIBLE
        editTextUsername.isEnabled       = false
        buttonLogin.text                 = "CONFIRM"
    }

    override fun hidePasswordField() {
        isPasswordStepActive = false
        textViewPasswordLabel.visibility = View.GONE
        editTextPassword.visibility      = View.GONE
        editTextUsername.isEnabled       = true
        buttonLogin.text                 = "LOGIN"
    }

    override fun navigateToDashboard(username: String) {
        NavHelper.goToDashboard(this, username)
        finish()
    }
}