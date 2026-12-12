package com.suyogshejal.shetmitra.core.design.components.inputs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.components.dialogs.CustomDialog
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_cancel
import shetmitra.shared.generated.resources.action_ok
import shetmitra.shared.generated.resources.action_select_date
import shetmitra.shared.generated.resources.action_select_time

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDatePickerField(
    label: String,
    formattedDate: String,
    initialSelectedMillis: Long?,
    onDateSelected: (Long) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    errorText: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
) {
    var open by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        AppTextField(
            value = formattedDate,
            onValueChange = {},
            label = label,
            placeholder = placeholder ?: stringResource(Res.string.action_select_date),
            errorText = errorText,
            required = required,
            enabled = enabled,
            readOnly = true,
            trailingIcon = { AppGlyph(kind = AppGlyphKind.CALENDAR) },
            modifier = Modifier.fillMaxWidth(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(enabled = enabled) { open = true },
        )
    }

    if (open) {
        AppDatePickerDialog(
            initialSelectedMillis = initialSelectedMillis,
            title = label,
            onDateSelected = {
                onDateSelected(it)
                open = false
            },
            onDismiss = { open = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDatePickerDialog(
    initialSelectedMillis: Long?,
    title: String = stringResource(Res.string.action_select_date),
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initialSelectedMillis)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            PrimaryButton(
                text = stringResource(Res.string.action_ok),
                onClick = {
                    state.selectedDateMillis?.let(onDateSelected)
                    onDismiss()
                },
            )
        },
        dismissButton = {
            TextButton(
                text = stringResource(Res.string.action_cancel),
                onClick = onDismiss,
            )
        },
    ) {
        DatePicker(
            state = state,
            title = {
                Text(
                    text = title,
                    style = AppTheme.typography.label,
                    color = AppTheme.colors.onSurfaceVariant,
                    modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp),
                )
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTimePickerField(
    label: String,
    formattedTime: String,
    initialHour: Int,
    initialMinute: Int,
    onTimeSelected: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    errorText: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
) {
    var open by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        AppTextField(
            value = formattedTime,
            onValueChange = {},
            label = label,
            placeholder = placeholder ?: stringResource(Res.string.action_select_time),
            errorText = errorText,
            required = required,
            enabled = enabled,
            readOnly = true,
            trailingIcon = { AppGlyph(kind = AppGlyphKind.CLOCK) },
            modifier = Modifier.fillMaxWidth(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(enabled = enabled) { open = true },
        )
    }

    if (open) {
        val state = rememberTimePickerState(
            initialHour = initialHour.coerceIn(0, 23),
            initialMinute = initialMinute.coerceIn(0, 59),
        )
        CustomDialog(
            title = label,
            onDismiss = { open = false },
            confirmButton = {
                PrimaryButton(
                    text = stringResource(Res.string.action_ok),
                    onClick = {
                        onTimeSelected(state.hour, state.minute)
                        open = false
                    },
                )
            },
            dismissButton = {
                TextButton(
                    text = stringResource(Res.string.action_cancel),
                    onClick = { open = false },
                )
            },
        ) {
            TimePicker(
                state = state,
                modifier = Modifier.padding(top = AppTheme.spacing.sm),
            )
        }
    }
}
