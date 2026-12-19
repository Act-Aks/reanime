package com.reanime.source.reanime

import com.reanime.core.network.NetworkError

internal fun NetworkError.toSourceError(): ReAnimeSourceError = when (this) {
    NetworkError.Connection -> ReAnimeSourceError.NETWORK

    NetworkError.Timeout -> ReAnimeSourceError.TIMEOUT

    NetworkError.InvalidRequest, NetworkError.UnexpectedResponse -> ReAnimeSourceError.UNEXPECTED_RESPONSE

    NetworkError.ResponseTooLarge -> ReAnimeSourceError.RESPONSE_TOO_LARGE

    is NetworkError.Http -> when (statusCode) {
        in ACCESS_DENIED -> ReAnimeSourceError.ACCESS_BLOCKED
        NOT_FOUND -> ReAnimeSourceError.NOT_FOUND
        RATE_LIMITED -> ReAnimeSourceError.RATE_LIMITED
        in SERVER_ERRORS -> ReAnimeSourceError.SOURCE_UNAVAILABLE
        else -> ReAnimeSourceError.UNEXPECTED_RESPONSE
    }
}

private val ACCESS_DENIED = setOf(401, 403)
private const val NOT_FOUND = 404
private const val RATE_LIMITED = 429
private val SERVER_ERRORS = 500..599
