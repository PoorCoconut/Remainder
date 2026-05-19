package com.example.remainder.screens.login

interface LoginContract {

    interface View {
        fun getEnteredUsername(): String
        fun getEnteredPassword(): String
        fun showMessage(message: String)
        fun showPasswordField()
        fun hidePasswordField()
        fun navigateToDashboard(username: String)
    }

    interface Presenter {
        fun onLoginButtonClicked()
        fun onPasswordSubmitted()
        fun onRegisterButtonClicked()
    }
}