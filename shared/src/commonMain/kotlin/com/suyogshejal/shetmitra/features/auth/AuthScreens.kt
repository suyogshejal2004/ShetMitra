package com.suyogshejal.shetmitra.features.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TonalButton
import com.suyogshejal.shetmitra.core.design.components.cards.AppCard
import com.suyogshejal.shetmitra.core.design.components.common.AppDivider
import com.suyogshejal.shetmitra.core.design.components.feedback.ErrorMessage
import com.suyogshejal.shetmitra.core.design.components.feedback.InlineError
import com.suyogshejal.shetmitra.core.design.components.feedback.SuccessMessage
import com.suyogshejal.shetmitra.core.design.components.inputs.AppPasswordField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextField
import com.suyogshejal.shetmitra.core.design.components.navigation.AppTopBar
import com.suyogshejal.shetmitra.core.design.components.selection.AppCheckbox
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.auth_back_to_login
import shetmitra.shared.generated.resources.auth_confirm_password_label
import shetmitra.shared.generated.resources.auth_continue_google
import shetmitra.shared.generated.resources.auth_continue_guest
import shetmitra.shared.generated.resources.auth_create_account_cta
import shetmitra.shared.generated.resources.auth_email_label
import shetmitra.shared.generated.resources.auth_email_placeholder
import shetmitra.shared.generated.resources.auth_forgot_password
import shetmitra.shared.generated.resources.auth_forgot_subtitle
import shetmitra.shared.generated.resources.auth_forgot_title
import shetmitra.shared.generated.resources.auth_full_name_label
import shetmitra.shared.generated.resources.auth_full_name_placeholder
import shetmitra.shared.generated.resources.auth_have_account
import shetmitra.shared.generated.resources.auth_login_subtitle
import shetmitra.shared.generated.resources.auth_login_title
import shetmitra.shared.generated.resources.auth_no_account
import shetmitra.shared.generated.resources.auth_offline_guest_cta
import shetmitra.shared.generated.resources.auth_or_divider
import shetmitra.shared.generated.resources.auth_password_label
import shetmitra.shared.generated.resources.auth_resend_cooldown
import shetmitra.shared.generated.resources.auth_resend_reset
import shetmitra.shared.generated.resources.auth_reset_sent_body
import shetmitra.shared.generated.resources.auth_reset_sent_title
import shetmitra.shared.generated.resources.auth_send_reset_link
import shetmitra.shared.generated.resources.auth_sign_in
import shetmitra.shared.generated.resources.auth_sign_in_cta
import shetmitra.shared.generated.resources.auth_sign_out
import shetmitra.shared.generated.resources.auth_signup_subtitle
import shetmitra.shared.generated.resources.auth_signup_title
import shetmitra.shared.generated.resources.auth_terms_acknowledgement
import shetmitra.shared.generated.resources.auth_terms_required_error
import shetmitra.shared.generated.resources.auth_verify_check
import shetmitra.shared.generated.resources.auth_verify_resend
import shetmitra.shared.generated.resources.auth_verify_resent_notice
import shetmitra.shared.generated.resources.auth_verify_subtitle
import shetmitra.shared.generated.resources.auth_verify_title

@Composable
fun LoginScreen(
    uiState: AuthUiState,
    onEvent: (AuthUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthScreenShell(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm),
        ) {
            BrandMark(modifier = Modifier.size(56.dp))
            Text(
                text = stringResource(Res.string.auth_login_title),
                style = AppTheme.typography.headline,
                color = AppTheme.colors.onBackground,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.auth_login_subtitle),
                style = AppTheme.typography.body,
                color = AppTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        AnimatedVisibility(visible = uiState.bannerError != null) {
            uiState.bannerError?.let { err ->
                Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)) {
                    ErrorMessage(message = err.localizedMessage())
                    if (uiState.showGuestOfflineFallback) {
                        TonalButton(
                            text = stringResource(Res.string.auth_offline_guest_cta),
                            onClick = { onEvent(AuthUiEvent.EnterOfflineGuestMode) },
                            fullWidth = true,
                        )
                    }
                }
            }
        }

        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md)) {
                AppTextField(
                    value = uiState.email,
                    onValueChange = { onEvent(AuthUiEvent.UpdateEmail(it)) },
                    label = stringResource(Res.string.auth_email_label),
                    placeholder = stringResource(Res.string.auth_email_placeholder),
                    errorText = uiState.emailError?.localizedMessage(),
                    required = true,
                    enabled = !uiState.isSubmitting,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                )

                AppPasswordField(
                    value = uiState.password,
                    onValueChange = { onEvent(AuthUiEvent.UpdatePassword(it)) },
                    label = stringResource(Res.string.auth_password_label),
                    errorText = uiState.passwordError?.localizedMessage(),
                    required = true,
                    enabled = !uiState.isSubmitting,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        text = stringResource(Res.string.auth_forgot_password),
                        onClick = { onEvent(AuthUiEvent.Navigate(AppRoute.FORGOT_PASSWORD)) },
                        enabled = !uiState.isSubmitting,
                    )
                }

                PrimaryButton(
                    text = stringResource(Res.string.auth_sign_in),
                    onClick = { onEvent(AuthUiEvent.SubmitSignIn) },
                    loading = uiState.isSubmitting,
                    fullWidth = true,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
        ) {
            AppDivider(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(Res.string.auth_or_divider),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.onSurfaceVariant,
            )
            AppDivider(modifier = Modifier.weight(1f))
        }

        Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)) {
            OutlinedButton(
                text = stringResource(Res.string.auth_continue_google),
                onClick = { onEvent(AuthUiEvent.SubmitGoogleSignIn) },
                enabled = !uiState.isSubmitting,
                fullWidth = true,
            )
            TonalButton(
                text = stringResource(Res.string.auth_continue_guest),
                onClick = { onEvent(AuthUiEvent.ContinueAsGuest) },
                enabled = !uiState.isSubmitting,
                fullWidth = true,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.auth_no_account),
                style = AppTheme.typography.body,
                color = AppTheme.colors.onSurfaceVariant,
            )
            TextButton(
                text = stringResource(Res.string.auth_create_account_cta),
                onClick = { onEvent(AuthUiEvent.Navigate(AppRoute.CREATE_ACCOUNT)) },
                enabled = !uiState.isSubmitting,
            )
        }
    }
}

