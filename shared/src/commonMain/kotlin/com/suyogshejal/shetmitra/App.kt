package com.suyogshejal.shetmitra

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.suyogshejal.shetmitra.core.auth.AuthSessionState
import com.suyogshejal.shetmitra.core.design.components.buttons.AppFloatingActionButton
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.components.navigation.AppTopBar
import com.suyogshejal.shetmitra.core.design.components.navigation.NavigationItem
import com.suyogshejal.shetmitra.core.design.layout.AdaptiveNavigationScaffold
import com.suyogshejal.shetmitra.core.design.layout.ProvideWindowSizeClass
import com.suyogshejal.shetmitra.core.design.preview.ComponentShowcaseScreen
import com.suyogshejal.shetmitra.core.design.preview.ResponsiveLayoutShowcaseScreen
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.core.design.theme.ShetkariMitraTheme
import com.suyogshejal.shetmitra.core.di.AppContainer
import com.suyogshejal.shetmitra.core.navigation.PlatformBackHandler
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
import com.suyogshejal.shetmitra.features.farm.ui.AddCropWizardScreen
import com.suyogshejal.shetmitra.features.farm.ui.CropWorkspaceScreen
import com.suyogshejal.shetmitra.features.farm.ui.ExpenseHistoryScreen
import com.suyogshejal.shetmitra.features.farm.ui.ExpensePreviewScreen
import com.suyogshejal.shetmitra.features.farm.ui.FarmDetailScreen
import com.suyogshejal.shetmitra.features.farm.ui.FarmHomeBody
import com.suyogshejal.shetmitra.features.farm.ui.FarmListScreen
import com.suyogshejal.shetmitra.features.farm.ui.FarmUiEvent
import com.suyogshejal.shetmitra.features.farm.ui.FarmViewModel
import com.suyogshejal.shetmitra.features.farm.ui.FawarniNondvaScreen
import com.suyogshejal.shetmitra.features.farm.ui.FertilizerPreviewScreen
import com.suyogshejal.shetmitra.features.farm.ui.IrrigationPreviewScreen
import com.suyogshejal.shetmitra.features.farm.ui.KharchNondvaScreen
import com.suyogshejal.shetmitra.features.farm.ui.KhatNondvaScreen
import com.suyogshejal.shetmitra.features.farm.ui.SeasonComparisonScreen
import com.suyogshejal.shetmitra.features.farm.ui.SinchanaNondvaScreen
import com.suyogshejal.shetmitra.features.farm.ui.SprayPreviewScreen
import com.suyogshejal.shetmitra.localization.AppLocaleProvider
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.app_name
import shetmitra.shared.generated.resources.farm_nav_title
import shetmitra.shared.generated.resources.home_add_first_crop
import shetmitra.shared.generated.resources.responsive_title
import shetmitra.shared.generated.resources.showcase_title
import shetmitra.shared.generated.resources.theme_nav_settings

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
                val farmViewModel = viewModel {
                    FarmViewModel(
                        repository = container.farmRepository,
                        dispatchers = container.dispatchers,
                    )
                }
                val farmUiState by farmViewModel.state.collectAsState()
                val selectedLanguage by container.languageManager.selectedLanguage.collectAsState()
                val activeLanguage = container.languageManager.resolveEffectiveLanguage(selectedLanguage)
                val ownerUid = when (val session = uiState.sessionState) {
                    is AuthSessionState.Authenticated -> session.user.uid
                    is AuthSessionState.EmailVerificationRequired -> session.user.uid
                    else -> null
                }
                var selectedHomeTab by remember { mutableStateOf("farms") }
                var previewFertilizerSessionId by remember { mutableStateOf<String?>(null) }
                var previewSpraySessionId by remember { mutableStateOf<String?>(null) }
                var previewIrrigationSessionId by remember { mutableStateOf<String?>(null) }
                var previewExpenseSessionId by remember { mutableStateOf<String?>(null) }

                PlatformBackHandler(
                    enabled = when (uiState.route) {
                        AppRoute.MAIN_APP -> selectedHomeTab != "farms"
                        AppRoute.SPLASH,
                        AppRoute.ONBOARDING,
                        AppRoute.LOGIN,
                        AppRoute.EMAIL_VERIFICATION,
                        AppRoute.ADD_CROP_WIZARD -> false
                        else -> true
                    },
                ) {
                    when (uiState.route) {
                        AppRoute.MAIN_APP -> selectedHomeTab = "farms"
                        AppRoute.FERTILIZER_ENTRY -> {
                            farmViewModel.onEvent(FarmUiEvent.SetEditingFertilizerSession(null))
                            authViewModel.onEvent(AuthUiEvent.NavigateBack)
                        }
                        AppRoute.SPRAY_ENTRY -> {
                            farmViewModel.onEvent(FarmUiEvent.SetEditingSpraySession(null))
                            authViewModel.onEvent(AuthUiEvent.NavigateBack)
                        }
                        AppRoute.IRRIGATION_ENTRY -> {
                            farmViewModel.onEvent(FarmUiEvent.SetEditingIrrigationSession(null))
                            authViewModel.onEvent(AuthUiEvent.NavigateBack)
                        }
                        AppRoute.EXPENSE_ENTRY -> {
                            farmViewModel.onEvent(FarmUiEvent.SetEditingExpenseSession(null))
                            authViewModel.onEvent(AuthUiEvent.NavigateBack)
                        }
                        else -> authViewModel.onEvent(AuthUiEvent.NavigateBack)
                    }
                }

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
                        AppRoute.MAIN_APP -> {
                            val destinations = listOf(
                                NavigationItem(
                                    id = "farms",
                                    label = stringResource(Res.string.farm_nav_title),
                                    icon = { AppGlyph(kind = AppGlyphKind.HOME) },
                                ),
                                NavigationItem(
                                    id = "settings",
                                    label = stringResource(Res.string.theme_nav_settings),
                                    icon = { AppGlyph(kind = AppGlyphKind.SETTINGS) },
                                ),
                            )

                            AdaptiveNavigationScaffold(
                                destinations = destinations,
                                selectedId = selectedHomeTab,
                                onSelect = { selectedHomeTab = it },
                                sidebarHeaderTitle = stringResource(Res.string.app_name),
                                topBar = {
                                    if (selectedHomeTab == "farms") {
                                        AppTopBar(title = stringResource(Res.string.farm_nav_title))
                                    }
                                },
                                floatingActionButton = {
                                    if (selectedHomeTab == "farms") {
                                        AppFloatingActionButton(
                                            onClick = {
                                                farmViewModel.onEvent(FarmUiEvent.ResetWizardState)
                                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.ADD_CROP_WIZARD))
                                            },
                                            contentDescription = stringResource(Res.string.home_add_first_crop),
                                            icon = { AppGlyph(kind = AppGlyphKind.ADD) },
                                        )
                                    }
                                },
                            ) { padding ->
                                if (selectedHomeTab == "farms") {
                                    FarmHomeBody(
                                        uiState = farmUiState,
                                        ownerUid = ownerUid,
                                        language = activeLanguage,
                                        onEvent = farmViewModel::onEvent,
                                        onStartAddCrop = {
                                            farmViewModel.onEvent(FarmUiEvent.ResetWizardState)
                                            authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.ADD_CROP_WIZARD))
                                        },
                                        onOpenFarmDetail = { authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.FARM_DETAIL)) },
                                        onOpenWorkspace = { authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.CROP_WORKSPACE)) },
                                        onOpenExpenses = { authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.EXPENSE_HISTORY)) },
                                        modifier = Modifier.fillMaxSize().padding(padding),
                                    )
                                } else {
                                    MainAppScreen(
                                        uiState = uiState,
                                        themeManager = container.themeManager,
                                        onEvent = authViewModel::onEvent,
                                        modifier = Modifier.fillMaxSize().padding(padding),
                                    )
                                }
                            }
                        }
                        AppRoute.ADD_CROP_WIZARD -> AddCropWizardScreen(
                            uiState = farmUiState,
                            ownerUid = ownerUid,
                            language = activeLanguage,
                            onEvent = farmViewModel::onEvent,
                            onOpenWorkspace = { estId ->
                                farmViewModel.onEvent(FarmUiEvent.SelectEstablishment(estId))
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.CROP_WORKSPACE))
                            },
                            onClose = { authViewModel.onEvent(AuthUiEvent.NavigateBack) },
                        )
                        AppRoute.FARM_LIST -> FarmListScreen(
                            uiState = farmUiState,
                            ownerUid = ownerUid,
                            language = activeLanguage,
                            onEvent = farmViewModel::onEvent,
                            onOpenFarm = { authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.FARM_DETAIL)) },
                            onBack = { authViewModel.onEvent(AuthUiEvent.NavigateBack) },
                        )
                        AppRoute.FARM_DETAIL -> FarmDetailScreen(
                            uiState = farmUiState,
                            ownerUid = ownerUid,
                            language = activeLanguage,
                            onEvent = farmViewModel::onEvent,
                            onOpenWorkspace = { authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.CROP_WORKSPACE)) },
                            onBack = { authViewModel.onEvent(AuthUiEvent.NavigateBack) },
                        )
                        AppRoute.CROP_WORKSPACE -> CropWorkspaceScreen(
                            uiState = farmUiState,
                            language = activeLanguage,
                            onEvent = farmViewModel::onEvent,
                            onOpenFertilizerPreview = { session ->
                                previewFertilizerSessionId = session.id
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.FERTILIZER_PREVIEW))
                            },
                            onOpenFertilizerEntry = { session ->
                                farmViewModel.onEvent(FarmUiEvent.SetEditingFertilizerSession(session))
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.FERTILIZER_ENTRY))
                            },
                            onOpenSprayPreview = { session ->
                                previewSpraySessionId = session.id
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.SPRAY_PREVIEW))
                            },
                            onOpenSprayEntry = { session ->
                                farmViewModel.onEvent(FarmUiEvent.SetEditingSpraySession(session))
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.SPRAY_ENTRY))
                            },
                            onOpenIrrigationPreview = { session ->
                                previewIrrigationSessionId = session.id
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.IRRIGATION_PREVIEW))
                            },
                            onOpenIrrigationEntry = { session ->
                                farmViewModel.onEvent(FarmUiEvent.SetEditingIrrigationSession(session))
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.IRRIGATION_ENTRY))
                            },
                            onOpenExpensePreview = { session ->
                                previewExpenseSessionId = session.id
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.EXPENSE_PREVIEW))
                            },
                            onOpenExpenseEntry = { session ->
                                farmViewModel.onEvent(FarmUiEvent.SetEditingExpenseSession(session, cropScoped = true))
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.EXPENSE_ENTRY))
                            },
                            onOpenComparison = { authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.SEASON_COMPARISON)) },
                            onBack = { authViewModel.onEvent(AuthUiEvent.NavigateBack) },
                        )
                        AppRoute.FERTILIZER_PREVIEW -> FertilizerPreviewScreen(
                            uiState = farmUiState,
                            sessionId = previewFertilizerSessionId,
                            language = activeLanguage,
                            onEdit = { session ->
                                farmViewModel.onEvent(FarmUiEvent.SetEditingFertilizerSession(session))
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.FERTILIZER_ENTRY))
                            },
                            onDelete = { sessionId ->
                                farmViewModel.onEvent(FarmUiEvent.DeleteFertilizerSession(sessionId))
                            },
                            onBack = { authViewModel.onEvent(AuthUiEvent.NavigateBack) },
                        )
                        AppRoute.FERTILIZER_ENTRY -> KhatNondvaScreen(
                            uiState = farmUiState,
                            initialSession = farmUiState.editingFertilizerSession,
                            effects = farmViewModel.effects,
                            language = activeLanguage,
                            onEvent = farmViewModel::onEvent,
                            onDone = {
                                farmViewModel.onEvent(FarmUiEvent.SetEditingFertilizerSession(null))
                                authViewModel.onEvent(AuthUiEvent.NavigateBack)
                            },
                        )
                        AppRoute.SPRAY_PREVIEW -> SprayPreviewScreen(
                            uiState = farmUiState,
                            sessionId = previewSpraySessionId,
                            language = activeLanguage,
                            onEdit = { session ->
                                farmViewModel.onEvent(FarmUiEvent.SetEditingSpraySession(session))
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.SPRAY_ENTRY))
                            },
                            onDelete = { sessionId ->
                                farmViewModel.onEvent(FarmUiEvent.DeleteSpraySession(sessionId))
                            },
                            onBack = { authViewModel.onEvent(AuthUiEvent.NavigateBack) },
                        )
                        AppRoute.SPRAY_ENTRY -> FawarniNondvaScreen(
                            uiState = farmUiState,
                            initialSession = farmUiState.editingSpraySession,
                            effects = farmViewModel.effects,
                            language = activeLanguage,
                            onEvent = farmViewModel::onEvent,
                            onDone = {
                                farmViewModel.onEvent(FarmUiEvent.SetEditingSpraySession(null))
                                authViewModel.onEvent(AuthUiEvent.NavigateBack)
                            },
                        )
                        AppRoute.IRRIGATION_PREVIEW -> IrrigationPreviewScreen(
                            uiState = farmUiState,
                            sessionId = previewIrrigationSessionId,
                            language = activeLanguage,
                            onEdit = { session ->
                                farmViewModel.onEvent(FarmUiEvent.SetEditingIrrigationSession(session))
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.IRRIGATION_ENTRY))
                            },
                            onDelete = { sessionId ->
                                farmViewModel.onEvent(FarmUiEvent.DeleteIrrigationSession(sessionId))
                            },
                            onBack = { authViewModel.onEvent(AuthUiEvent.NavigateBack) },
                        )
                        AppRoute.IRRIGATION_ENTRY -> SinchanaNondvaScreen(
                            uiState = farmUiState,
                            initialSession = farmUiState.editingIrrigationSession,
                            effects = farmViewModel.effects,
                            language = activeLanguage,
                            onEvent = farmViewModel::onEvent,
                            onDone = {
                                farmViewModel.onEvent(FarmUiEvent.SetEditingIrrigationSession(null))
                                authViewModel.onEvent(AuthUiEvent.NavigateBack)
                            },
                        )
                        AppRoute.EXPENSE_HISTORY -> ExpenseHistoryScreen(
                            uiState = farmUiState,
                            language = activeLanguage,
                            onAddExpense = {
                                farmViewModel.onEvent(FarmUiEvent.SetEditingExpenseSession(null, cropScoped = false))
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.EXPENSE_ENTRY))
                            },
                            onPreviewExpense = { session ->
                                previewExpenseSessionId = session.id
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.EXPENSE_PREVIEW))
                            },
                            onEditExpense = { session ->
                                farmViewModel.onEvent(
                                    FarmUiEvent.SetEditingExpenseSession(
                                        session = session,
                                        cropScoped = session.establishmentId != null,
                                    ),
                                )
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.EXPENSE_ENTRY))
                            },
                            onDeleteExpense = { sessionId ->
                                farmViewModel.onEvent(FarmUiEvent.DeleteExpenseSession(sessionId))
                            },
                            onBack = { authViewModel.onEvent(AuthUiEvent.NavigateBack) },
                        )
                        AppRoute.EXPENSE_PREVIEW -> ExpensePreviewScreen(
                            uiState = farmUiState,
                            sessionId = previewExpenseSessionId,
                            language = activeLanguage,
                            onEdit = { session ->
                                farmViewModel.onEvent(
                                    FarmUiEvent.SetEditingExpenseSession(
                                        session = session,
                                        cropScoped = session.establishmentId != null,
                                    ),
                                )
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.EXPENSE_ENTRY))
                            },
                            onDelete = { sessionId ->
                                farmViewModel.onEvent(FarmUiEvent.DeleteExpenseSession(sessionId))
                            },
                            onBack = { authViewModel.onEvent(AuthUiEvent.NavigateBack) },
                        )
                        AppRoute.EXPENSE_ENTRY -> KharchNondvaScreen(
                            uiState = farmUiState,
                            initialSession = farmUiState.editingExpenseSession,
                            effects = farmViewModel.effects,
                            language = activeLanguage,
                            onEvent = farmViewModel::onEvent,
                            onDone = {
                                farmViewModel.onEvent(FarmUiEvent.SetEditingExpenseSession(null))
                                authViewModel.onEvent(AuthUiEvent.NavigateBack)
                            },
                        )
                        AppRoute.SEASON_COMPARISON -> SeasonComparisonScreen(
                            uiState = farmUiState,
                            language = activeLanguage,
                            onEvent = farmViewModel::onEvent,
                            onOpenCycleRecords = { cycleId ->
                                farmViewModel.onEvent(FarmUiEvent.SelectCycle(cycleId))
                                authViewModel.onEvent(AuthUiEvent.Navigate(AppRoute.CROP_WORKSPACE))
                            },
                            onBack = { authViewModel.onEvent(AuthUiEvent.NavigateBack) },
                        )
                        AppRoute.COMPONENT_SHOWCASE -> Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(AppTheme.colors.background)
                                .safeContentPadding(),
                        ) {
                            AppTopBar(
                                title = stringResource(Res.string.showcase_title),
                                onNavigateBack = { authViewModel.onEvent(AuthUiEvent.NavigateBack) },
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
                                onNavigateBack = { authViewModel.onEvent(AuthUiEvent.NavigateBack) },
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
