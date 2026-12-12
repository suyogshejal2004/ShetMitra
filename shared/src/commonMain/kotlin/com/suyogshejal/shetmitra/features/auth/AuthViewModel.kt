package com.suyogshejal.shetmitra.features.auth

import com.suyogshejal.shetmitra.core.auth.AuthError
import com.suyogshejal.shetmitra.core.auth.AuthGatewayResult
import com.suyogshejal.shetmitra.core.auth.AuthRepository
import com.suyogshejal.shetmitra.core.auth.AuthSessionState
import com.suyogshejal.shetmitra.core.auth.AuthValidator
import com.suyogshejal.shetmitra.core.common.BaseViewModel
import com.suyogshejal.shetmitra.core.common.DispatcherProvider
import com.suyogshejal.shetmitra.core.common.createDispatcherProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

enum class AppRoute {
    SPLASH,
    ONBOARDING,
    LOGIN,
    CREATE_ACCOUNT,
    FORGOT_PASSWORD,
    EMAIL_VERIFICATION,
    MAIN_APP,
    ADD_CROP_WIZARD,
    FARM_LIST,
    FARM_DETAIL,
    CROP_WORKSPACE,
    FERTILIZER_PREVIEW,
    FERTILIZER_ENTRY,
    SPRAY_PREVIEW,
    SPRAY_ENTRY,
    IRRIGATION_PREVIEW,
    IRRIGATION_ENTRY,
    EXPENSE_HISTORY,
    EXPENSE_PREVIEW,
    EXPENSE_ENTRY,
    SEASON_COMPARISON,
    COMPONENT_SHOWCASE,
    RESPONSIVE_SHOWCASE,
}

data class AuthUiState(
    val route: AppRoute = AppRoute.SPLASH,
    val backStack: List<AppRoute> = emptyList(),
    val sessionState: AuthSessionState = AuthSessionState.Initializing,
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val acceptedTerms: Boolean = false,
    val termsError: Boolean = false,
    val nameError: AuthError? = null,
    val emailError: AuthError? = null,
    val passwordError: AuthError? = null,
    val confirmPasswordError: AuthError? = null,
    val bannerError: AuthError? = null,
    val isSubmitting: Boolean = false,
    val resetEmailSentTo: String? = null,
    val resetCooldownSeconds: Int = 0,
    val verificationResent: Boolean = false,
    val passwordUpdated: Boolean = false,
    val showGuestOfflineFallback: Boolean = false,
)

sealed interface AuthUiEvent {
    data object Initialize : AuthUiEvent
    data object CompleteOnboarding : AuthUiEvent
    data class Navigate(val route: AppRoute) : AuthUiEvent
    data object NavigateBack : AuthUiEvent
    data class UpdateFullName(val value: String) : AuthUiEvent
    data class UpdateEmail(val value: String) : AuthUiEvent
    data class UpdatePassword(val value: String) : AuthUiEvent
    data class UpdateConfirmPassword(val value: String) : AuthUiEvent
    data class ToggleTerms(val accepted: Boolean) : AuthUiEvent
    data object SubmitSignIn : AuthUiEvent
    data object SubmitCreateAccount : AuthUiEvent
    data object SubmitGoogleSignIn : AuthUiEvent
    data object ContinueAsGuest : AuthUiEvent
    data object EnterOfflineGuestMode : AuthUiEvent
    data object SubmitPasswordReset : AuthUiEvent
    data object ResendVerification : AuthUiEvent
    data object RefreshVerification : AuthUiEvent
    data class LinkGuestEmail(
        val fullName: String,
        val email: String,
        val password: String,
        val confirmPassword: String,
    ) : AuthUiEvent
    data object LinkGuestGoogle : AuthUiEvent
    data class ChangePassword(
        val currentPassword: String?,
        val newPassword: String,
        val confirmNewPassword: String,
    ) : AuthUiEvent
    data class DeleteAccount(val currentPassword: String?) : AuthUiEvent
    data object SignOut : AuthUiEvent
    data object ClearMessages : AuthUiEvent
}

