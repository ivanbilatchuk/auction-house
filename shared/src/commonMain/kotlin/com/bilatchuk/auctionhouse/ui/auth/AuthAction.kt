package com.bilatchuk.auctionhouse.ui.auth

sealed class AuthAction {
    data class OnModeSelected(val mode: AuthMode) : AuthAction()
    data class OnEmailChanged(val value: String) : AuthAction()
    data class OnPasswordChanged(val value: String) : AuthAction()
    data class OnConfirmPasswordChanged(val value: String) : AuthAction()
    data class OnTermsChanged(val accepted: Boolean) : AuthAction()
    data object OnTogglePasswordVisibility : AuthAction()
    data object OnSubmit : AuthAction()
    data object OnContinueAsGuest : AuthAction()
}
