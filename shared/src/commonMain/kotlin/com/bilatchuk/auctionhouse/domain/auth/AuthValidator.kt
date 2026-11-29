package com.bilatchuk.auctionhouse.domain.auth

object AuthValidator {
    const val MIN_PASSWORD_LENGTH = 8

    private val emailPattern = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")

    private val userNamePattern = Regex("^[a-zA-Z0-9._-]{3,50}$")

    fun isEmailValid(email: String): Boolean = emailPattern.matches(email.trim())

    fun isUserNameValid(userName: String): Boolean = userNamePattern.matches(userName.trim())

    fun isPasswordValid(password: String): Boolean = password.length >= MIN_PASSWORD_LENGTH

    fun isPasswordStrong(password: String): Boolean =
        isPasswordValid(password) &&
            password.any { it.isDigit() } &&
            password.any { it.isLowerCase() } &&
            password.any { it.isUpperCase() } &&
            password.any { !it.isLetterOrDigit() }
}
