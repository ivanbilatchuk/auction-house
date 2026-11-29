package com.bilatchuk.auctionhouse.data.auth

import co.touchlab.kermit.Logger
import com.bilatchuk.auctionhouse.data.network.AuthPaths
import com.bilatchuk.auctionhouse.data.network.dto.AuthResponseDto
import com.bilatchuk.auctionhouse.data.network.dto.EmailRequestDto
import com.bilatchuk.auctionhouse.data.network.dto.LoginRequestDto
import com.bilatchuk.auctionhouse.data.network.dto.RefreshTokenRequestDto
import com.bilatchuk.auctionhouse.data.network.dto.RegisterRequestDto
import com.bilatchuk.auctionhouse.data.network.dto.UserDto
import com.bilatchuk.auctionhouse.data.network.refreshTokenCookie
import com.bilatchuk.auctionhouse.data.network.toDomain
import com.bilatchuk.auctionhouse.data.network.toStoredSession
import com.bilatchuk.auctionhouse.domain.auth.AuthError
import com.bilatchuk.auctionhouse.domain.auth.AuthRepository
import com.bilatchuk.auctionhouse.domain.auth.AuthResult
import com.bilatchuk.auctionhouse.domain.auth.User
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.AuthCircuitBreaker
import io.ktor.client.plugins.auth.authProvider
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlin.time.Clock

class AppAuthRepository(
    private val client: HttpClient,
    private val tokenStorage: TokenStorage,
    private val sessionEvents: SessionEvents,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : AuthRepository {
    private val log = Logger.withTag("AuthRepository")

    override fun hasSession(): Boolean {
        val session = tokenStorage.peek() ?: return false
        return session.refreshExpiresAt > now()
    }

    override val sessionExpired: Flow<Unit> = sessionEvents.expired

    override suspend fun login(email: String, password: String): AuthResult<User> {
        val result = apiCall(
            request = {
                client.post(AuthPaths.LOGIN) {
                    anonymousJson(LoginRequestDto(userNameOrEmail = email, password = password))
                }
            },
            onSuccess = { response ->
                val body = response.body<AuthResponseDto>()
                val refreshToken = response.refreshTokenCookie()
                    ?: throw kotlinx.serialization.SerializationException("No refresh_token cookie in login response")
                body to refreshToken
            },
        )
        return when (result) {
            is AuthResult.Failure -> result
            is AuthResult.Success -> {
                val (body, refreshToken) = result.value
                tokenStorage.save(body.toStoredSession(refreshToken))
                resetCachedTokens()
                log.i { "Logged in as ${body.user.id}" }
                AuthResult.Success(body.user.toDomain())
            }
        }
    }

    override suspend fun register(userName: String, email: String, password: String): AuthResult<Unit> =
        apiCall(
            request = {
                client.post(AuthPaths.REGISTER) {
                    anonymousJson(RegisterRequestDto(userName = userName, email = email, password = password))
                }
            },
            onSuccess = { log.i { "Registered $userName, email confirmation required" } },
        )

    override suspend fun requestPasswordReset(email: String): AuthResult<Unit> =
        apiCall(
            request = { client.post(AuthPaths.FORGOT_PASSWORD) { anonymousJson(EmailRequestDto(email)) } },
            onSuccess = { },
        )

    override suspend fun resendVerification(email: String): AuthResult<Unit> =
        apiCall(
            request = { client.post(AuthPaths.RESEND_VERIFICATION) { anonymousJson(EmailRequestDto(email)) } },
            onSuccess = { },
        )

    override suspend fun currentUser(): AuthResult<User> {
        val session = tokenStorage.load() ?: return AuthResult.Failure(AuthError.SessionExpired)
        val result = apiCall(
            request = { client.get(AuthPaths.user(session.userId)) },
            onSuccess = { it.body<UserDto>().toDomain() },
        )
        if (result is AuthResult.Failure && result.error == AuthError.InvalidCredentials) {
            return AuthResult.Failure(AuthError.SessionExpired)
        }
        return result
    }

    override suspend fun logout() {
        val session = tokenStorage.load()
        if (session != null) {
            try {
                client.post(AuthPaths.REVOKE) {
                    contentType(ContentType.Application.Json)
                    setBody(RefreshTokenRequestDto(session.refreshToken))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                log.w(e) { "Revoke failed, logging out locally" }
            }
        }
        tokenStorage.clear()
        resetCachedTokens()
        log.i { "Logged out" }
    }

    private fun resetCachedTokens() {
        client.authProvider<BearerAuthProvider>()?.clearToken()
    }

    private inline fun <reified T> HttpRequestBuilder.anonymousJson(body: T) {
        attributes.put(AuthCircuitBreaker, Unit)
        contentType(ContentType.Application.Json)
        setBody(body)
    }
}
