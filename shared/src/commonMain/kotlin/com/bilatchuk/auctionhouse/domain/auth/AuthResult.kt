package com.bilatchuk.auctionhouse.domain.auth

sealed interface AuthResult<out T> {
    data class Success<T>(val value: T) : AuthResult<T>
    data class Failure(val error: AuthError) : AuthResult<Nothing>
}

sealed interface AuthError {
    data object InvalidCredentials : AuthError
    data object EmailNotConfirmed : AuthError
    data object AccountLocked : AuthError
    data object EmailTaken : AuthError
    data object UserNameTaken : AuthError
    data object WeakPassword : AuthError
    data object InvalidInput : AuthError
    data object SessionExpired : AuthError
    data object Network : AuthError
    data object Server : AuthError
    data object Unknown : AuthError
}
