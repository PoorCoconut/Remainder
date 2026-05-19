package com.example.remainder.screens.login

import com.example.remainder.data.models.User

class LoginPresenter(
    private val view: LoginContract.View,
    private val model: LoginModel
) : LoginContract.Presenter {

    private var pendingUser: User? = null

    override fun onLoginButtonClicked() {
        val username = view.getEnteredUsername().trim()

        if (username.isEmpty()) {
            view.showMessage("Please enter your username.")
            return
        }

        val user = model.findUser(username)

        if (user == null) {
            view.showMessage("No account found with that username.")
            return
        }

        if (model.isPasswordless(user)) {
            //If the profile does not have a password, log straight in
            view.showMessage("Welcome back, ${user.username}!")
            view.navigateToDashboard(user.username)
        } else {
            //If there IS a password, display the password field
            pendingUser = user
            view.showPasswordField()
            view.showMessage("Enter your password to continue.")
        }
    }

    override fun onPasswordSubmitted() {
        val user = pendingUser
        if (user == null) {
            view.showMessage("Something went wrong. Please try again.")
            return
        }

        val inputPassword = view.getEnteredPassword()

        if (inputPassword.isEmpty()) {
            view.showMessage("Password cannot be empty.")
            return
        }

        if (model.verifyPassword(user, inputPassword)) {
            view.showMessage("Welcome back, ${user.username}!")
            view.navigateToDashboard(user.username)
        } else {
            view.showMessage("Incorrect password. Please try again.")
        }
    }

    override fun onRegisterButtonClicked() {
        TODO("Not yet implemented")
    }
}