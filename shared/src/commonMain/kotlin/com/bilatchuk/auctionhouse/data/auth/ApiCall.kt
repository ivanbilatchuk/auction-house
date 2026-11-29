package com.bilatchuk.auctionhouse.data.auth

import co.touchlab.kermit.Logger
import com.bilatchuk.auctionhouse.data.network.dto.ProblemDetailsDto
import com.bilatchuk.auctionhouse.domain.auth.AuthError
import com.bilatchuk.auctionhouse.domain.auth.AuthResult
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

private val log = Logger.withTag("ApiCall")

internal suspend fun <T> apiCall(
    request: suspend () -> HttpResponse,
    onSuccess: suspend (HttpResponse) -> T,
): AuthResult<T> {
    val response = try {
        request()
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpRequestTimeoutException) {
        log.w(e) { "Request timed out" }
        return AuthResult.Failure(AuthError.Network)
    } catch (e: IOException) {
        log.w(e) { "Network error" }
        return AuthResult.Failure(AuthError.Network)
    } catch (e: Exception) {
        log.w(e) { "Request failed" }
        return AuthResult.Failure(AuthError.Network)
    }

    if (!response.status.isSuccess()) {
        val error = response.toAuthError()
        log.i { "${response.call.request.url.encodedPath} -> ${response.status.value}: $error" }
        return AuthResult.Failure(error)
    }

    return try {
        AuthResult.Success(onSuccess(response))
    } catch (e: CancellationException) {
        throw e
    } catch (e: SerializationException) {
        log.e(e) { "Unexpected response body" }
        AuthResult.Failure(AuthError.Unknown)
    }
}

private suspend fun HttpResponse.toAuthError(): AuthError {
    val problem = try {
        body<ProblemDetailsDto>()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
    return mapProblem(status, problem)
}

internal fun mapProblem(status: HttpStatusCode, problem: ProblemDetailsDto?): AuthError {
    val title = problem?.title.orEmpty()
    val codes = problem?.errors?.keys.orEmpty()
    return when (status) {
        HttpStatusCode.BadRequest -> when {
            "DuplicateEmail" in codes -> AuthError.EmailTaken
            "DuplicateUserName" in codes -> AuthError.UserNameTaken
            codes.any { it.startsWith("Password") } -> AuthError.WeakPassword
            else -> AuthError.InvalidInput
        }
        HttpStatusCode.Unauthorized -> AuthError.InvalidCredentials
        HttpStatusCode.Forbidden -> when {
            title.contains("not confirmed", ignoreCase = true) -> AuthError.EmailNotConfirmed
            else -> AuthError.AccountLocked
        }
        else -> if (status.value >= 500) AuthError.Server else AuthError.Unknown
    }
}
