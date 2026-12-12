package com.suyogshejal.shetmitra.features.auth

import com.suyogshejal.shetmitra.core.auth.AuthError
import com.suyogshejal.shetmitra.core.auth.AuthGateway
import com.suyogshejal.shetmitra.core.auth.AuthGatewayResult
import com.suyogshejal.shetmitra.core.auth.AuthProviderType
import com.suyogshejal.shetmitra.core.auth.AuthRepository
import com.suyogshejal.shetmitra.core.auth.AuthSessionState
import com.suyogshejal.shetmitra.core.auth.AuthUser
import com.suyogshejal.shetmitra.core.auth.AuthValidator
import com.suyogshejal.shetmitra.core.auth.mapFirebaseAuthErrorCode
import com.suyogshejal.shetmitra.core.common.DispatcherProvider
import com.suyogshejal.shetmitra.core.database.AppDatabaseFoundation
import com.suyogshejal.shetmitra.core.database.AppMetadataStore
import com.suyogshejal.shetmitra.core.database.DatabaseConfig
import com.suyogshejal.shetmitra.core.database.FarmStore
import com.suyogshejal.shetmitra.core.database.InMemoryAppMetadataStore
import com.suyogshejal.shetmitra.core.database.InMemoryFarmStore
import com.suyogshejal.shetmitra.core.database.InMemoryPendingOperationStore
import com.suyogshejal.shetmitra.core.database.MutexTransactionRunner
import com.suyogshejal.shetmitra.core.database.PendingOperationStore
import com.suyogshejal.shetmitra.core.database.TransactionRunner
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class AuthTestDispatchers : DispatcherProvider {
    override val main: CoroutineDispatcher = Dispatchers.Unconfined
    override val io: CoroutineDispatcher = Dispatchers.Unconfined
    override val default: CoroutineDispatcher = Dispatchers.Unconfined
}

private class FakeDatabase : AppDatabaseFoundation {
    override val config: DatabaseConfig = DatabaseConfig()
    override val transactionRunner: TransactionRunner = MutexTransactionRunner()
    override val metadataStore: AppMetadataStore = InMemoryAppMetadataStore()
    override val pendingOperationStore: PendingOperationStore = InMemoryPendingOperationStore()
    override val farmStore: FarmStore = InMemoryFarmStore()
}

