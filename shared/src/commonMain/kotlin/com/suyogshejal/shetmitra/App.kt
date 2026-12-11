package com.suyogshejal.shetmitra

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.suyogshejal.shetmitra.core.auth.AuthSessionState
import com.suyogshejal.shetmitra.core.design.components.navigation.AppTopBar
import com.suyogshejal.shetmitra.core.design.layout.ProvideWindowSizeClass
import com.suyogshejal.shetmitra.core.design.preview.ComponentShowcaseScreen
import com.suyogshejal.shetmitra.core.design.preview.ResponsiveLayoutShowcaseScreen
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.core.design.theme.ShetkariMitraTheme
import com.suyogshejal.shetmitra.core.di.AppContainer
import com.suyogshejal.shetmitra.features.auth.AppRoute
import com.suyogshejal.shetmitra.features.auth.AuthUiEvent
import com.suyogshejal.shetmitra.features.auth.AuthViewModel
import com.suyogshejal.shetmitra.features.auth.CreateAccountScreen
import com.suyogshejal.shetmitra.features.auth.EmailVerificationScreen
import com.suyogshejal.shetmitra.features.auth.ForgotPasswordScreen
import com.suyogshejal.shetmitra.features.auth.LoginScreen
import com.suyogshejal.shetmitra.features.auth.MainAppScreen
import com.suyogshejal.shetmitra.features.auth.OnboardingScreen
import com.suyogshejal.shetmitra.features.auth.SplashScreen
import com.suyogshejal.shetmitra.localization.AppLocaleProvider
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.responsive_title
import shetmitra.shared.generated.resources.showcase_title

@Composable
@Preview
fun App(
    container: AppContainer = remember { AppContainer.createDefault() },
) {
    AppLocaleProvider(languageManager = container.languageManager) {
        ShetkariMitraTheme(themeManager = container.themeManager) {
            ProvideWindowSizeClass {
                val authViewModel = viewModel {
                    AuthViewModel(
                        repository = container.authRepository,
                        dispatchers = container.dispatchers,
                    )
                }
                val uiState by authViewModel.state.collectAsState()

                Crossfade(targetState = uiState.route, label = "appRoute") { route ->
                    when (route) {
                        AppRoute.SPLASH -> SplashScreen(
                            error = (uiState.sessionState as? AuthSessionState.RecoverableError)?.error,
                            onRetry = { authViewModel.onEvent(AuthUiEvent.Initialize) },
                            onContinueOfflineGuest = { authViewModel.onEvent(AuthUiEvent.EnterOfflineGuestMode) },
                        )
                        AppRoute.ONBOARDING -> OnboardingScreen(
                            onFinish = { authViewModel.onEvent(AuthUiEvent.CompleteOnboarding) },
                        )
                        AppRoute.LOGIN -> LoginScreen(
                            uiState = uiState,
                            onEvent = authViewModel::onEvent,
                        )
                        AppRoute.CREATE_ACCOUNT -> CreateAccountScreen(
                            uiState = uiState,
                            onEvent = authViewModel::onEvent,
                        )
                        AppRoute.FORGOT_PASSWORD -> ForgotPasswordScreen(
                            uiState = uiState,
                            onEvent = authViewModel::onEvent,
                        )
                        AppRoute.EMAIL_VERIFICATION -> {
                            val email = (uiState.sessionState as? AuthSessionState.EmailVerificationRequired)
                                ?.user?.email.orEmpty()
                            EmailVerificationScreen(
                                email = email,
                                uiState = uiState,
                                onEvent = authViewModel::onEvent,
                            )
                        }
                        AppRoute.MAIN_APP -> MainAppScreen(
                            uiState = uiState,
                            themeManager = container.themeManager,
                            onEvent = authViewModel::onEvent,
                        )
                        AppRoute.COMPONENT_SHOWCASE -> Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(AppTheme.colors.background)
                                .safeContentPadding(),
                        ) {
                            AppTopBar(
                                title = stringResource(Res.string.showcase_title),
                                onNavigateBack = { authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.MAIN_APP)) },
                            )
                            ComponentShowcaseScreen(
                                themeManager = container.themeManager,
                                languageManager = container.languageManager,
                            )
                        }
                        AppRoute.RESPONSIVE_SHOWCASE -> Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(AppTheme.colors.background)
                                .safeContentPadding(),
                        ) {
                            AppTopBar(
                                title = stringResource(Res.string.responsive_title),
                                onNavigateBack = { authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.MAIN_APP)) },
                            )
                            ResponsiveLayoutShowcaseScreen(
                                themeManager = container.themeManager,
                            )
                        }
                    }
                }
            }
        }
    }
}
