package com.suyogshejal.shetmitra.features.auth

import androidx.compose.runtime.Composable
import com.suyogshejal.shetmitra.core.auth.AuthError
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.err_auth_account_collision
import shetmitra.shared.generated.resources.err_auth_cancelled
import shetmitra.shared.generated.resources.err_auth_config
import shetmitra.shared.generated.resources.err_auth_credential_in_use
import shetmitra.shared.generated.resources.err_auth_email_in_use
import shetmitra.shared.generated.resources.err_auth_empty_name
import shetmitra.shared.generated.resources.err_auth_empty_password
import shetmitra.shared.generated.resources.err_auth_expired_code
import shetmitra.shared.generated.resources.err_auth_google_failed
import shetmitra.shared.generated.resources.err_auth_invalid_code
import shetmitra.shared.generated.resources.err_auth_invalid_credentials
import shetmitra.shared.generated.resources.err_auth_invalid_email
import shetmitra.shared.generated.resources.err_auth_linking_failed
import shetmitra.shared.generated.resources.err_auth_network
import shetmitra.shared.generated.resources.err_auth_operation_not_allowed
import shetmitra.shared.generated.resources.err_auth_password_mismatch
import shetmitra.shared.generated.resources.err_auth_reauth_required
import shetmitra.shared.generated.resources.err_auth_session_expired
import shetmitra.shared.generated.resources.err_auth_too_many_requests
import shetmitra.shared.generated.resources.err_auth_unexpected
import shetmitra.shared.generated.resources.err_auth_user_not_found
import shetmitra.shared.generated.resources.err_auth_weak_password

fun AuthError.toStringResource(): StringResource = when (this) {
    AuthError.InvalidEmail -> Res.string.err_auth_invalid_email
    AuthError.WeakPassword -> Res.string.err_auth_weak_password
    AuthError.PasswordMismatch -> Res.string.err_auth_password_mismatch
    AuthError.EmptyName -> Res.string.err_auth_empty_name
    AuthError.EmptyPassword -> Res.string.err_auth_empty_password
    AuthError.CancelledByUser -> Res.string.err_auth_cancelled
    AuthError.InvalidCredentials -> Res.string.err_auth_invalid_credentials
    AuthError.WrongPassword -> Res.string.err_auth_invalid_credentials
    AuthError.UserNotFound -> Res.string.err_auth_user_not_found
    AuthError.EmailAlreadyInUse -> Res.string.err_auth_email_in_use
    AuthError.CredentialAlreadyInUse -> Res.string.err_auth_credential_in_use
    AuthError.AccountCollision -> Res.string.err_auth_account_collision
    AuthError.OperationNotAllowed -> Res.string.err_auth_operation_not_allowed
    AuthError.InvalidVerificationCode -> Res.string.err_auth_invalid_code
    AuthError.ExpiredVerificationCode -> Res.string.err_auth_expired_code
    AuthError.ReauthenticationRequired -> Res.string.err_auth_reauth_required
    AuthError.SessionExpired -> Res.string.err_auth_session_expired
    AuthError.TooManyRequests -> Res.string.err_auth_too_many_requests
    AuthError.NetworkUnavailable -> Res.string.err_auth_network
    AuthError.GoogleSignInFailed -> Res.string.err_auth_google_failed
    AuthError.AccountLinkingFailed -> Res.string.err_auth_linking_failed
    AuthError.ConfigurationError -> Res.string.err_auth_config
    is AuthError.Unexpected -> Res.string.err_auth_unexpected
}

@Composable
fun AuthError.localizedMessage(): String = stringResource(toStringResource())
