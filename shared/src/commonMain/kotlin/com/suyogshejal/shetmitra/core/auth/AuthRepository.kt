package com.suyogshejal.shetmitra.core.auth

import com.suyogshejal.shetmitra.core.database.AppDatabaseFoundation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
private const val KEY_LAST_AUTH_UID = "auth_last_uid"

/**
 * Coordinates Firebase authentication state, session restoration, guest upgrade,
 * and onboarding completion persistence without storing plaintext credentials.
 */
class AuthRepository(
    private val gateway: AuthGateway,
    private val database: AppDatabaseFoundation,
    private val requireEmailVerification: Boolean = false,
) {
    private val _sessionState = MutableStateFlow<AuthSessionState>(AuthSessionState.Initializing)
    val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()

    suspend fun initialize(): Boolean {
        _sessionState.value = AuthSessionState.Initializing
        val onboardingDone = isOnboardingCompleted()
        when (val result = gateway.restoreSession()) {
            is AuthGatewayResult.Success -> {
                applyUserState(result.data)
            }
            is AuthGatewayResult.Failure -> {
                _sessionState.value = AuthSessionState.RecoverableError(result.error)
            }
        }
        return onboardingDone
    }

    suspend fun isOnboardingCompleted(): Boolean =
        database.metadataStore.get(KEY_ONBOARDING_COMPLETED).getOrNull() == "true"

    suspend fun markOnboardingCompleted() {
        database.metadataStore.put(KEY_ONBOARDING_COMPLETED, "true")
    }

    suspend fun signInWithEmail(email: String, password: String): AuthGatewayResult<AuthUser> {
        AuthValidator.validateEmail(email)?.let { return AuthGatewayResult.Failure(it) }
        AuthValidator.validatePasswordForSignIn(password)?.let { return AuthGatewayResult.Failure(it) }

        _sessionState.value = AuthSessionState.Authenticating
        return when (val result = gateway.signInWithEmail(email.trim(), password)) {
            is AuthGatewayResult.Success -> {
                persistLastUid(result.data.uid)
                applyUserState(result.data)
                result
            }
            is AuthGatewayResult.Failure -> {
                _sessionState.value = AuthSessionState.Unauthenticated
                result
            }
        }
    }

    suspend fun createAccount(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
    ): AuthGatewayResult<AuthUser> {
        AuthValidator.validateFullName(fullName)?.let { return AuthGatewayResult.Failure(it) }
        AuthValidator.validateEmail(email)?.let { return AuthGatewayResult.Failure(it) }
        AuthValidator.validatePasswordForSignUp(password)?.let { return AuthGatewayResult.Failure(it) }
        AuthValidator.validateConfirmPassword(password, confirmPassword)?.let { return AuthGatewayResult.Failure(it) }

        _sessionState.value = AuthSessionState.Authenticating
        return when (val result = gateway.createAccountWithEmail(fullName.trim(), email.trim(), password)) {
            is AuthGatewayResult.Success -> {
                persistLastUid(result.data.uid)
                if (requireEmailVerification && !result.data.isEmailVerified) {
                    gateway.sendEmailVerification()
                }
                applyUserState(result.data)
                result
            }
            is AuthGatewayResult.Failure -> {
                _sessionState.value = AuthSessionState.Unauthenticated
                result
            }
        }
    }

    suspend fun signInWithGoogle(): AuthGatewayResult<AuthUser> {
        _sessionState.value = AuthSessionState.Authenticating
        return when (val result = gateway.signInWithGoogle()) {
            is AuthGatewayResult.Success -> {
                persistLastUid(result.data.uid)
                applyUserState(result.data)
                result
            }
            is AuthGatewayResult.Failure -> {
                _sessionState.value = AuthSessionState.Unauthenticated
                result
            }
        }
    }

    suspend fun continueAsGuest(): AuthGatewayResult<AuthUser> {
        _sessionState.value = AuthSessionState.Authenticating
        return when (val result = gateway.signInAnonymously()) {
            is AuthGatewayResult.Success -> {
                persistLastUid(result.data.uid)
                applyUserState(result.data)
                result
            }
            is AuthGatewayResult.Failure -> {
                _sessionState.value = AuthSessionState.RecoverableError(result.error)
                result
            }
        }
    }

    suspend fun sendPasswordReset(email: String): AuthGatewayResult<Unit> {
        AuthValidator.validateEmail(email)?.let { return AuthGatewayResult.Failure(it) }
        return gateway.sendPasswordResetEmail(email.trim())
    }

    suspend fun sendEmailVerification(): AuthGatewayResult<Unit> =
        gateway.sendEmailVerification()

    suspend fun refreshVerificationStatus(): AuthGatewayResult<AuthUser?> {
        return when (val result = gateway.reloadUser()) {
            is AuthGatewayResult.Success -> {
                applyUserState(result.data)
                result
            }
            is AuthGatewayResult.Failure -> result
        }
    }

    suspend fun linkGuestWithEmail(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
    ): AuthGatewayResult<AuthUser> {
        AuthValidator.validateFullName(fullName)?.let { return AuthGatewayResult.Failure(it) }
        AuthValidator.validateEmail(email)?.let { return AuthGatewayResult.Failure(it) }
        AuthValidator.validatePasswordForSignUp(password)?.let { return AuthGatewayResult.Failure(it) }
        AuthValidator.validateConfirmPassword(password, confirmPassword)?.let { return AuthGatewayResult.Failure(it) }

        return when (val result = gateway.linkGuestWithEmail(fullName.trim(), email.trim(), password)) {
            is AuthGatewayResult.Success -> {
                applyUserState(result.data)
                result
            }
            is AuthGatewayResult.Failure -> result
        }
    }

    suspend fun linkGuestWithGoogle(): AuthGatewayResult<AuthUser> {
        return when (val result = gateway.linkGuestWithGoogle()) {
            is AuthGatewayResult.Success -> {
                applyUserState(result.data)
                result
            }
            is AuthGatewayResult.Failure -> result
        }
    }

    suspend fun changePassword(
        currentPassword: String?,
        newPassword: String,
        confirmNewPassword: String,
    ): AuthGatewayResult<Unit> {
        AuthValidator.validatePasswordForSignUp(newPassword)?.let { return AuthGatewayResult.Failure(it) }
        AuthValidator.validateConfirmPassword(newPassword, confirmNewPassword)?.let { return AuthGatewayResult.Failure(it) }
        return gateway.changePassword(currentPassword, newPassword)
    }

    suspend fun deleteAccount(currentPassword: String?): AuthGatewayResult<Unit> {
        return when (val result = gateway.deleteAccount(currentPassword)) {
            is AuthGatewayResult.Success -> {
                database.metadataStore.remove(KEY_LAST_AUTH_UID)
                _sessionState.value = AuthSessionState.Unauthenticated
                result
            }
            is AuthGatewayResult.Failure -> result
        }
    }

    suspend fun signOut(): AuthGatewayResult<Unit> {
        return when (val result = gateway.signOut()) {
            is AuthGatewayResult.Success -> {
                database.metadataStore.remove(KEY_LAST_AUTH_UID)
                _sessionState.value = AuthSessionState.Unauthenticated
                result
            }
            is AuthGatewayResult.Failure -> result
        }
    }

    /**
     * Allows offline local-first entry if anonymous Firebase auth fails while offline.
     */
    fun enterOfflineLocalGuestMode() {
        val localGuest = AuthUser(
            uid = "local_guest",
            isAnonymous = true,
            providers = setOf(AuthProviderType.ANONYMOUS),
        )
        _sessionState.value = AuthSessionState.Anonymous(localGuest)
    }

    private fun applyUserState(user: AuthUser?) {
        _sessionState.value = when {
            user == null -> AuthSessionState.Unauthenticated
            user.isAnonymous -> AuthSessionState.Anonymous(user)
            requireEmailVerification && !user.isEmailVerified -> AuthSessionState.EmailVerificationRequired(user)
            else -> AuthSessionState.Authenticated(user)
        }
    }

    private suspend fun persistLastUid(uid: String) {
        database.metadataStore.put(KEY_LAST_AUTH_UID, uid)
    }
}
