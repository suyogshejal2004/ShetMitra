package com.suyogshejal.shetmitra.core.auth

enum class AuthProviderType {
    EMAIL_PASSWORD,
    GOOGLE,
    ANONYMOUS,
}

data class AuthUser(
    val uid: String,
    val email: String? = null,
    val displayName: String? = null,
    val isAnonymous: Boolean = false,
    val isEmailVerified: Boolean = false,
    val providers: Set<AuthProviderType> = emptySet(),
)

sealed interface AuthSessionState {
    data object Initializing : AuthSessionState
    data object Unauthenticated : AuthSessionState
    data object Authenticating : AuthSessionState
    data class Authenticated(val user: AuthUser) : AuthSessionState
    data class Anonymous(val user: AuthUser) : AuthSessionState
    data class EmailVerificationRequired(val user: AuthUser) : AuthSessionState
    data class RecoverableError(
        val error: AuthError,
        val previousUser: AuthUser? = null,
    ) : AuthSessionState
}
