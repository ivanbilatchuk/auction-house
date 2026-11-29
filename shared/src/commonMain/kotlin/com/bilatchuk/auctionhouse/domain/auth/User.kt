package com.bilatchuk.auctionhouse.domain.auth

data class User(
    val id: String,
    val userName: String,
    val email: String?,
    val displayName: String?,
    val roles: List<String>,
)
