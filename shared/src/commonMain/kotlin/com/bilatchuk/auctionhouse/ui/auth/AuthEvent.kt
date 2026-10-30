package com.bilatchuk.auctionhouse.ui.auth

sealed class AuthEvent {
    data object NavigateToMain : AuthEvent()
}
