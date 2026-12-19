package com.reanime.feature.details.domain

import com.reanime.core.domain.result.Error

enum class DetailsError : Error {
    INVALID_ID,
    NETWORK,
    TIMEOUT,
    ACCESS_BLOCKED,
    RATE_LIMITED,
    NOT_FOUND,
    SOURCE_UNAVAILABLE,
    UNEXPECTED_RESPONSE,
    RESPONSE_TOO_LARGE,
    LAYOUT_CHANGED,
    IDENTITY_MISMATCH
}