sealed interface AuthUiEffect

class AuthViewModel(
    private val repository: AuthRepository,
    dispatchers: DispatcherProvider = createDispatcherProvider(),
) : BaseViewModel<AuthUiState, AuthUiEvent, AuthUiEffect>(
    initialState = AuthUiState(),
    dispatchers = dispatchers,
) {
    private var cooldownJob: Job? = null
    private var initialized = false

    init {
        onEvent(AuthUiEvent.Initialize)
    }

    override fun onEvent(event: AuthUiEvent) {
        when (event) {
            AuthUiEvent.Initialize -> initializeSession()
            AuthUiEvent.CompleteOnboarding -> completeOnboarding()
            is AuthUiEvent.Navigate -> navigateTo(event.route)
            AuthUiEvent.NavigateBack -> navigateBack()
            is AuthUiEvent.UpdateFullName -> updateState { copy(fullName = event.value, nameError = null, bannerError = null) }
            is AuthUiEvent.UpdateEmail -> updateState { copy(email = event.value, emailError = null, bannerError = null) }
            is AuthUiEvent.UpdatePassword -> updateState { copy(password = event.value, passwordError = null, bannerError = null) }
            is AuthUiEvent.UpdateConfirmPassword -> updateState { copy(confirmPassword = event.value, confirmPasswordError = null, bannerError = null) }
            is AuthUiEvent.ToggleTerms -> updateState { copy(acceptedTerms = event.accepted, termsError = false) }
            AuthUiEvent.SubmitSignIn -> submitSignIn()
            AuthUiEvent.SubmitCreateAccount -> submitCreateAccount()
            AuthUiEvent.SubmitGoogleSignIn -> submitGoogleSignIn()
            AuthUiEvent.ContinueAsGuest -> continueAsGuest()
            AuthUiEvent.EnterOfflineGuestMode -> enterOfflineGuestMode()
            AuthUiEvent.SubmitPasswordReset -> submitPasswordReset()
            AuthUiEvent.ResendVerification -> resendVerification()
            AuthUiEvent.RefreshVerification -> refreshVerification()
            is AuthUiEvent.LinkGuestEmail -> linkGuestEmail(event)
            AuthUiEvent.LinkGuestGoogle -> linkGuestGoogle()
            is AuthUiEvent.ChangePassword -> changePassword(event)
            is AuthUiEvent.DeleteAccount -> deleteAccount(event.currentPassword)
            AuthUiEvent.SignOut -> signOut()
            AuthUiEvent.ClearMessages -> updateState { copy(bannerError = null, verificationResent = false, passwordUpdated = false) }
        }
    }

    private fun initializeSession() {
        if (initialized && state.value.route != AppRoute.SPLASH) return
        initialized = true
        launchSafely {
            updateState { copy(sessionState = AuthSessionState.Initializing, bannerError = null) }
            val onboardingDone = repository.initialize()
            val session = repository.sessionState.value
            val targetRoute = when (session) {
                is AuthSessionState.Authenticated,
                is AuthSessionState.Anonymous -> AppRoute.MAIN_APP
                is AuthSessionState.EmailVerificationRequired -> AppRoute.EMAIL_VERIFICATION
                is AuthSessionState.RecoverableError -> AppRoute.SPLASH
                else -> if (onboardingDone) AppRoute.LOGIN else AppRoute.ONBOARDING
            }
            updateState {
                copy(
                    sessionState = session,
                    route = targetRoute,
                    backStack = emptyList(),
                    bannerError = (session as? AuthSessionState.RecoverableError)?.error,
                )
            }
        }
    }

    private fun completeOnboarding() {
        launchSafely {
            repository.markOnboardingCompleted()
            updateState { copy(route = AppRoute.LOGIN, backStack = emptyList(), bannerError = null) }
        }
    }

    private fun navigateTo(target: AppRoute) {
        updateState {
            if (route == target) return@updateState this
            val nextStack = when {
                target == AppRoute.MAIN_APP || target == AppRoute.LOGIN -> emptyList()
                target in backStack -> backStack.take(backStack.indexOf(target))
                route == AppRoute.SPLASH || route == AppRoute.ONBOARDING -> backStack
                else -> backStack + route
            }
            copy(
                route = target,
                backStack = nextStack,
                bannerError = null,
                nameError = null,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null,
                termsError = false,
                showGuestOfflineFallback = false,
                passwordUpdated = false,
            )
        }
    }

    private fun navigateBack() {
        updateState {
            val (previousRoute, remainingStack) = if (backStack.isNotEmpty()) {
                backStack.last() to backStack.dropLast(1)
            } else {
                val fallback = when (route) {
                    AppRoute.CREATE_ACCOUNT,
                    AppRoute.FORGOT_PASSWORD -> AppRoute.LOGIN
                    AppRoute.FERTILIZER_PREVIEW -> AppRoute.CROP_WORKSPACE
                    AppRoute.FERTILIZER_ENTRY,
                    AppRoute.SPRAY_PREVIEW,
                    AppRoute.SPRAY_ENTRY,
                    AppRoute.IRRIGATION_PREVIEW,
                    AppRoute.IRRIGATION_ENTRY,
                    AppRoute.EXPENSE_PREVIEW,
                    AppRoute.EXPENSE_ENTRY,
                    AppRoute.SEASON_COMPARISON -> AppRoute.CROP_WORKSPACE
                    AppRoute.EXPENSE_HISTORY,
                    AppRoute.ADD_CROP_WIZARD,
                    AppRoute.FARM_LIST,
                    AppRoute.FARM_DETAIL,
                    AppRoute.CROP_WORKSPACE,
                    AppRoute.COMPONENT_SHOWCASE,
                    AppRoute.RESPONSIVE_SHOWCASE -> AppRoute.MAIN_APP
                    AppRoute.SPLASH,
                    AppRoute.ONBOARDING,
                    AppRoute.LOGIN,
                    AppRoute.EMAIL_VERIFICATION,
                    AppRoute.MAIN_APP -> null
                } ?: return@updateState this
                fallback to emptyList()
            }
            copy(
                route = previousRoute,
                backStack = remainingStack,
                bannerError = null,
                nameError = null,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null,
                termsError = false,
                showGuestOfflineFallback = false,
                passwordUpdated = false,
            )
        }
    }

    private fun submitSignIn() {
        val current = state.value
        if (current.isSubmitting) return

        val emailErr = AuthValidator.validateEmail(current.email)
        val passErr = AuthValidator.validatePasswordForSignIn(current.password)
        if (emailErr != null || passErr != null) {
            updateState { copy(emailError = emailErr, passwordError = passErr) }
            return
        }

        launchSafely {
            updateState { copy(isSubmitting = true, bannerError = null) }
            when (val res = repository.signInWithEmail(current.email, current.password)) {
                is AuthGatewayResult.Success -> routeAfterAuth()
                is AuthGatewayResult.Failure -> updateState {
                    copy(
                        isSubmitting = false,
                        sessionState = repository.sessionState.value,
                        bannerError = res.error,
                    )
                }
            }
        }
    }

    private fun submitCreateAccount() {
        val current = state.value
        if (current.isSubmitting) return

        val nameErr = AuthValidator.validateFullName(current.fullName)
        val emailErr = AuthValidator.validateEmail(current.email)
        val passErr = AuthValidator.validatePasswordForSignUp(current.password)
        val confirmErr = AuthValidator.validateConfirmPassword(current.password, current.confirmPassword)
        val termsErr = !current.acceptedTerms

        if (nameErr != null || emailErr != null || passErr != null || confirmErr != null || termsErr) {
            updateState {
                copy(
                    nameError = nameErr,
                    emailError = emailErr,
                    passwordError = passErr,
                    confirmPasswordError = confirmErr,
                    termsError = termsErr,
                )
            }
            return
        }

        launchSafely {
            updateState { copy(isSubmitting = true, bannerError = null) }
            when (val res = repository.createAccount(current.fullName, current.email, current.password, current.confirmPassword)) {
                is AuthGatewayResult.Success -> routeAfterAuth()
                is AuthGatewayResult.Failure -> updateState {
                    copy(
                        isSubmitting = false,
                        sessionState = repository.sessionState.value,
                        bannerError = res.error,
                    )
                }
            }
        }
    }

    private fun submitGoogleSignIn() {
        if (state.value.isSubmitting) return
        launchSafely {
            updateState { copy(isSubmitting = true, bannerError = null) }
            when (val res = repository.signInWithGoogle()) {
                is AuthGatewayResult.Success -> routeAfterAuth()
                is AuthGatewayResult.Failure -> updateState {
                    copy(
                        isSubmitting = false,
                        sessionState = repository.sessionState.value,
                        bannerError = if (res.error.isCancellation) null else res.error,
                    )
                }
            }
        }
    }

    private fun continueAsGuest() {
        if (state.value.isSubmitting) return
        launchSafely {
            repository.markOnboardingCompleted()
            updateState { copy(isSubmitting = true, bannerError = null, showGuestOfflineFallback = false) }
            when (val res = repository.continueAsGuest()) {
                is AuthGatewayResult.Success -> routeAfterAuth()
                is AuthGatewayResult.Failure -> updateState {
                    copy(
                        isSubmitting = false,
                        sessionState = repository.sessionState.value,
                        bannerError = res.error,
                        showGuestOfflineFallback = true,
                    )
                }
            }
        }
    }

    private fun enterOfflineGuestMode() {
        repository.enterOfflineLocalGuestMode()
        updateState {
            copy(
                isSubmitting = false,
                sessionState = repository.sessionState.value,
                bannerError = null,
                showGuestOfflineFallback = false,
                route = AppRoute.MAIN_APP,
                backStack = emptyList(),
            )
        }
    }

    private fun submitPasswordReset() {
        val current = state.value
        if (current.isSubmitting || current.resetCooldownSeconds > 0) return

        val emailErr = AuthValidator.validateEmail(current.email)
        if (emailErr != null) {
            updateState { copy(emailError = emailErr) }
            return
        }

        launchSafely {
            updateState { copy(isSubmitting = true, bannerError = null) }
            when (val res = repository.sendPasswordReset(current.email)) {
                is AuthGatewayResult.Success -> {
                    updateState {
                        copy(
                            isSubmitting = false,
                            resetEmailSentTo = current.email.trim(),
                            bannerError = null,
                        )
                    }
                    startResetCooldown()
                }
                is AuthGatewayResult.Failure -> updateState {
                    copy(isSubmitting = false, bannerError = res.error)
                }
            }
        }
    }

    private fun startResetCooldown() {
        cooldownJob?.cancel()
        cooldownJob = launchSafely {
            for (sec in 30 downTo 1) {
                updateState { copy(resetCooldownSeconds = sec) }
                delay(1_000L)
            }
            updateState { copy(resetCooldownSeconds = 0) }
        }
    }

    private fun resendVerification() {
        if (state.value.isSubmitting) return
        launchSafely {
            updateState { copy(isSubmitting = true, bannerError = null, verificationResent = false) }
            when (val res = repository.sendEmailVerification()) {
                is AuthGatewayResult.Success -> updateState {
                    copy(isSubmitting = false, verificationResent = true)
                }
                is AuthGatewayResult.Failure -> updateState {
                    copy(isSubmitting = false, bannerError = res.error)
                }
            }
        }
    }

    private fun refreshVerification() {
        if (state.value.isSubmitting) return
        launchSafely {
            updateState { copy(isSubmitting = true, bannerError = null) }
            when (val res = repository.refreshVerificationStatus()) {
                is AuthGatewayResult.Success -> routeAfterAuth()
                is AuthGatewayResult.Failure -> updateState {
                    copy(isSubmitting = false, bannerError = res.error)
                }
            }
        }
    }

    private fun linkGuestEmail(event: AuthUiEvent.LinkGuestEmail) {
        if (state.value.isSubmitting) return
        launchSafely {
            updateState { copy(isSubmitting = true, bannerError = null) }
            when (val res = repository.linkGuestWithEmail(event.fullName, event.email, event.password, event.confirmPassword)) {
                is AuthGatewayResult.Success -> updateState {
                    copy(isSubmitting = false, sessionState = repository.sessionState.value, bannerError = null)
                }
                is AuthGatewayResult.Failure -> updateState {
                    copy(isSubmitting = false, bannerError = res.error)
                }
            }
        }
    }

    private fun linkGuestGoogle() {
        if (state.value.isSubmitting) return
        launchSafely {
            updateState { copy(isSubmitting = true, bannerError = null) }
            when (val res = repository.linkGuestWithGoogle()) {
                is AuthGatewayResult.Success -> updateState {
                    copy(isSubmitting = false, sessionState = repository.sessionState.value, bannerError = null)
                }
                is AuthGatewayResult.Failure -> updateState {
                    copy(
                        isSubmitting = false,
                        bannerError = if (res.error.isCancellation) null else res.error,
                    )
                }
            }
        }
    }

    private fun changePassword(event: AuthUiEvent.ChangePassword) {
        if (state.value.isSubmitting) return
        launchSafely {
            updateState { copy(isSubmitting = true, bannerError = null, passwordUpdated = false) }
            when (val res = repository.changePassword(event.currentPassword, event.newPassword, event.confirmNewPassword)) {
                is AuthGatewayResult.Success -> updateState {
                    copy(isSubmitting = false, passwordUpdated = true)
                }
                is AuthGatewayResult.Failure -> updateState {
                    copy(isSubmitting = false, bannerError = res.error)
                }
            }
        }
    }

    private fun deleteAccount(currentPassword: String?) {
        if (state.value.isSubmitting) return
        launchSafely {
            updateState { copy(isSubmitting = true, bannerError = null) }
            when (val res = repository.deleteAccount(currentPassword)) {
                is AuthGatewayResult.Success -> updateState {
                    copy(
                        isSubmitting = false,
                        sessionState = AuthSessionState.Unauthenticated,
                        route = AppRoute.LOGIN,
                        backStack = emptyList(),
                        password = "",
                        confirmPassword = "",
                    )
                }
                is AuthGatewayResult.Failure -> updateState {
                    copy(isSubmitting = false, bannerError = res.error)
                }
            }
        }
    }

    private fun signOut() {
        launchSafely {
            updateState { copy(isSubmitting = true, bannerError = null) }
            repository.signOut()
            updateState {
                copy(
                    isSubmitting = false,
                    sessionState = AuthSessionState.Unauthenticated,
                    route = AppRoute.LOGIN,
                    backStack = emptyList(),
                    password = "",
                    confirmPassword = "",
                )
            }
        }
    }

    private fun routeAfterAuth() {
        val session = repository.sessionState.value
        val nextRoute = when (session) {
            is AuthSessionState.Authenticated,
            is AuthSessionState.Anonymous -> AppRoute.MAIN_APP
            is AuthSessionState.EmailVerificationRequired -> AppRoute.EMAIL_VERIFICATION
            else -> AppRoute.LOGIN
        }
        updateState {
            copy(
                isSubmitting = false,
                sessionState = session,
                route = nextRoute,
                backStack = emptyList(),
                password = "",
                confirmPassword = "",
                bannerError = null,
                showGuestOfflineFallback = false,
            )
        }
    }
}