@Composable
fun CreateAccountScreen(
    uiState: AuthUiState,
    onEvent: (AuthUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .safeContentPadding(),
    ) {
        AppTopBar(
            title = stringResource(Res.string.auth_signup_title),
            onNavigateBack = { onEvent(AuthUiEvent.Navigate(AppRoute.LOGIN)) },
        )
        AuthScreenShell(includeTopPadding = false) {
            Text(
                text = stringResource(Res.string.auth_signup_subtitle),
                style = AppTheme.typography.body,
                color = AppTheme.colors.onSurfaceVariant,
            )

            AnimatedVisibility(visible = uiState.bannerError != null) {
                uiState.bannerError?.let { ErrorMessage(message = it.localizedMessage()) }
            }

            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md)) {
                    AppTextField(
                        value = uiState.fullName,
                        onValueChange = { onEvent(AuthUiEvent.UpdateFullName(it)) },
                        label = stringResource(Res.string.auth_full_name_label),
                        placeholder = stringResource(Res.string.auth_full_name_placeholder),
                        errorText = uiState.nameError?.localizedMessage(),
                        required = true,
                        enabled = !uiState.isSubmitting,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    )
                    AppTextField(
                        value = uiState.email,
                        onValueChange = { onEvent(AuthUiEvent.UpdateEmail(it)) },
                        label = stringResource(Res.string.auth_email_label),
                        placeholder = stringResource(Res.string.auth_email_placeholder),
                        errorText = uiState.emailError?.localizedMessage(),
                        required = true,
                        enabled = !uiState.isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                        ),
                    )
                    AppPasswordField(
                        value = uiState.password,
                        onValueChange = { onEvent(AuthUiEvent.UpdatePassword(it)) },
                        label = stringResource(Res.string.auth_password_label),
                        errorText = uiState.passwordError?.localizedMessage(),
                        required = true,
                        enabled = !uiState.isSubmitting,
                    )
                    AppPasswordField(
                        value = uiState.confirmPassword,
                        onValueChange = { onEvent(AuthUiEvent.UpdateConfirmPassword(it)) },
                        label = stringResource(Res.string.auth_confirm_password_label),
                        errorText = uiState.confirmPasswordError?.localizedMessage(),
                        required = true,
                        enabled = !uiState.isSubmitting,
                    )

                    AppCheckbox(
                        checked = uiState.acceptedTerms,
                        onCheckedChange = { onEvent(AuthUiEvent.ToggleTerms(it)) },
                        label = stringResource(Res.string.auth_terms_acknowledgement),
                        enabled = !uiState.isSubmitting,
                    )
                    if (uiState.termsError) {
                        InlineError(message = stringResource(Res.string.auth_terms_required_error))
                    }

                    PrimaryButton(
                        text = stringResource(Res.string.auth_create_account_cta),
                        onClick = { onEvent(AuthUiEvent.SubmitCreateAccount) },
                        loading = uiState.isSubmitting,
                        fullWidth = true,
                    )
                }
            }

            OutlinedButton(
                text = stringResource(Res.string.auth_continue_google),
                onClick = { onEvent(AuthUiEvent.SubmitGoogleSignIn) },
                enabled = !uiState.isSubmitting,
                fullWidth = true,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.auth_have_account),
                    style = AppTheme.typography.body,
                    color = AppTheme.colors.onSurfaceVariant,
                )
                TextButton(
                    text = stringResource(Res.string.auth_sign_in_cta),
                    onClick = { onEvent(AuthUiEvent.Navigate(AppRoute.LOGIN)) },
                    enabled = !uiState.isSubmitting,
                )
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    uiState: AuthUiState,
    onEvent: (AuthUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .safeContentPadding(),
    ) {
        AppTopBar(
            title = stringResource(Res.string.auth_forgot_title),
            onNavigateBack = { onEvent(AuthUiEvent.Navigate(AppRoute.LOGIN)) },
        )
        AuthScreenShell(includeTopPadding = false) {
            Text(
                text = stringResource(Res.string.auth_forgot_subtitle),
                style = AppTheme.typography.body,
                color = AppTheme.colors.onSurfaceVariant,
            )

            AnimatedVisibility(visible = uiState.bannerError != null) {
                uiState.bannerError?.let { ErrorMessage(message = it.localizedMessage()) }
            }

            val sentEmail = uiState.resetEmailSentTo
            if (sentEmail != null) {
                SuccessMessage(message = stringResource(Res.string.auth_reset_sent_title))
                Text(
                    text = stringResource(Res.string.auth_reset_sent_body, sentEmail),
                    style = AppTheme.typography.body,
                    color = AppTheme.colors.onSurface,
                )
                val cooldown = uiState.resetCooldownSeconds
                OutlinedButton(
                    text = if (cooldown > 0) {
                        stringResource(Res.string.auth_resend_cooldown, cooldown)
                    } else {
                        stringResource(Res.string.auth_resend_reset)
                    },
                    onClick = { onEvent(AuthUiEvent.SubmitPasswordReset) },
                    enabled = cooldown == 0 && !uiState.isSubmitting,
                    loading = uiState.isSubmitting,
                    fullWidth = true,
                )
                PrimaryButton(
                    text = stringResource(Res.string.auth_back_to_login),
                    onClick = { onEvent(AuthUiEvent.Navigate(AppRoute.LOGIN)) },
                    fullWidth = true,
                )
            } else {
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md)) {
                        AppTextField(
                            value = uiState.email,
                            onValueChange = { onEvent(AuthUiEvent.UpdateEmail(it)) },
                            label = stringResource(Res.string.auth_email_label),
                            placeholder = stringResource(Res.string.auth_email_placeholder),
                            errorText = uiState.emailError?.localizedMessage(),
                            required = true,
                            enabled = !uiState.isSubmitting,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { onEvent(AuthUiEvent.SubmitPasswordReset) },
                            ),
                        )
                        PrimaryButton(
                            text = stringResource(Res.string.auth_send_reset_link),
                            onClick = { onEvent(AuthUiEvent.SubmitPasswordReset) },
                            loading = uiState.isSubmitting,
                            fullWidth = true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmailVerificationScreen(
    email: String,
    uiState: AuthUiState,
    onEvent: (AuthUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthScreenShell(modifier = modifier) {
        Text(
            text = stringResource(Res.string.auth_verify_title),
            style = AppTheme.typography.headline,
            color = AppTheme.colors.onBackground,
        )
        Text(
            text = stringResource(Res.string.auth_verify_subtitle, email),
            style = AppTheme.typography.body,
            color = AppTheme.colors.onSurfaceVariant,
        )
        if (uiState.verificationResent) {
            SuccessMessage(message = stringResource(Res.string.auth_verify_resent_notice))
        }
        uiState.bannerError?.let { ErrorMessage(message = it.localizedMessage()) }

        PrimaryButton(
            text = stringResource(Res.string.auth_verify_check),
            onClick = { onEvent(AuthUiEvent.RefreshVerification) },
            loading = uiState.isSubmitting,
            fullWidth = true,
        )
        OutlinedButton(
            text = stringResource(Res.string.auth_verify_resend),
            onClick = { onEvent(AuthUiEvent.ResendVerification) },
            enabled = !uiState.isSubmitting,
            fullWidth = true,
        )
        TextButton(
            text = stringResource(Res.string.auth_sign_out),
            onClick = { onEvent(AuthUiEvent.SignOut) },
            enabled = !uiState.isSubmitting,
        )
    }
}

@Composable
private fun AuthScreenShell(
    modifier: Modifier = Modifier,
    includeTopPadding: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val baseModifier = if (includeTopPadding) {
        modifier
            .fillMaxSize()
            .background(colors.background)
            .safeContentPadding()
    } else {
        modifier.fillMaxSize().background(colors.background)
    }

    Box(
        modifier = baseModifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(spacing.lg),
        contentAlignment = Alignment.TopCenter,
    ) {
        CenteredMaxWidthContainer(maxWidth = 480.dp) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.lg),
            ) {
                content()
            }
        }
    }
}