private class FakeAuthGateway(
    initialUser: AuthUser? = null,
) : AuthGateway {
    private val userFlow = MutableStateFlow(initialUser)
    var nextError: AuthError? = null
    var resetCalledForEmail: String? = null
    var changePasswordCalled = false
    var deleteCalled = false

    override fun observeCurrentUser(): Flow<AuthUser?> = userFlow.asStateFlow()
    override fun currentUser(): AuthUser? = userFlow.value

    override suspend fun restoreSession(): AuthGatewayResult<AuthUser?> {
        nextError?.let { return AuthGatewayResult.Failure(it) }
        return AuthGatewayResult.Success(userFlow.value)
    }

    override suspend fun signInWithEmail(email: String, password: String): AuthGatewayResult<AuthUser> {
        nextError?.let { return AuthGatewayResult.Failure(it) }
        val user = AuthUser(uid = "uid-email-1", email = email, isEmailVerified = true, providers = setOf(AuthProviderType.EMAIL_PASSWORD))
        userFlow.value = user
        return AuthGatewayResult.Success(user)
    }

    override suspend fun createAccountWithEmail(fullName: String, email: String, password: String): AuthGatewayResult<AuthUser> {
        nextError?.let { return AuthGatewayResult.Failure(it) }
        val user = AuthUser(uid = "uid-new-1", email = email, displayName = fullName, isEmailVerified = false, providers = setOf(AuthProviderType.EMAIL_PASSWORD))
        userFlow.value = user
        return AuthGatewayResult.Success(user)
    }

    override suspend fun signInWithGoogle(): AuthGatewayResult<AuthUser> {
        nextError?.let { return AuthGatewayResult.Failure(it) }
        val user = AuthUser(uid = "uid-google-1", email = "farmer@gmail.com", isEmailVerified = true, providers = setOf(AuthProviderType.GOOGLE))
        userFlow.value = user
        return AuthGatewayResult.Success(user)
    }

    override suspend fun signInAnonymously(): AuthGatewayResult<AuthUser> {
        nextError?.let { return AuthGatewayResult.Failure(it) }
        val guest = AuthUser(uid = "uid-guest-99", isAnonymous = true, providers = setOf(AuthProviderType.ANONYMOUS))
        userFlow.value = guest
        return AuthGatewayResult.Success(guest)
    }

    override suspend fun sendPasswordResetEmail(email: String): AuthGatewayResult<Unit> {
        nextError?.let { return AuthGatewayResult.Failure(it) }
        resetCalledForEmail = email
        return AuthGatewayResult.Success(Unit)
    }

    override suspend fun sendEmailVerification(): AuthGatewayResult<Unit> {
        nextError?.let { return AuthGatewayResult.Failure(it) }
        return AuthGatewayResult.Success(Unit)
    }

    override suspend fun reloadUser(): AuthGatewayResult<AuthUser?> {
        nextError?.let { return AuthGatewayResult.Failure(it) }
        val current = userFlow.value?.copy(isEmailVerified = true)
        userFlow.value = current
        return AuthGatewayResult.Success(current)
    }

    override suspend fun linkGuestWithEmail(fullName: String, email: String, password: String): AuthGatewayResult<AuthUser> {
        nextError?.let { return AuthGatewayResult.Failure(it) }
        val existingUid = userFlow.value?.uid ?: "uid-guest-99"
        val upgraded = AuthUser(
            uid = existingUid,
            email = email,
            displayName = fullName,
            isAnonymous = false,
            isEmailVerified = false,
            providers = setOf(AuthProviderType.EMAIL_PASSWORD),
        )
        userFlow.value = upgraded
        return AuthGatewayResult.Success(upgraded)
    }

    override suspend fun linkGuestWithGoogle(): AuthGatewayResult<AuthUser> {
        nextError?.let { return AuthGatewayResult.Failure(it) }
        val existingUid = userFlow.value?.uid ?: "uid-guest-99"
        val upgraded = AuthUser(
            uid = existingUid,
            email = "linked@gmail.com",
            isAnonymous = false,
            isEmailVerified = true,
            providers = setOf(AuthProviderType.GOOGLE),
        )
        userFlow.value = upgraded
        return AuthGatewayResult.Success(upgraded)
    }

    override suspend fun changePassword(currentPassword: String?, newPassword: String): AuthGatewayResult<Unit> {
        nextError?.let { return AuthGatewayResult.Failure(it) }
        changePasswordCalled = true
        return AuthGatewayResult.Success(Unit)
    }

    override suspend fun deleteAccount(currentPassword: String?): AuthGatewayResult<Unit> {
        nextError?.let { return AuthGatewayResult.Failure(it) }
        deleteCalled = true
        userFlow.value = null
        return AuthGatewayResult.Success(Unit)
    }

    override suspend fun signOut(): AuthGatewayResult<Unit> {
        userFlow.value = null
        return AuthGatewayResult.Success(Unit)
    }
}

class AuthSystemTest {
    @Test
    fun validatorRejectsInvalidCredentialsAndAcceptsValidOnes() {
        assertEquals(AuthError.InvalidEmail, AuthValidator.validateEmail("bad-email"))
        assertNull(AuthValidator.validateEmail("farmer@example.com"))
        assertEquals(AuthError.WeakPassword, AuthValidator.validatePasswordForSignUp("abc"))
        assertNull(AuthValidator.validatePasswordForSignUp("Farm2026"))
        assertEquals(AuthError.PasswordMismatch, AuthValidator.validateConfirmPassword("Farm2026", "Other2026"))
        assertEquals(AuthError.EmptyName, AuthValidator.validateFullName(" "))
    }

