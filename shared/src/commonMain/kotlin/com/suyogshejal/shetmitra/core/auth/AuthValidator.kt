package com.suyogshejal.shetmitra.core.auth

object AuthValidator {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateFullName(name: String): AuthError? =
        if (name.trim().length < 2) AuthError.EmptyName else null

    fun validateEmail(email: String): AuthError? {
        val trimmed = email.trim()
        return if (trimmed.isEmpty() || !EMAIL_REGEX.matches(trimmed)) {
            AuthError.InvalidEmail
        } else {
            null
        }
    }

    fun validatePasswordForSignIn(password: String): AuthError? =
        if (password.isEmpty()) AuthError.EmptyPassword else null

    fun validatePasswordForSignUp(password: String): AuthError? {
        if (password.isEmpty()) return AuthError.EmptyPassword
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        return if (password.length < 8 || !hasLetter || !hasDigit) {
            AuthError.WeakPassword
        } else {
            null
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): AuthError? =
        if (password != confirmPassword) AuthError.PasswordMismatch else null
}
