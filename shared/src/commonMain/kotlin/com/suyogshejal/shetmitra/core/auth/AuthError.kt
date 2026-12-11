package com.suyogshejal.shetmitra.core.auth

sealed interface AuthError {
    // Validation
    data object InvalidEmail : AuthError
    data object WeakPassword : AuthError
    data object PasswordMismatch : AuthError
    data object EmptyName : AuthError
    data object EmptyPassword : AuthError

    // Cancellation
    data object CancelledByUser : AuthError

    // Authentication failures
    data object InvalidCredentials : AuthError
    data object WrongPassword : AuthError
    data object UserNotFound : AuthError
    data object EmailAlreadyInUse : AuthError
    data object CredentialAlreadyInUse : AuthError
    data object AccountCollision : AuthError
    data object OperationNotAllowed : AuthError

    // Verification & session
    data object InvalidVerificationCode : AuthError
    data object ExpiredVerificationCode : AuthError
    data object ReauthenticationRequired : AuthError
    data object SessionExpired : AuthError

    // Network, throttling, configuration & server
    data object TooManyRequests : AuthError
    data object NetworkUnavailable : AuthError
    data object GoogleSignInFailed : AuthError
    data object AccountLinkingFailed : AuthError
    data object ConfigurationError : AuthError
    data class Unexpected(val code: String? = null) : AuthError

    val isCancellation: Boolean get() = this is CancelledByUser

    val isValidation: Boolean
        get() = this is InvalidEmail ||
            this is WeakPassword ||
            this is PasswordMismatch ||
            this is EmptyName ||
            this is EmptyPassword
}

/**
 * Maps Firebase Android/iOS error codes and platform messages into shared [AuthError] values
 * without exposing raw SDK exceptions to the UI.
 */
fun mapFirebaseAuthErrorCode(code: String?, messageHint: String? = null): AuthError {
    val normalized = code.orEmpty().trim().uppercase()
    val hint = messageHint.orEmpty().lowercase()

    return when {
        normalized in setOf("ERROR_INVALID_EMAIL", "INVALID_EMAIL", "17008") -> AuthError.InvalidEmail
        normalized in setOf("ERROR_WRONG_PASSWORD", "WRONG_PASSWORD", "17009") -> AuthError.WrongPassword
        normalized in setOf("ERROR_USER_NOT_FOUND", "USER_NOT_FOUND", "17011") -> AuthError.UserNotFound
        normalized in setOf("ERROR_INVALID_CREDENTIAL", "INVALID_CREDENTIAL", "17004") -> AuthError.InvalidCredentials
        normalized in setOf("ERROR_EMAIL_ALREADY_IN_USE", "EMAIL_ALREADY_IN_USE", "17007") -> AuthError.EmailAlreadyInUse
        normalized in setOf("ERROR_WEAK_PASSWORD", "WEAK_PASSWORD", "17026") -> AuthError.WeakPassword
        normalized in setOf("ERROR_TOO_MANY_REQUESTS", "TOO_MANY_REQUESTS", "17010") -> AuthError.TooManyRequests
        normalized in setOf("ERROR_OPERATION_NOT_ALLOWED", "OPERATION_NOT_ALLOWED", "17006") -> AuthError.OperationNotAllowed
        normalized in setOf("ERROR_INVALID_ACTION_CODE", "INVALID_ACTION_CODE", "17030") -> AuthError.InvalidVerificationCode
        normalized in setOf("ERROR_EXPIRED_ACTION_CODE", "EXPIRED_ACTION_CODE", "17029") -> AuthError.ExpiredVerificationCode
        normalized in setOf("ERROR_CREDENTIAL_ALREADY_IN_USE", "CREDENTIAL_ALREADY_IN_USE", "17025") -> AuthError.CredentialAlreadyInUse
        normalized in setOf("ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL", "ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL", "17012") -> AuthError.AccountCollision
        normalized in setOf("ERROR_REQUIRES_RECENT_LOGIN", "REQUIRES_RECENT_LOGIN", "17014") -> AuthError.ReauthenticationRequired
        normalized in setOf("ERROR_USER_TOKEN_EXPIRED", "ERROR_INVALID_USER_TOKEN", "17021", "17017") -> AuthError.SessionExpired
        normalized in setOf("ERROR_NETWORK_REQUEST_FAILED", "NETWORK_ERROR", "17020") ||
            "network" in hint -> AuthError.NetworkUnavailable
        normalized in setOf("CANCELLED", "CANCELED", "17028") || "cancel" in hint -> AuthError.CancelledByUser
        normalized in setOf("CONFIG_ERROR", "NO_SUCH_APP", "17999") -> AuthError.ConfigurationError
        else -> AuthError.Unexpected(code)
    }
}
