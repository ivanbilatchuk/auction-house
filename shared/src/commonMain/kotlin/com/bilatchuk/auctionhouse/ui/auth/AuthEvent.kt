package com.bilatchuk.auctionhouse.ui.auth

import com.bilatchuk.auctionhouse.domain.auth.AuthError

sealed class AuthEvent {
    data object NavigateToMain : AuthEvent()
    data class ShowError(val error: AuthError) : AuthEvent()
    data object ShowVerificationResent : AuthEvent()
}
