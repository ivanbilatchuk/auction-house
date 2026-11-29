package com.bilatchuk.auctionhouse.domain.auth

import kotlinx.coroutines.flow.Flow

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): AuthResult<User> =
        repository.login(email.trim(), password)
}

class RegisterUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(userName: String, email: String, password: String): AuthResult<Unit> =
        repository.register(userName.trim(), email.trim(), password)
}

class RequestPasswordResetUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String): AuthResult<Unit> = repository.requestPasswordReset(email.trim())
}

class ResendVerificationUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String): AuthResult<Unit> = repository.resendVerification(email.trim())
}

class GetCurrentUserUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(): AuthResult<User> = repository.currentUser()
}

class LogoutUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.logout()
}

class IsLoggedInUseCase(private val repository: AuthRepository) {
    operator fun invoke(): Boolean = repository.hasSession()
}

class ObserveSessionExpiredUseCase(private val repository: AuthRepository) {
    operator fun invoke(): Flow<Unit> = repository.sessionExpired
}
