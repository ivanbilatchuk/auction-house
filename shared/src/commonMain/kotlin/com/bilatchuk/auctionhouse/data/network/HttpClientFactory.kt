package com.bilatchuk.auctionhouse.data.network

import co.touchlab.kermit.Logger
import com.bilatchuk.auctionhouse.data.auth.SessionEvents
import com.bilatchuk.auctionhouse.data.auth.TokenStorage
import com.bilatchuk.auctionhouse.data.network.dto.AuthResponseDto
import com.bilatchuk.auctionhouse.data.network.dto.RefreshTokenRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.RefreshTokensParams
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import io.ktor.client.plugins.logging.Logger as KtorLogger

private val log = Logger.withTag("Http")

val NetworkJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    isLenient = true
}

object HttpClientFactory {

    fun create(
        engine: HttpClientEngine,
        config: ApiConfig,
        tokenStorage: TokenStorage,
        sessionEvents: SessionEvents,
    ): HttpClient = HttpClient(engine) {
        expectSuccess = false

        install(ContentNegotiation) { json(NetworkJson) }
        install(HttpTimeout) {
            connectTimeoutMillis = 10_000
            requestTimeoutMillis = 20_000
        }
        install(Logging) {
            logger = object : KtorLogger {
                override fun log(message: String) = log.d { message }
            }
            level = LogLevel.HEADERS
            sanitizeHeader { it == HttpHeaders.Authorization || it == HttpHeaders.SetCookie }
        }
        defaultRequest { url(config.baseUrl) }

        install(Auth) {
            bearer {
                loadTokens { tokenStorage.load()?.toBearerTokens() }
                refreshTokens { refresh(tokenStorage, sessionEvents) }
                sendWithoutRequest { true }
            }
        }
    }

    private suspend fun RefreshTokensParams.refresh(
        tokenStorage: TokenStorage,
        sessionEvents: SessionEvents,
    ): BearerTokens? {
        val session = tokenStorage.load() ?: return null
        val response = try {
            client.post(AuthPaths.REFRESH) {
                markAsRefreshTokenRequest()
                contentType(ContentType.Application.Json)
                setBody(RefreshTokenRequestDto(session.refreshToken))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            log.w(e) { "Token refresh failed: no response" }
            return null
        }

        if (response.status == HttpStatusCode.Unauthorized || response.status == HttpStatusCode.Forbidden) {
            log.i { "Refresh token rejected (${response.status}), session cleared" }
            tokenStorage.clear()
            sessionEvents.expire()
            return null
        }
        if (!response.status.isSuccess()) {
            log.w { "Token refresh failed: ${response.status}" }
            return null
        }

        val refreshed = response.body<AuthResponseDto>().toStoredSession(
            refreshToken = response.refreshTokenCookie() ?: session.refreshToken,
        )
        tokenStorage.save(refreshed)
        log.i { "Access token refreshed for user ${refreshed.userId}" }
        return refreshed.toBearerTokens()
    }
}

object AuthPaths {
    const val LOGIN = "auth/login"
    const val REGISTER = "auth/register"
    const val REFRESH = "auth/refresh-token"
    const val REVOKE = "auth/revoke-token"
    const val FORGOT_PASSWORD = "auth/forgot-password"
    const val RESEND_VERIFICATION = "auth/resend-verification"
    fun user(id: String) = "users/$id"
}
