package com.bilatchuk.auctionhouse.domain.auth

object AuthValidator {
    const val MIN_PASSWORD_LENGTH = 8

    private val emailPattern = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")

    fun isEmailValid(email: String): Boolean = emailPattern.matches(email.trim())

    fun isPasswordValid(password: String): Boolean = password.length >= MIN_PASSWORD_LENGTH
}
