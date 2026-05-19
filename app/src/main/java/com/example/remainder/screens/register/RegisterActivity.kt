package com.example.remainder.screens.register

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import com.example.remainder.R
import com.example.remainder.utils.getButtonView
import com.example.remainder.utils.toast

class RegisterActivity : Activity(), RegisterContract.View {

    private lateinit var presenter: RegisterContract.Presenter

    private lateinit var editTextUsername: EditText
    private lateinit var editTextPassword: EditText
    private lateinit var editTextConfirmPassword: EditText
    private lateinit var buttonRegister: Button
    private lateinit var buttonBackToLogin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        presenter = RegisterPresenter(this, RegisterModel(applicationContext))

        editTextUsername        = findViewById(R.id.editTextUsername)
        editTextPassword        = findViewById(R.id.editTextPassword)
        editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword)
        buttonRegister          = getButtonView(R.id.buttonRegister)
        buttonBackToLogin       = getButtonView(R.id.buttonBackToLogin)

        buttonRegister.setOnClickListener    { presenter.onRegisterButtonClicked() }
        buttonBackToLogin.setOnClickListener { presenter.onBackToLoginClicked() }
    }

    override fun getEnteredUsername(): String        = editTextUsername.text.toString()
    override fun getEnteredPassword(): String        = editTextPassword.text.toString()
    override fun getEnteredConfirmPassword(): String = editTextConfirmPassword.text.toString()
    override fun showMessage(message: String)        = toast(message)
    override fun navigateToLogin()                   = finish()
}