    @Test
    fun mapsAndroidAndIosFirebaseErrorCodesAccurately() {
        assertEquals(AuthError.InvalidEmail, mapFirebaseAuthErrorCode("ERROR_INVALID_EMAIL"))
        assertEquals(AuthError.WrongPassword, mapFirebaseAuthErrorCode("17009"))
        assertEquals(AuthError.EmailAlreadyInUse, mapFirebaseAuthErrorCode("ERROR_EMAIL_ALREADY_IN_USE"))
        assertEquals(AuthError.CredentialAlreadyInUse, mapFirebaseAuthErrorCode("17025"))
        assertEquals(AuthError.AccountCollision, mapFirebaseAuthErrorCode("ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL"))
        assertEquals(AuthError.ReauthenticationRequired, mapFirebaseAuthErrorCode("ERROR_REQUIRES_RECENT_LOGIN"))
        assertEquals(AuthError.NetworkUnavailable, mapFirebaseAuthErrorCode("ERROR_NETWORK_REQUEST_FAILED"))
        assertEquals(AuthError.CancelledByUser, mapFirebaseAuthErrorCode(null, "User canceled"))
    }

    @Test
    fun onboardingPersistsAndSessionRestoresStraightToMainApp() = runBlocking {
        val db = FakeDatabase()
        val gateway = FakeAuthGateway(initialUser = null)
        val repo = AuthRepository(gateway, db)
        val vm = AuthViewModel(repo, AuthTestDispatchers())

        assertEquals(AppRoute.ONBOARDING, vm.state.value.route)

        vm.onEvent(AuthUiEvent.CompleteOnboarding)
        assertEquals(AppRoute.LOGIN, vm.state.value.route)
        assertTrue(repo.isOnboardingCompleted())

        // Restart with existing authenticated user -> skips onboarding and login
        val signedInGateway = FakeAuthGateway(
            initialUser = AuthUser("uid-1", "suyog@farm.in", isEmailVerified = true)
        )
        val vmRestarted = AuthViewModel(AuthRepository(signedInGateway, db), AuthTestDispatchers())
        assertEquals(AppRoute.MAIN_APP, vmRestarted.state.value.route)
        assertTrue(vmRestarted.state.value.sessionState is AuthSessionState.Authenticated)
    }

    @Test
    fun guestAccessCreatesAnonymousSessionAndPreservesUidOnUpgrade() = runBlocking {
        val db = FakeDatabase()
        val gateway = FakeAuthGateway()
        val repo = AuthRepository(gateway, db)
        val vm = AuthViewModel(repo, AuthTestDispatchers())

        vm.onEvent(AuthUiEvent.CompleteOnboarding)
        vm.onEvent(AuthUiEvent.ContinueAsGuest)

        assertEquals(AppRoute.MAIN_APP, vm.state.value.route)
        val guestState = vm.state.value.sessionState as AuthSessionState.Anonymous
        assertEquals("uid-guest-99", guestState.user.uid)

        // Upgrade guest to permanent Google account -> UID must remain "uid-guest-99"
        vm.onEvent(AuthUiEvent.LinkGuestGoogle)
        val linkedState = vm.state.value.sessionState as AuthSessionState.Authenticated
        assertEquals("uid-guest-99", linkedState.user.uid)
        assertEquals(false, linkedState.user.isAnonymous)
    }

    @Test
    fun offlineGuestFallbackWorksWhenAnonymousAuthFails() = runBlocking {
        val db = FakeDatabase()
        val gateway = FakeAuthGateway().apply { nextError = AuthError.NetworkUnavailable }
        val repo = AuthRepository(gateway, db)
        val vm = AuthViewModel(repo, AuthTestDispatchers())

        vm.onEvent(AuthUiEvent.CompleteOnboarding)
        vm.onEvent(AuthUiEvent.ContinueAsGuest)

        assertTrue(vm.state.value.showGuestOfflineFallback)
        assertEquals(AuthError.NetworkUnavailable, vm.state.value.bannerError)

        vm.onEvent(AuthUiEvent.EnterOfflineGuestMode)
        assertEquals(AppRoute.MAIN_APP, vm.state.value.route)
        assertTrue(vm.state.value.sessionState is AuthSessionState.Anonymous)
    }

