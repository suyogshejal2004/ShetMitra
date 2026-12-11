package com.suyogshejal.shetmitra.core.auth

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.lang.ref.WeakReference
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class AndroidFirebaseAuthGateway(
    activity: Activity,
    private val defaultWebClientId: String,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) : AuthGateway {

    private val activityRef = WeakReference(activity)

    override fun observeCurrentUser(): Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.toAuthUser())
        }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser?.toAuthUser())
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override fun currentUser(): AuthUser? = auth.currentUser?.toAuthUser()

    override suspend fun restoreSession(): AuthGatewayResult<AuthUser?> {
        val existing = auth.currentUser ?: return AuthGatewayResult.Success(null)
        return runAuthCall {
            existing.reload().awaitResult()
            auth.currentUser?.toAuthUser()
        }
    }

    override suspend fun signInWithEmail(email: String, password: String): AuthGatewayResult<AuthUser> =
        runAuthCall {
            val result = auth.signInWithEmailAndPassword(email, password).awaitResult()
            result.user?.toAuthUser() ?: error("USER_NOT_FOUND")
        }

    override suspend fun createAccountWithEmail(
        fullName: String,
        email: String,
        password: String,
    ): AuthGatewayResult<AuthUser> = runAuthCall {
        val result = auth.createUserWithEmailAndPassword(email, password).awaitResult()
        val user = result.user ?: error("USER_NOT_FOUND")
        if (fullName.isNotBlank()) {
            val profile = UserProfileChangeRequest.Builder().setDisplayName(fullName).build()
            user.updateProfile(profile).awaitResult()
        }
        user.reload().awaitResult()
        auth.currentUser?.toAuthUser() ?: user.toAuthUser()
    }

    override suspend fun signInWithGoogle(): AuthGatewayResult<AuthUser> {
        val credResult = requestGoogleCredential()
        if (credResult is AuthGatewayResult.Failure) return credResult
        val credential = (credResult as AuthGatewayResult.Success).data
        return runAuthCall {
            val result = auth.signInWithCredential(credential).awaitResult()
            result.user?.toAuthUser() ?: error("USER_NOT_FOUND")
        }
    }

    override suspend fun signInAnonymously(): AuthGatewayResult<AuthUser> = runAuthCall {
        val result = auth.signInAnonymously().awaitResult()
        result.user?.toAuthUser() ?: error("USER_NOT_FOUND")
    }

    override suspend fun sendPasswordResetEmail(email: String): AuthGatewayResult<Unit> = runAuthCall {
        auth.sendPasswordResetEmail(email).awaitResult()
        Unit
    }

    override suspend fun sendEmailVerification(): AuthGatewayResult<Unit> = runAuthCall {
        val user = auth.currentUser ?: return AuthGatewayResult.Failure(AuthError.SessionExpired)
        user.sendEmailVerification().awaitResult()
        Unit
    }

    override suspend fun reloadUser(): AuthGatewayResult<AuthUser?> = runAuthCall {
        val user = auth.currentUser ?: return AuthGatewayResult.Success(null)
        user.reload().awaitResult()
        auth.currentUser?.toAuthUser()
    }

    override suspend fun linkGuestWithEmail(
        fullName: String,
        email: String,
        password: String,
    ): AuthGatewayResult<AuthUser> = runAuthCall {
        val user = auth.currentUser ?: return AuthGatewayResult.Failure(AuthError.SessionExpired)
        val credential = EmailAuthProvider.getCredential(email, password)
        val result = user.linkWithCredential(credential).awaitResult()
        val linked = result.user ?: user
        if (fullName.isNotBlank()) {
            val profile = UserProfileChangeRequest.Builder().setDisplayName(fullName).build()
            linked.updateProfile(profile).awaitResult()
        }
        linked.toAuthUser()
    }

    override suspend fun linkGuestWithGoogle(): AuthGatewayResult<AuthUser> {
        val user = auth.currentUser ?: return AuthGatewayResult.Failure(AuthError.SessionExpired)
        val credResult = requestGoogleCredential()
        if (credResult is AuthGatewayResult.Failure) return credResult
        val credential = (credResult as AuthGatewayResult.Success).data
        return runAuthCall {
            val result = user.linkWithCredential(credential).awaitResult()
            result.user?.toAuthUser() ?: user.toAuthUser()
        }
    }

    override suspend fun changePassword(currentPassword: String?, newPassword: String): AuthGatewayResult<Unit> =
        runAuthCall {
            val user = auth.currentUser ?: return AuthGatewayResult.Failure(AuthError.SessionExpired)
            val email = user.email
            if (!currentPassword.isNullOrBlank() && !email.isNullOrBlank()) {
                val credential = EmailAuthProvider.getCredential(email, currentPassword)
                user.reauthenticate(credential).awaitResult()
            }
            user.updatePassword(newPassword).awaitResult()
            Unit
        }

    override suspend fun deleteAccount(currentPassword: String?): AuthGatewayResult<Unit> = runAuthCall {
        val user = auth.currentUser ?: return AuthGatewayResult.Failure(AuthError.SessionExpired)
        val email = user.email
        if (!currentPassword.isNullOrBlank() && !email.isNullOrBlank()) {
            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential).awaitResult()
        }
        user.delete().awaitResult()
        Unit
    }

    override suspend fun signOut(): AuthGatewayResult<Unit> = runAuthCall {
        auth.signOut()
        Unit
    }

    private suspend fun requestGoogleCredential(): AuthGatewayResult<AuthCredential> {
        val activity = activityRef.get()
            ?: return AuthGatewayResult.Failure(AuthError.ConfigurationError)
        if (defaultWebClientId.isBlank()) {
            return AuthGatewayResult.Failure(AuthError.ConfigurationError)
        }
        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(defaultWebClientId)
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val manager = CredentialManager.create(activity)
            val response = manager.getCredential(activity, request)
            val cred = response.credential
            if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                AuthGatewayResult.Success(GoogleAuthProvider.getCredential(googleCred.idToken, null))
            } else {
                AuthGatewayResult.Failure(AuthError.GoogleSignInFailed)
            }
        } catch (_: GetCredentialCancellationException) {
            AuthGatewayResult.Failure(AuthError.CancelledByUser)
        } catch (e: GetCredentialException) {
            val msg = e.message.orEmpty().lowercase()
            if ("network" in msg) {
                AuthGatewayResult.Failure(AuthError.NetworkUnavailable)
            } else {
                AuthGatewayResult.Failure(AuthError.GoogleSignInFailed)
            }
        } catch (_: Throwable) {
            AuthGatewayResult.Failure(AuthError.GoogleSignInFailed)
        }
    }

    private inline fun <T> runAuthCall(block: () -> T): AuthGatewayResult<T> {
        return try {
            AuthGatewayResult.Success(block())
        } catch (e: FirebaseAuthException) {
            AuthGatewayResult.Failure(mapFirebaseAuthErrorCode(e.errorCode, e.message))
        } catch (_: FirebaseNetworkException) {
            AuthGatewayResult.Failure(AuthError.NetworkUnavailable)
        } catch (t: Throwable) {
            AuthGatewayResult.Failure(mapFirebaseAuthErrorCode(null, t.message))
        }
    }

    private fun FirebaseUser.toAuthUser(): AuthUser {
        val providerSet = providerData.mapNotNull { info ->
            when (info.providerId) {
                "password" -> AuthProviderType.EMAIL_PASSWORD
                "google.com" -> AuthProviderType.GOOGLE
                "firebase" -> if (isAnonymous) AuthProviderType.ANONYMOUS else null
                else -> null
            }
        }.toMutableSet()
        if (isAnonymous) providerSet += AuthProviderType.ANONYMOUS
        return AuthUser(
            uid = uid,
            email = email,
            displayName = displayName,
            isAnonymous = isAnonymous,
            isEmailVerified = isEmailVerified,
            providers = providerSet,
        )
    }
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result -> cont.resume(result) }
    addOnFailureListener { exception -> cont.resumeWithException(exception) }
    addOnCanceledListener { cont.cancel() }
}

actual fun createPlatformAuthGateway(): AuthGateway = UnconfiguredAuthGateway()
