package com.suyogshejal.shetmitra.core.design.components.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_retry
import shetmitra.shared.generated.resources.empty_default_description
import shetmitra.shared.generated.resources.empty_default_title
import shetmitra.shared.generated.resources.empty_nodata_description
import shetmitra.shared.generated.resources.empty_nodata_title
import shetmitra.shared.generated.resources.empty_search_description
import shetmitra.shared.generated.resources.empty_search_title
import shetmitra.shared.generated.resources.error_network_description
import shetmitra.shared.generated.resources.error_network_title
import shetmitra.shared.generated.resources.state_error_generic

@Composable
fun EmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        if (icon != null) icon()
        Text(
            text = title,
            style = AppTheme.typography.title,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = description,
            style = AppTheme.typography.body,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (primaryActionLabel != null && onPrimaryAction != null) {
            PrimaryButton(text = primaryActionLabel, onClick = onPrimaryAction)
        }
        if (secondaryActionLabel != null && onSecondaryAction != null) {
            OutlinedButton(text = secondaryActionLabel, onClick = onSecondaryAction)
        }
    }
}

@Composable
fun EmptyListState(
    modifier: Modifier = Modifier,
    title: String = stringResource(Res.string.empty_default_title),
    description: String = stringResource(Res.string.empty_default_description),
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    EmptyState(
        title = title,
        description = description,
        modifier = modifier,
        icon = { AppGlyph(kind = AppGlyphKind.RECORDS) },
        primaryActionLabel = actionLabel,
        onPrimaryAction = onAction,
    )
}

@Composable
fun EmptySearchState(
    modifier: Modifier = Modifier,
    title: String = stringResource(Res.string.empty_search_title),
    description: String = stringResource(Res.string.empty_search_description),
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    EmptyState(
        title = title,
        description = description,
        modifier = modifier,
        icon = { AppGlyph(kind = AppGlyphKind.SEARCH) },
        primaryActionLabel = actionLabel,
        onPrimaryAction = onAction,
    )
}

@Composable
fun NoDataState(
    modifier: Modifier = Modifier,
    title: String = stringResource(Res.string.empty_nodata_title),
    description: String = stringResource(Res.string.empty_nodata_description),
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    EmptyState(
        title = title,
        description = description,
        modifier = modifier,
        icon = { AppGlyph(kind = AppGlyphKind.INFO) },
        primaryActionLabel = actionLabel,
        onPrimaryAction = onAction,
    )
}

@Composable
fun InlineError(
    message: String,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm),
    ) {
        AppGlyph(kind = AppGlyphKind.ERROR)
        Text(
            text = message,
            style = AppTheme.typography.caption,
            color = colors.error,
        )
    }
}

@Composable
fun ErrorState(
    message: String = stringResource(Res.string.state_error_generic),
    modifier: Modifier = Modifier,
    retryLabel: String = stringResource(Res.string.action_retry),
    onRetry: (() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        AppGlyph(kind = AppGlyphKind.ERROR)
        Text(
            text = message,
            style = AppTheme.typography.body,
            color = colors.error,
            textAlign = TextAlign.Center,
        )
        if (onRetry != null) {
            PrimaryButton(
                text = retryLabel,
                onClick = onRetry,
                leadingIcon = { AppGlyph(kind = AppGlyphKind.REFRESH) },
            )
        }
    }
}

@Composable
fun NetworkErrorState(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EmptyState(
        title = stringResource(Res.string.error_network_title),
        description = stringResource(Res.string.error_network_description),
        modifier = modifier,
        icon = { AppGlyph(kind = AppGlyphKind.WARNING) },
        primaryActionLabel = stringResource(Res.string.action_retry),
        onPrimaryAction = onRetry,
    )
}

@Composable
fun RetryState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ErrorState(
        message = message,
        onRetry = onRetry,
        modifier = modifier,
    )
}

@Composable
fun SuccessMessage(
    message: String,
    modifier: Modifier = Modifier,
) {
    FeedbackBanner(
        message = message,
        containerColor = AppTheme.colors.successContainer,
        contentColor = AppTheme.colors.onSuccessContainer,
        iconKind = AppGlyphKind.CHECK,
        modifier = modifier,
    )
}

@Composable
fun WarningMessage(
    message: String,
    modifier: Modifier = Modifier,
) {
    FeedbackBanner(
        message = message,
        containerColor = AppTheme.colors.warningContainer,
        contentColor = AppTheme.colors.onWarningContainer,
        iconKind = AppGlyphKind.WARNING,
        modifier = modifier,
    )
}

@Composable
fun InfoMessage(
    message: String,
    modifier: Modifier = Modifier,
) {
    FeedbackBanner(
        message = message,
        containerColor = AppTheme.colors.infoContainer,
        contentColor = AppTheme.colors.onInfoContainer,
        iconKind = AppGlyphKind.INFO,
        modifier = modifier,
    )
}

@Composable
fun ErrorMessage(
    message: String,
    modifier: Modifier = Modifier,
) {
    FeedbackBanner(
        message = message,
        containerColor = AppTheme.colors.errorContainer,
        contentColor = AppTheme.colors.onErrorContainer,
        iconKind = AppGlyphKind.ERROR,
        modifier = modifier,
    )
}

@Composable
private fun FeedbackBanner(
    message: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    iconKind: AppGlyphKind,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppTheme.shapes.card,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier.padding(AppTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm),
        ) {
            AppGlyph(kind = iconKind)
            Text(
                text = message,
                style = AppTheme.typography.body,
                color = contentColor,
            )
        }
    }
}

@Composable
fun AppSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    SnackbarHost(
        hostState = hostState,
        modifier = modifier,
    ) { data ->
        Snackbar(
            snackbarData = data,
            shape = AppTheme.shapes.card,
            containerColor = colors.inverseSurface,
            contentColor = colors.inverseOnSurface,
            actionColor = colors.primary,
        )
    }
}
