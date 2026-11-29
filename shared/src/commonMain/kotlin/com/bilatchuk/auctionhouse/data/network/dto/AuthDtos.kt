package com.bilatchuk.auctionhouse.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(val userNameOrEmail: String, val password: String)

@Serializable
data class RegisterRequestDto(
    val userName: String,
    val email: String,
    val password: String,
    val displayName: String? = null,
)

@Serializable
data class RefreshTokenRequestDto(val refreshToken: String)

@Serializable
data class EmailRequestDto(val email: String)

@Serializable
data class AuthResponseDto(
    val accessToken: String,
    val tokenType: String,
    val expiresAt: String,
    val refreshTokenExpiresAt: String,
    val user: UserDto,
)

@Serializable
data class RegisterResponseDto(
    val userId: String,
    val userName: String,
    val email: String,
    val emailConfirmationRequired: Boolean,
)

@Serializable
data class UserDto(
    val id: String,
    val userName: String,
    val email: String? = null,
    val emailConfirmed: Boolean = false,
    val displayName: String? = null,
    val roles: List<String> = emptyList(),
)

@Serializable
data class ProblemDetailsDto(
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null,
    val errors: Map<String, List<String>> = emptyMap(),
)
