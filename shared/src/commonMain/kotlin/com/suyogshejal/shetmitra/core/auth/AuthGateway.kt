package com.suyogshejal.shetmitra.core.auth

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface AuthGatewayResult<out T> {
    data class Success<T>(val data: T) : AuthGatewayResult<T>
    data class Failure(val error: AuthError) : AuthGatewayResult<Nothing>
}

/**
 * Platform-independent Firebase Authentication gateway.
 * Android uses native FirebaseAuth + Credential Manager; iOS uses native Firebase/Google bridge.
 */
interface AuthGateway {
    fun observeCurrentUser(): Flow<AuthUser?>
    fun currentUser(): AuthUser?
    suspend fun restoreSession(): AuthGatewayResult<AuthUser?>
    suspend fun signInWithEmail(email: String, password: String): AuthGatewayResult<AuthUser>
    suspend fun createAccountWithEmail(
        fullName: String,
        email: String,
        password: String,
    ): AuthGatewayResult<AuthUser>
    suspend fun signInWithGoogle(): AuthGatewayResult<AuthUser>
    suspend fun signInAnonymously(): AuthGatewayResult<AuthUser>
    suspend fun sendPasswordResetEmail(email: String): AuthGatewayResult<Unit>
    suspend fun sendEmailVerification(): AuthGatewayResult<Unit>
    suspend fun reloadUser(): AuthGatewayResult<AuthUser?>
    suspend fun linkGuestWithEmail(
        fullName: String,
        email: String,
        password: String,
    ): AuthGatewayResult<AuthUser>
    suspend fun linkGuestWithGoogle(): AuthGatewayResult<AuthUser>
    suspend fun changePassword(currentPassword: String?, newPassword: String): AuthGatewayResult<Unit>
    suspend fun deleteAccount(currentPassword: String?): AuthGatewayResult<Unit>
    suspend fun signOut(): AuthGatewayResult<Unit>
}

/**
 * Safe fallback gateway for non-mobile targets or environments without Firebase configured.
 */
class UnconfiguredAuthGateway : AuthGateway {
    private val user = MutableStateFlow<AuthUser?>(null)
    override fun observeCurrentUser(): Flow<AuthUser?> = user.asStateFlow()
    override fun currentUser(): AuthUser? = user.value
    override suspend fun restoreSession(): AuthGatewayResult<AuthUser?> = AuthGatewayResult.Success(null)
    override suspend fun signInWithEmail(email: String, password: String): AuthGatewayResult<AuthUser> =
        AuthGatewayResult.Failure(AuthError.ConfigurationError)
    override suspend fun createAccountWithEmail(fullName: String, email: String, password: String): AuthGatewayResult<AuthUser> =
        AuthGatewayResult.Failure(AuthError.ConfigurationError)
    override suspend fun signInWithGoogle(): AuthGatewayResult<AuthUser> =
        AuthGatewayResult.Failure(AuthError.ConfigurationError)
    override suspend fun signInAnonymously(): AuthGatewayResult<AuthUser> =
        AuthGatewayResult.Failure(AuthError.ConfigurationError)
    override suspend fun sendPasswordResetEmail(email: String): AuthGatewayResult<Unit> =
        AuthGatewayResult.Failure(AuthError.ConfigurationError)
    override suspend fun sendEmailVerification(): AuthGatewayResult<Unit> =
        AuthGatewayResult.Failure(AuthError.ConfigurationError)
    override suspend fun reloadUser(): AuthGatewayResult<AuthUser?> =
        AuthGatewayResult.Success(null)
    override suspend fun linkGuestWithEmail(fullName: String, email: String, password: String): AuthGatewayResult<AuthUser> =
        AuthGatewayResult.Failure(AuthError.ConfigurationError)
    override suspend fun linkGuestWithGoogle(): AuthGatewayResult<AuthUser> =
        AuthGatewayResult.Failure(AuthError.ConfigurationError)
    override suspend fun changePassword(currentPassword: String?, newPassword: String): AuthGatewayResult<Unit> =
        AuthGatewayResult.Failure(AuthError.ConfigurationError)
    override suspend fun deleteAccount(currentPassword: String?): AuthGatewayResult<Unit> =
        AuthGatewayResult.Failure(AuthError.ConfigurationError)
    override suspend fun signOut(): AuthGatewayResult<Unit> = AuthGatewayResult.Success(Unit)
}

expect fun createPlatformAuthGateway(): AuthGateway
