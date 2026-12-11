package com.suyogshejal.shetmitra.features.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.auth.AuthSessionState
import com.suyogshejal.shetmitra.core.auth.AuthUser
import com.suyogshejal.shetmitra.core.design.components.buttons.DestructiveButton
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TonalButton
import com.suyogshejal.shetmitra.core.design.components.cards.InformationCard
import com.suyogshejal.shetmitra.core.design.components.cards.SectionContainer
import com.suyogshejal.shetmitra.core.design.components.common.StatusBadge
import com.suyogshejal.shetmitra.core.design.components.common.StatusTone
import com.suyogshejal.shetmitra.core.design.components.dialogs.CustomDialog
import com.suyogshejal.shetmitra.core.design.components.dialogs.DestructiveConfirmationDialog
import com.suyogshejal.shetmitra.core.design.components.feedback.ErrorMessage
import com.suyogshejal.shetmitra.core.design.components.feedback.SuccessMessage
import com.suyogshejal.shetmitra.core.design.components.inputs.AppPasswordField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextField
import com.suyogshejal.shetmitra.core.design.components.navigation.AppTopBar
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.preview.ThemeSelectorCard
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.core.design.theme.ThemeManager
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_cancel
import shetmitra.shared.generated.resources.action_confirm
import shetmitra.shared.generated.resources.auth_account_title
import shetmitra.shared.generated.resources.auth_change_password
import shetmitra.shared.generated.resources.auth_confirm_new_password
import shetmitra.shared.generated.resources.auth_current_password
import shetmitra.shared.generated.resources.auth_delete_account
import shetmitra.shared.generated.resources.auth_delete_account_confirm_body
import shetmitra.shared.generated.resources.auth_delete_account_confirm_title
import shetmitra.shared.generated.resources.auth_email_label
import shetmitra.shared.generated.resources.auth_full_name_label
import shetmitra.shared.generated.resources.auth_guest_badge
import shetmitra.shared.generated.resources.auth_link_email
import shetmitra.shared.generated.resources.auth_link_google
import shetmitra.shared.generated.resources.auth_new_password
import shetmitra.shared.generated.resources.auth_password_label
import shetmitra.shared.generated.resources.auth_password_updated
import shetmitra.shared.generated.resources.auth_sign_out
import shetmitra.shared.generated.resources.auth_signed_in_badge
import shetmitra.shared.generated.resources.farm_open_cta
import shetmitra.shared.generated.resources.auth_upgrade_guest_body
import shetmitra.shared.generated.resources.auth_upgrade_guest_title
import shetmitra.shared.generated.resources.main_dev_tools_title
import shetmitra.shared.generated.resources.main_home_guest_welcome
import shetmitra.shared.generated.resources.main_home_local_ready
import shetmitra.shared.generated.resources.main_home_title
import shetmitra.shared.generated.resources.main_home_welcome
import shetmitra.shared.generated.resources.main_open_component_showcase
import shetmitra.shared.generated.resources.main_open_responsive_showcase

