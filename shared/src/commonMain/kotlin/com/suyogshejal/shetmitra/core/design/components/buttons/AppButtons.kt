package com.suyogshejal.shetmitra.core.design.components.buttons

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedButton as M3OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton as M3TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.loading.ButtonLoadingIndicator
import com.suyogshejal.shetmitra.core.design.theme.AppTheme

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val interactive = enabled && !loading
    Button(
        onClick = { if (!loading) onClick() },
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minHeight = 48.dp),
        enabled = interactive,
        shape = AppTheme.shapes.button,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            disabledContainerColor = if (loading) colors.primary.copy(alpha = 0.75f) else colors.disabled,
            disabledContentColor = if (loading) colors.onPrimary else colors.onDisabled,
        ),
        contentPadding = PaddingValues(
            horizontal = AppTheme.spacing.lg,
            vertical = AppTheme.spacing.md,
        ),
    ) {
        ButtonContent(
            text = text,
            loading = loading,
            loadingColor = colors.onPrimary,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val interactive = enabled && !loading
    FilledTonalButton(
        onClick = { if (!loading) onClick() },
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minHeight = 48.dp),
        enabled = interactive,
        shape = AppTheme.shapes.button,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = colors.secondary,
            contentColor = colors.onSecondary,
            disabledContainerColor = if (loading) colors.secondary.copy(alpha = 0.75f) else colors.disabled,
            disabledContentColor = if (loading) colors.onSecondary else colors.onDisabled,
        ),
        contentPadding = PaddingValues(
            horizontal = AppTheme.spacing.lg,
            vertical = AppTheme.spacing.md,
        ),
    ) {
        ButtonContent(
            text = text,
            loading = loading,
            loadingColor = colors.onSecondary,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
        )
    }
}

@Composable
fun OutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val interactive = enabled && !loading
    M3OutlinedButton(
        onClick = { if (!loading) onClick() },
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minHeight = 48.dp),
        enabled = interactive,
        shape = AppTheme.shapes.button,
        border = BorderStroke(
            width = 1.dp,
            color = if (interactive) colors.outline else colors.outlineVariant,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = colors.primary,
            disabledContentColor = if (loading) colors.primary else colors.onDisabled,
        ),
        contentPadding = PaddingValues(
            horizontal = AppTheme.spacing.lg,
            vertical = AppTheme.spacing.md,
        ),
    ) {
        ButtonContent(
            text = text,
            loading = loading,
            loadingColor = colors.primary,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
        )
    }
}

@Composable
fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val interactive = enabled && !loading
    M3TextButton(
        onClick = { if (!loading) onClick() },
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        enabled = interactive,
        shape = AppTheme.shapes.button,
        colors = ButtonDefaults.textButtonColors(
            contentColor = colors.primary,
            disabledContentColor = colors.onDisabled,
        ),
    ) {
        ButtonContent(
            text = text,
            loading = loading,
            loadingColor = colors.primary,
            leadingIcon = leadingIcon,
            trailingIcon = null,
        )
    }
}

@Composable
fun TonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val interactive = enabled && !loading
    FilledTonalButton(
        onClick = { if (!loading) onClick() },
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minHeight = 48.dp),
        enabled = interactive,
        shape = AppTheme.shapes.button,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer,
            disabledContainerColor = colors.disabled,
            disabledContentColor = colors.onDisabled,
        ),
        contentPadding = PaddingValues(
            horizontal = AppTheme.spacing.lg,
            vertical = AppTheme.spacing.md,
        ),
    ) {
        ButtonContent(
            text = text,
            loading = loading,
            loadingColor = colors.onSecondaryContainer,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
        )
    }
}

@Composable
fun DestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val interactive = enabled && !loading
    Button(
        onClick = { if (!loading) onClick() },
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minHeight = 48.dp),
        enabled = interactive,
        shape = AppTheme.shapes.button,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.error,
            contentColor = colors.onError,
            disabledContainerColor = if (loading) colors.error.copy(alpha = 0.75f) else colors.disabled,
            disabledContentColor = if (loading) colors.onError else colors.onDisabled,
        ),
        contentPadding = PaddingValues(
            horizontal = AppTheme.spacing.lg,
            vertical = AppTheme.spacing.md,
        ),
    ) {
        ButtonContent(
            text = text,
            loading = loading,
            loadingColor = colors.onError,
            leadingIcon = leadingIcon,
            trailingIcon = null,
        )
    }
}

@Composable
fun AppIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: @Composable () -> Unit,
) {
    val colors = AppTheme.colors
    FilledTonalIconButton(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .semantics { this.contentDescription = contentDescription },
        enabled = enabled,
        shape = AppTheme.shapes.smallControl,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer,
            disabledContainerColor = colors.disabled,
            disabledContentColor = colors.onDisabled,
        ),
        content = icon,
    )
}

@Composable
fun AppFloatingActionButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    val colors = AppTheme.colors
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier.semantics { this.contentDescription = contentDescription },
        shape = AppTheme.shapes.card,
        containerColor = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = AppTheme.elevation.raised,
        ),
        content = icon,
    )
}

@Composable
private fun ButtonContent(
    text: String,
    loading: Boolean,
    loadingColor: Color,
    leadingIcon: (@Composable () -> Unit)?,
    trailingIcon: (@Composable () -> Unit)?,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm),
    ) {
        if (loading) {
            ButtonLoadingIndicator(color = loadingColor)
        } else if (leadingIcon != null) {
            leadingIcon()
        }
        Text(
            text = text,
            style = AppTheme.typography.label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!loading && trailingIcon != null) {
            trailingIcon()
        }
    }
}
