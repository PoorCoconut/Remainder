package com.example.remainder.screens.register

interface RegisterContract {

    interface View {
        fun getEnteredUsername(): String
        fun getEnteredPassword(): String
        fun getEnteredConfirmPassword(): String
        fun showMessage(message: String)
        fun navigateToLogin()
    }

    interface Presenter {
        fun onRegisterButtonClicked()
        fun onBackToLoginClicked()
    }
}