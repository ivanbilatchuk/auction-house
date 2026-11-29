package com.bilatchuk.auctionhouse.data.network

import com.bilatchuk.auctionhouse.data.auth.StoredSession
import com.bilatchuk.auctionhouse.data.network.dto.AuthResponseDto
import com.bilatchuk.auctionhouse.data.network.dto.UserDto
import com.bilatchuk.auctionhouse.domain.auth.User
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.statement.HttpResponse
import io.ktor.http.setCookie
import kotlin.time.Instant

const val REFRESH_COOKIE = "refresh_token"

fun HttpResponse.refreshTokenCookie(): String? =
    setCookie().firstOrNull { it.name == REFRESH_COOKIE }?.value?.takeIf { it.isNotBlank() }

fun AuthResponseDto.toStoredSession(refreshToken: String) = StoredSession(
    accessToken = accessToken,
    refreshToken = refreshToken,
    accessExpiresAt = parseServerInstant(expiresAt),
    refreshExpiresAt = parseServerInstant(refreshTokenExpiresAt),
    userId = user.id,
)

fun StoredSession.toBearerTokens() = BearerTokens(accessToken, refreshToken)

fun UserDto.toDomain() = User(
    id = id,
    userName = userName,
    email = email,
    displayName = displayName,
    roles = roles,
)

internal fun parseServerInstant(value: String): Long {
    val hasZone = value.endsWith("Z") || Regex("[+-]\\d{2}:\\d{2}$").containsMatchIn(value)
    return Instant.parse(if (hasZone) value else "${value}Z").toEpochMilliseconds()
}
