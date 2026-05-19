package com.example.remainder.screens.register

class RegisterPresenter(
    private val view: RegisterContract.View,
    private val model: RegisterModel
) : RegisterContract.Presenter {

    override fun onRegisterButtonClicked() {
        val username = view.getEnteredUsername().trim()
        val password = view.getEnteredPassword().trim()
        val confirmPassword = view.getEnteredConfirmPassword().trim()

        if (username.isEmpty()) {
            view.showMessage("Username is required.")
            return
        }

        if (username.length < 3) {
            view.showMessage("Username must be at least 3 characters.")
            return
        }

        if (model.isUsernameTaken(username)) {
            view.showMessage("That username is already taken.")
            return
        }

        //Password is optional but if user typed anything, both fields must match
        val resolvedPassword: String? = if (password.isEmpty() && confirmPassword.isEmpty()) {
            //No password chosen so password-less profile will be made
            null
        } else {
            if (password != confirmPassword) {
                view.showMessage("Passwords do not match.")
                return
            }
            if (password.length < 4) {
                view.showMessage("Password must be at least 4 characters.")
                return
            }
            password
        }

        //REGISTRATION

        val newUser = model.registerUser(username, resolvedPassword)

        if (newUser == null) {
            //just in case...
            view.showMessage("Registration failed. Please try again.")
            return
        }

        val successMessage = if (resolvedPassword == null) {
            "Account created! You can now log in by tapping your username."
        } else {
            "Account created! You can now log in with your password."
        }

        view.showMessage(successMessage)
        view.navigateToLogin()
    }

    override fun onBackToLoginClicked() {
        view.navigateToLogin()
    }
}