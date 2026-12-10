package com.suyogshejal.shetmitra.core.common

/**
 * Domain-safe, user-presentable error categories.
 * Raw exceptions or stack traces must never be shown directly to users.
 */
sealed interface AppError {
    data object NetworkUnavailable : AppError
    data object Unauthorized : AppError
    data object NotFound : AppError
    data class Validation(val field: String, val reasonKey: String) : AppError
    data class Database(val reason: String? = null) : AppError
    data class Conflict(val entityId: String) : AppError
    data class Unknown(val code: String? = null) : AppError
}

fun Throwable.toAppError(): AppError = when (this) {
    is IllegalArgumentException -> AppError.Validation(field = "", reasonKey = message.orEmpty())
    is IllegalStateException -> AppError.Unknown(code = message)
    else -> AppError.Unknown(code = this::class.simpleName)
}