@Composable
fun MainAppScreen(
    uiState: AuthUiState,
    themeManager: ThemeManager,
    onEvent: (AuthUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography

    val currentUser: AuthUser? = when (val s = uiState.sessionState) {
        is AuthSessionState.Authenticated -> s.user
        is AuthSessionState.Anonymous -> s.user
        is AuthSessionState.EmailVerificationRequired -> s.user
        else -> null
    }
    val isGuest = currentUser?.isAnonymous ?: true

    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showLinkEmailDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(title = stringResource(Res.string.main_home_title))

        CenteredMaxWidthContainer(
            maxWidth = 840.dp,
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(spacing.lg),
                verticalArrangement = Arrangement.spacedBy(spacing.lg),
            ) {
                val welcomeTitle = if (isGuest) {
                    stringResource(Res.string.main_home_guest_welcome)
                } else {
                    stringResource(
                        Res.string.main_home_welcome,
                        currentUser?.displayName?.takeIf { it.isNotBlank() }
                            ?: currentUser?.email.orEmpty(),
                    )
                }
                Text(
                    text = welcomeTitle,
                    style = typography.headline,
                    color = colors.onBackground,
                )

                StatusBadge(
                    text = stringResource(
                        if (isGuest) Res.string.auth_guest_badge else Res.string.auth_signed_in_badge
                    ),
                    tone = if (isGuest) StatusTone.INFO else StatusTone.SUCCESS,
                )

                InformationCard(
                    title = stringResource(Res.string.main_home_title),
                    description = stringResource(Res.string.main_home_local_ready),
                )

                PrimaryButton(
                    text = stringResource(Res.string.farm_open_cta),
                    onClick = { onEvent(AuthUiEvent.Navigate(AppRoute.FARM_LIST)) },
                    fullWidth = true,
                )

                uiState.bannerError?.let { ErrorMessage(message = it.localizedMessage()) }
                if (uiState.passwordUpdated) {
                    SuccessMessage(message = stringResource(Res.string.auth_password_updated))
                }

                if (isGuest) {
                    SectionContainer(title = stringResource(Res.string.auth_upgrade_guest_title)) {
                        Text(
                            text = stringResource(Res.string.auth_upgrade_guest_body),
                            style = typography.body,
                            color = colors.onSurfaceVariant,
                        )
                        PrimaryButton(
                            text = stringResource(Res.string.auth_link_email),
                            onClick = { showLinkEmailDialog = true },
                            enabled = !uiState.isSubmitting,
                            fullWidth = true,
                        )
                        OutlinedButton(
                            text = stringResource(Res.string.auth_link_google),
                            onClick = { onEvent(AuthUiEvent.LinkGuestGoogle) },
                            enabled = !uiState.isSubmitting,
                            fullWidth = true,
                        )
                    }
                }

                SectionContainer(title = stringResource(Res.string.auth_account_title)) {
                    if (!isGuest) {
                        OutlinedButton(
                            text = stringResource(Res.string.auth_change_password),
                            onClick = { showChangePasswordDialog = true },
                            enabled = !uiState.isSubmitting,
                            fullWidth = true,
                        )
                    }
                    TonalButton(
                        text = stringResource(Res.string.auth_sign_out),
                        onClick = { onEvent(AuthUiEvent.SignOut) },
                        loading = uiState.isSubmitting,
                        fullWidth = true,
                    )
                    DestructiveButton(
                        text = stringResource(Res.string.auth_delete_account),
                        onClick = { showDeleteAccountDialog = true },
                        enabled = !uiState.isSubmitting,
                        fullWidth = true,
                    )
                }

                ThemeSelectorCard(themeManager = themeManager)

                SectionContainer(title = stringResource(Res.string.main_dev_tools_title)) {
                    PrimaryButton(
                        text = stringResource(Res.string.main_open_component_showcase),
                        onClick = { onEvent(AuthUiEvent.Navigate(AppRoute.COMPONENT_SHOWCASE)) },
                        fullWidth = true,
                    )
                    OutlinedButton(
                        text = stringResource(Res.string.main_open_responsive_showcase),
                        onClick = { onEvent(AuthUiEvent.Navigate(AppRoute.RESPONSIVE_SHOWCASE)) },
                        fullWidth = true,
                    )
                }
            }
        }
    }

    if (showChangePasswordDialog) {
        var currentPwd by remember { mutableStateOf("") }
        var newPwd by remember { mutableStateOf("") }
        var confirmNewPwd by remember { mutableStateOf("") }
        CustomDialog(
            title = stringResource(Res.string.auth_change_password),
            onDismiss = { showChangePasswordDialog = false },
            confirmButton = {
                PrimaryButton(
                    text = stringResource(Res.string.action_confirm),
                    onClick = {
                        onEvent(AuthUiEvent.ChangePassword(currentPwd, newPwd, confirmNewPwd))
                        showChangePasswordDialog = false
                    },
                )
            },
            dismissButton = {
                TextButton(
                    text = stringResource(Res.string.action_cancel),
                    onClick = { showChangePasswordDialog = false },
                )
            },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppPasswordField(
                    value = currentPwd,
                    onValueChange = { currentPwd = it },
                    label = stringResource(Res.string.auth_current_password),
                )
                AppPasswordField(
                    value = newPwd,
                    onValueChange = { newPwd = it },
                    label = stringResource(Res.string.auth_new_password),
                )
                AppPasswordField(
                    value = confirmNewPwd,
                    onValueChange = { confirmNewPwd = it },
                    label = stringResource(Res.string.auth_confirm_new_password),
                )
            }
        }
    }

    if (showLinkEmailDialog) {
        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var pwd by remember { mutableStateOf("") }
        var confirmPwd by remember { mutableStateOf("") }
        CustomDialog(
            title = stringResource(Res.string.auth_link_email),
            onDismiss = { showLinkEmailDialog = false },
            confirmButton = {
                PrimaryButton(
                    text = stringResource(Res.string.action_confirm),
                    onClick = {
                        onEvent(AuthUiEvent.LinkGuestEmail(name, email, pwd, confirmPwd))
                        showLinkEmailDialog = false
                    },
                )
            },
            dismissButton = {
                TextButton(
                    text = stringResource(Res.string.action_cancel),
                    onClick = { showLinkEmailDialog = false },
                )
            },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = stringResource(Res.string.auth_full_name_label),
                )
                AppTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = stringResource(Res.string.auth_email_label),
                )
                AppPasswordField(
                    value = pwd,
                    onValueChange = { pwd = it },
                    label = stringResource(Res.string.auth_password_label),
                )
                AppPasswordField(
                    value = confirmPwd,
                    onValueChange = { confirmPwd = it },
                    label = stringResource(Res.string.auth_confirm_new_password),
                )
            }
        }
    }

    if (showDeleteAccountDialog) {
        DestructiveConfirmationDialog(
            title = stringResource(Res.string.auth_delete_account_confirm_title),
            description = stringResource(Res.string.auth_delete_account_confirm_body),
            onConfirm = {
                showDeleteAccountDialog = false
                onEvent(AuthUiEvent.DeleteAccount(null))
            },
            onDismiss = { showDeleteAccountDialog = false },
        )
    }
}
