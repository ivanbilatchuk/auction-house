package com.bilatchuk.auctionhouse.ui.auth

import androidx.compose.runtime.Immutable

enum class AuthMode { Login, Register, Forgot, Sent, Verify }

@Immutable
data class AuthState(
    val mode: AuthMode = AuthMode.Login,
    val userName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val termsAccepted: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val isUserNameError: Boolean = false,
    val isEmailError: Boolean = false,
    val isPasswordError: Boolean = false,
    val isConfirmPasswordError: Boolean = false,
    val isTermsError: Boolean = false,
)
