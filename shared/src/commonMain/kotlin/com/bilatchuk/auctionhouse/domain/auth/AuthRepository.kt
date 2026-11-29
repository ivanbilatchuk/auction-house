package com.bilatchuk.auctionhouse.domain.auth

import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun hasSession(): Boolean

    val sessionExpired: Flow<Unit>

    suspend fun login(email: String, password: String): AuthResult<User>

    suspend fun register(userName: String, email: String, password: String): AuthResult<Unit>

    suspend fun requestPasswordReset(email: String): AuthResult<Unit>

    suspend fun resendVerification(email: String): AuthResult<Unit>

    suspend fun currentUser(): AuthResult<User>

    suspend fun logout()
}
