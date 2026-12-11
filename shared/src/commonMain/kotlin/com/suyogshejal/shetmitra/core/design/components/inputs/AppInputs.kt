package com.suyogshejal.shetmitra.core.design.components.inputs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.cd_clear_search
import shetmitra.shared.generated.resources.cd_hide_password
import shetmitra.shared.generated.resources.cd_required_field
import shetmitra.shared.generated.resources.cd_show_password

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    errorText: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val colors = AppTheme.colors
    val isError = !errorText.isNullOrBlank()
    val requiredCd = stringResource(Res.string.cd_required_field)

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            isError = isError,
            shape = AppTheme.shapes.input,
            textStyle = AppTheme.typography.body,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            label = {
                Row {
                    Text(
                        text = label,
                        style = AppTheme.typography.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (required) {
                        Text(
                            text = " *",
                            style = AppTheme.typography.label,
                            color = colors.error,
                            modifier = Modifier.semantics { contentDescription = requiredCd },
                        )
                    }
                }
            },
            placeholder = placeholder?.let {
                { Text(text = it, style = AppTheme.typography.body) }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.outline,
                disabledBorderColor = colors.outlineVariant,
                errorBorderColor = colors.error,
                focusedLabelColor = colors.primary,
                unfocusedLabelColor = colors.onSurfaceVariant,
                errorLabelColor = colors.error,
                focusedTextColor = colors.onSurface,
                unfocusedTextColor = colors.onSurface,
                disabledTextColor = colors.onDisabled,
                focusedPlaceholderColor = colors.onSurfaceVariant,
                unfocusedPlaceholderColor = colors.onSurfaceVariant,
                focusedLeadingIconColor = colors.onSurfaceVariant,
                unfocusedLeadingIconColor = colors.onSurfaceVariant,
                focusedTrailingIconColor = colors.onSurfaceVariant,
                unfocusedTrailingIconColor = colors.onSurfaceVariant,
                cursorColor = colors.primary,
            ),
        )
        val message = errorText ?: supportingText
        if (!message.isNullOrBlank()) {
            Text(
                text = message,
                style = AppTheme.typography.caption,
                color = if (isError) colors.error else colors.onSurfaceVariant,
                modifier = Modifier.padding(
                    start = AppTheme.spacing.sm,
                    top = AppTheme.spacing.xs,
                ),
            )
        }
    }
}

@Composable
fun AppPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    errorText: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
) {
    var visible by remember { mutableStateOf(false) }
    val toggleCd = stringResource(
        if (visible) Res.string.cd_hide_password else Res.string.cd_show_password
    )

    AppTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        supportingText = supportingText,
        errorText = errorText,
        required = required,
        enabled = enabled,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
        ),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                AppGlyph(
                    kind = if (visible) AppGlyphKind.EYE_OFF else AppGlyphKind.EYE,
                    contentDescription = toggleCd,
                )
            }
        },
    )
}

@Composable
fun AppSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onSearch: () -> Unit = {},
) {
    val clearCd = stringResource(Res.string.cd_clear_search)
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        label = placeholder,
        modifier = modifier,
        enabled = enabled,
        leadingIcon = { AppGlyph(kind = AppGlyphKind.SEARCH) },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = { onValueChange("") }) {
                    AppGlyph(kind = AppGlyphKind.CLOSE, contentDescription = clearCd)
                }
            }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
    )
}

@Composable
fun AppNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    errorText: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
    allowDecimal: Boolean = true,
) {
    AppTextField(
        value = value,
        onValueChange = { next ->
            val filtered = next.filter { ch ->
                ch.isDigit() || (allowDecimal && ch == '.' && next.count { it == '.' } <= 1)
            }
            onValueChange(filtered)
        },
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        supportingText = supportingText,
        errorText = errorText,
        required = required,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (allowDecimal) KeyboardType.Decimal else KeyboardType.Number,
        ),
    )
}

@Composable
fun AppPhoneField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    errorText: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
) {
    AppTextField(
        value = value,
        onValueChange = { next ->
            onValueChange(next.filter { it.isDigit() || it == '+' || it == ' ' })
        },
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        supportingText = supportingText,
        errorText = errorText,
        required = required,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
    )
}

@Composable
fun AppTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    errorText: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
    minLines: Int = 3,
    maxLines: Int = 6,
) {
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        supportingText = supportingText,
        errorText = errorText,
        required = required,
        enabled = enabled,
        singleLine = false,
        minLines = minLines,
        maxLines = maxLines,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> AppDropdown(
    label: String,
    options: List<T>,
    selectedOption: T?,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    errorText: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = !expanded },
        modifier = modifier,
    ) {
        AppTextField(
            value = selectedOption?.let(optionLabel).orEmpty(),
            onValueChange = {},
            label = label,
            placeholder = placeholder,
            errorText = errorText,
            required = required,
            enabled = enabled,
            readOnly = true,
            trailingIcon = {
                AppGlyph(kind = AppGlyphKind.CHEVRON_DOWN)
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = enabled),
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.exposedDropdownSize(matchAnchorWidth = true),
            containerColor = AppTheme.colors.surface,
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = optionLabel(option),
                            style = AppTheme.typography.body,
                            color = AppTheme.colors.onSurface,
                        )
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                )
            }
        }
    }
}
