package com.bilatchuk.auctionhouse.data.network

import com.bilatchuk.auctionhouse.data.auth.StoredSession
import com.bilatchuk.auctionhouse.data.auth.mapProblem
import com.bilatchuk.auctionhouse.data.network.dto.AuthResponseDto
import com.bilatchuk.auctionhouse.data.network.dto.ProblemDetailsDto
import com.bilatchuk.auctionhouse.data.network.dto.UserDto
import com.bilatchuk.auctionhouse.domain.auth.AuthError
import com.bilatchuk.auctionhouse.domain.auth.User
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals

class AuthMappingTest {

    private val user = UserDto(
        id = "6f1c2b9a-0000-4000-8000-000000000001",
        userName = "ivan",
        email = "ivan@example.com",
        emailConfirmed = true,
        displayName = "Ivan",
        roles = listOf("User"),
    )

    // 2026-12-07T10:00:00Z
    private val tenAm = 1_796_637_600_000L

    @Test
    fun serverInstantAcceptsUtcOffsetAndBareTimes() {
        assertEquals(tenAm, parseServerInstant("2026-12-07T10:00:00Z"))
        assertEquals(tenAm, parseServerInstant("2026-12-07T12:00:00+02:00"))
        // ASP.NET serializes DateTime with Kind=Unspecified without a zone: the server means UTC.
        assertEquals(tenAm, parseServerInstant("2026-12-07T10:00:00"))
        assertEquals(tenAm + 613, parseServerInstant("2026-12-07T10:00:00.613"))
    }

    @Test
    fun authResponseMapsToStoredSession() {
        val response = AuthResponseDto(
            accessToken = "access",
            tokenType = "Bearer",
            expiresAt = "2026-12-07T10:00:00Z",
            refreshTokenExpiresAt = "2026-12-14T10:00:00Z",
            user = user,
        )

        assertEquals(
            StoredSession(
                accessToken = "access",
                refreshToken = "refresh-from-cookie",
                accessExpiresAt = tenAm,
                refreshExpiresAt = tenAm + 7 * 24 * 3_600_000L,
                userId = user.id,
            ),
            response.toStoredSession(refreshToken = "refresh-from-cookie"),
        )
    }

    @Test
    fun storedSessionMapsToBearerTokens() {
        val tokens = StoredSession("a", "r", 0, 0, "id").toBearerTokens()
        assertEquals("a", tokens.accessToken)
        assertEquals("r", tokens.refreshToken)
    }

    @Test
    fun userDtoMapsToUser() {
        assertEquals(User(user.id, "ivan", "ivan@example.com", "Ivan", listOf("User")), user.toDomain())
    }

    @Test
    fun problemDetailsMapToAuthErrors() {
        fun badRequest(vararg codes: String) =
            mapProblem(HttpStatusCode.BadRequest, ProblemDetailsDto(errors = codes.associateWith { listOf("…") }))

        assertEquals(AuthError.EmailTaken, badRequest("DuplicateEmail"))
        assertEquals(AuthError.UserNameTaken, badRequest("DuplicateUserName"))
        assertEquals(AuthError.WeakPassword, badRequest("PasswordRequiresDigit", "PasswordTooShort"))
        assertEquals(AuthError.InvalidInput, badRequest("Email"))
        assertEquals(AuthError.InvalidCredentials, mapProblem(HttpStatusCode.Unauthorized, null))
        assertEquals(
            AuthError.EmailNotConfirmed,
            mapProblem(HttpStatusCode.Forbidden, ProblemDetailsDto(title = "Email is not confirmed")),
        )
        assertEquals(AuthError.AccountLocked, mapProblem(HttpStatusCode.Forbidden, ProblemDetailsDto(title = "Locked out")))
        assertEquals(AuthError.Server, mapProblem(HttpStatusCode.ServiceUnavailable, null))
        assertEquals(AuthError.Unknown, mapProblem(HttpStatusCode.Conflict, null))
    }
}
