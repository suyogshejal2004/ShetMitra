package com.suyogshejal.shetmitra.core.design.components.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import com.suyogshejal.shetmitra.core.design.components.buttons.DestructiveButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_cancel
import shetmitra.shared.generated.resources.action_confirm
import shetmitra.shared.generated.resources.action_delete
import shetmitra.shared.generated.resources.action_ok

@Composable
fun ConfirmationDialog(
    title: String,
    description: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmText: String = stringResource(Res.string.action_confirm),
    dismissText: String = stringResource(Res.string.action_cancel),
    loading: Boolean = false,
) {
    AppAlertDialog(
        title = title,
        description = description,
        onDismiss = { if (!loading) onDismiss() },
        confirmButton = {
            PrimaryButton(
                text = confirmText,
                onClick = onConfirm,
                loading = loading,
            )
        },
        dismissButton = {
            TextButton(
                text = dismissText,
                onClick = onDismiss,
                enabled = !loading,
            )
        },
    )
}

@Composable
fun DestructiveConfirmationDialog(
    title: String,
    description: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmText: String = stringResource(Res.string.action_delete),
    dismissText: String = stringResource(Res.string.action_cancel),
    loading: Boolean = false,
) {
    AppAlertDialog(
        title = title,
        description = description,
        onDismiss = { if (!loading) onDismiss() },
        confirmButton = {
            DestructiveButton(
                text = confirmText,
                onClick = onConfirm,
                loading = loading,
            )
        },
        dismissButton = {
            TextButton(
                text = dismissText,
                onClick = onDismiss,
                enabled = !loading,
            )
        },
    )
}

@Composable
fun InformationDialog(
    title: String,
    description: String,
    onDismiss: () -> Unit,
    acknowledgeText: String = stringResource(Res.string.action_ok),
) {
    AppAlertDialog(
        title = title,
        description = description,
        onDismiss = onDismiss,
        confirmButton = {
            PrimaryButton(
                text = acknowledgeText,
                onClick = onDismiss,
            )
        },
    )
}

@Composable
fun AppAlertDialog(
    title: String,
    description: String,
    onDismiss: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
) {
    val colors = AppTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = AppTheme.shapes.dialog,
        containerColor = colors.surface,
        titleContentColor = colors.onSurface,
        textContentColor = colors.onSurfaceVariant,
        tonalElevation = AppTheme.elevation.dialog,
        title = {
            Text(text = title, style = AppTheme.typography.title)
        },
        text = {
            Text(text = description, style = AppTheme.typography.body)
        },
        confirmButton = confirmButton,
        dismissButton = dismissButton,
    )
}

@Composable
fun CustomDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmButton: (@Composable () -> Unit)? = null,
    dismissButton: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppTheme.shapes.dialog,
            color = colors.surface,
            contentColor = colors.onSurface,
            tonalElevation = AppTheme.elevation.dialog,
        ) {
            Column(
                modifier = Modifier.padding(spacing.lg),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                Text(
                    text = title,
                    style = AppTheme.typography.title,
                    color = colors.onSurface,
                )
                content()
                if (confirmButton != null || dismissButton != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        if (dismissButton != null) dismissButton()
                        if (confirmButton != null) confirmButton()
                    }
                }
            }
        }
    }
}
