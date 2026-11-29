package com.bilatchuk.auctionhouse.ui.auth

import auction_house.shared.generated.resources.Res
import auction_house.shared.generated.resources.auth_error_email_not_confirmed
import auction_house.shared.generated.resources.auth_error_email_taken
import auction_house.shared.generated.resources.auth_error_invalid_credentials
import auction_house.shared.generated.resources.auth_error_invalid_input
import auction_house.shared.generated.resources.auth_error_locked
import auction_house.shared.generated.resources.auth_error_network
import auction_house.shared.generated.resources.auth_error_server
import auction_house.shared.generated.resources.auth_error_session_expired
import auction_house.shared.generated.resources.auth_error_unknown
import auction_house.shared.generated.resources.auth_error_username_taken
import auction_house.shared.generated.resources.auth_error_weak_password
import com.bilatchuk.auctionhouse.domain.auth.AuthError
import org.jetbrains.compose.resources.StringResource

val AuthError.message: StringResource
    get() = when (this) {
        AuthError.InvalidCredentials -> Res.string.auth_error_invalid_credentials
        AuthError.EmailNotConfirmed -> Res.string.auth_error_email_not_confirmed
        AuthError.AccountLocked -> Res.string.auth_error_locked
        AuthError.EmailTaken -> Res.string.auth_error_email_taken
        AuthError.UserNameTaken -> Res.string.auth_error_username_taken
        AuthError.WeakPassword -> Res.string.auth_error_weak_password
        AuthError.InvalidInput -> Res.string.auth_error_invalid_input
        AuthError.SessionExpired -> Res.string.auth_error_session_expired
        AuthError.Network -> Res.string.auth_error_network
        AuthError.Server -> Res.string.auth_error_server
        AuthError.Unknown -> Res.string.auth_error_unknown
    }