    @Test
    fun googleCancellationDoesNotShowErrorBannerAndPasswordResetSucceeds() = runBlocking {
        val db = FakeDatabase()
        val gateway = FakeAuthGateway().apply { nextError = AuthError.CancelledByUser }
        val vm = AuthViewModel(AuthRepository(gateway, db), AuthTestDispatchers())

        vm.onEvent(AuthUiEvent.CompleteOnboarding)
        vm.onEvent(AuthUiEvent.SubmitGoogleSignIn)
        assertNull(vm.state.value.bannerError)

        gateway.nextError = null
        vm.onEvent(AuthUiEvent.Navigate(AppRoute.FORGOT_PASSWORD))
        vm.onEvent(AuthUiEvent.UpdateEmail("farmer@example.com"))
        vm.onEvent(AuthUiEvent.SubmitPasswordReset)
        assertEquals("farmer@example.com", vm.state.value.resetEmailSentTo)
        assertEquals("farmer@example.com", gateway.resetCalledForEmail)
    }

    @Test
    fun changePasswordSignOutAndDeleteAccountUpdateSessionCleanly() = runBlocking {
        val db = FakeDatabase()
        val gateway = FakeAuthGateway(
            initialUser = AuthUser("uid-1", "suyog@farm.in", isEmailVerified = true)
        )
        val vm = AuthViewModel(AuthRepository(gateway, db), AuthTestDispatchers())
        assertEquals(AppRoute.MAIN_APP, vm.state.value.route)

        vm.onEvent(AuthUiEvent.ChangePassword("OldPass123", "NewPass123", "NewPass123"))
        assertTrue(gateway.changePasswordCalled)
        assertTrue(vm.state.value.passwordUpdated)

        vm.onEvent(AuthUiEvent.DeleteAccount(null))
        assertTrue(gateway.deleteCalled)
        assertEquals(AppRoute.LOGIN, vm.state.value.route)
        assertEquals(AuthSessionState.Unauthenticated, vm.state.value.sessionState)
        assertNotNull(vm.state.value)
        Unit
    }

    @Test
    fun backStackTracksAndPopsRoutes() = runBlocking {
        val db = FakeDatabase()
        val gateway = FakeAuthGateway(
            initialUser = AuthUser("uid-1", "suyog@farm.in", isEmailVerified = true)
        )
        val vm = AuthViewModel(AuthRepository(gateway, db), AuthTestDispatchers())
        assertEquals(AppRoute.MAIN_APP, vm.state.value.route)
        assertEquals(emptyList<AppRoute>(), vm.state.value.backStack)

        vm.onEvent(AuthUiEvent.Navigate(AppRoute.CROP_WORKSPACE))
        vm.onEvent(AuthUiEvent.Navigate(AppRoute.FERTILIZER_PREVIEW))
        vm.onEvent(AuthUiEvent.Navigate(AppRoute.FERTILIZER_ENTRY))
        assertEquals(AppRoute.FERTILIZER_ENTRY, vm.state.value.route)
        assertEquals(
            listOf(AppRoute.MAIN_APP, AppRoute.CROP_WORKSPACE, AppRoute.FERTILIZER_PREVIEW),
            vm.state.value.backStack,
        )

        vm.onEvent(AuthUiEvent.NavigateBack)
        assertEquals(AppRoute.FERTILIZER_PREVIEW, vm.state.value.route)
        assertEquals(listOf(AppRoute.MAIN_APP, AppRoute.CROP_WORKSPACE), vm.state.value.backStack)

        vm.onEvent(AuthUiEvent.NavigateBack)
        assertEquals(AppRoute.CROP_WORKSPACE, vm.state.value.route)
        assertEquals(listOf(AppRoute.MAIN_APP), vm.state.value.backStack)

        vm.onEvent(AuthUiEvent.NavigateBack)
        assertEquals(AppRoute.MAIN_APP, vm.state.value.route)
        assertEquals(emptyList<AppRoute>(), vm.state.value.backStack)

        vm.onEvent(AuthUiEvent.Navigate(AppRoute.CROP_WORKSPACE))
        vm.onEvent(AuthUiEvent.Navigate(AppRoute.SPRAY_PREVIEW))
        vm.onEvent(AuthUiEvent.Navigate(AppRoute.SPRAY_ENTRY))
        assertEquals(AppRoute.SPRAY_ENTRY, vm.state.value.route)
        vm.onEvent(AuthUiEvent.NavigateBack)
        assertEquals(AppRoute.SPRAY_PREVIEW, vm.state.value.route)
        vm.onEvent(AuthUiEvent.NavigateBack)
        assertEquals(AppRoute.CROP_WORKSPACE, vm.state.value.route)
        Unit
    }
}
