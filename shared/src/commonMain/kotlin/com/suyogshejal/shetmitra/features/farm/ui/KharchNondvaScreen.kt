package com.suyogshejal.shetmitra.features.farm.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.feedback.ErrorMessage
import com.suyogshejal.shetmitra.core.design.components.feedback.WarningMessage
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.components.inputs.AppDatePickerDialog
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.core.media.MediaPickResult
import com.suyogshejal.shetmitra.core.media.rememberMediaLauncher
import com.suyogshejal.shetmitra.features.farm.domain.ExpenseCategory
import com.suyogshejal.shetmitra.features.farm.domain.ExpenseSession
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.BasicLocaleFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_cancel
import shetmitra.shared.generated.resources.expense_add_title
import shetmitra.shared.generated.resources.expense_amount_label
import shetmitra.shared.generated.resources.expense_category_label
import shetmitra.shared.generated.resources.expense_custom_category_hint
import shetmitra.shared.generated.resources.expense_date_label
import shetmitra.shared.generated.resources.expense_edit_title
import shetmitra.shared.generated.resources.expense_error_amount
import shetmitra.shared.generated.resources.expense_error_custom_category
import shetmitra.shared.generated.resources.expense_notes_hint
import shetmitra.shared.generated.resources.expense_notes_label
import shetmitra.shared.generated.resources.expense_photos_hint
import shetmitra.shared.generated.resources.expense_photos_label
import shetmitra.shared.generated.resources.expense_save_cta
import shetmitra.shared.generated.resources.expense_scope_general
import shetmitra.shared.generated.resources.expense_scope_label
import shetmitra.shared.generated.resources.fert_add_more_photo
import shetmitra.shared.generated.resources.fert_remove_photo
import shetmitra.shared.generated.resources.photo_permission_denied
import shetmitra.shared.generated.resources.photo_pick_gallery
import shetmitra.shared.generated.resources.photo_preview_title
import shetmitra.shared.generated.resources.spray_optional_tag
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

private const val MAX_EXPENSE_PHOTOS = 3

@OptIn(ExperimentalTime::class, ExperimentalLayoutApi::class)
@Composable
fun KharchNondvaScreen(
    uiState: FarmUiState,
    initialSession: ExpenseSession?,
    effects: Flow<FarmUiEffect>,
    language: AppLanguage,
    onEvent: (FarmUiEvent) -> Unit,
    onDone: () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    val est = uiState.selectedEstablishment
    val farm = uiState.selectedFarm

    LaunchedEffect(effects) {
        effects.collectLatest { effect ->
            if (effect is FarmUiEffect.Saved) {
                onDone()
            }
        }
    }

    var dateMillis by remember(initialSession?.id) {
        mutableLongStateOf(initialSession?.occurredAtEpochMs ?: Clock.System.now().toEpochMilliseconds())
    }
    var showDatePicker by remember { mutableStateOf(false) }

    var cropScoped by remember(initialSession?.id, uiState.expenseDefaultCropScoped, est?.id) {
        mutableStateOf(
            when {
                initialSession != null -> initialSession.establishmentId != null && est != null
                est != null -> uiState.expenseDefaultCropScoped
                else -> false
            },
        )
    }

    var category by remember(initialSession?.id) {
        mutableStateOf(initialSession?.category ?: ExpenseCategory.LABOUR)
    }
    var customCategory by remember(initialSession?.id) {
        mutableStateOf(initialSession?.customCategory.orEmpty())
    }
    var amountText by remember(initialSession?.id) {
        mutableStateOf(initialSession?.amount?.let(::formatExpNum).orEmpty())
    }
    var notesText by remember(initialSession?.id) {
        mutableStateOf(initialSession?.notes.orEmpty())
    }

    val photoUris = remember(initialSession?.id) {
        mutableStateListOf<String>().apply {
            initialSession?.photoUris?.take(MAX_EXPENSE_PHOTOS)?.let(::addAll)
        }
    }
    var previewPhotoPath by remember { mutableStateOf<String?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }
    var mediaError by remember { mutableStateOf<String?>(null) }
    var showValidationErrors by remember { mutableStateOf(false) }

    val mediaLauncher = rememberMediaLauncher { result ->
        when (result) {
            is MediaPickResult.Success -> {
                val remaining = (MAX_EXPENSE_PHOTOS - photoUris.size).coerceAtLeast(0)
                result.media.map { it.localPath }.take(remaining).forEach { path ->
                    if (path !in photoUris) photoUris.add(path)
                }
                permissionDenied = false
                mediaError = null
            }
            MediaPickResult.Cancelled -> Unit
            is MediaPickResult.PermissionDenied -> permissionDenied = true
            is MediaPickResult.Error -> mediaError = result.reason
        }
    }

    val parsedAmount = amountText.trim().toDoubleOrNull()
    val customCategoryInvalid = category == ExpenseCategory.OTHER && customCategory.isBlank()
    val amountInvalid = parsedAmount == null || parsedAmount <= 0.0
    val canSave = !uiState.isSubmitting && !customCategoryInvalid && !amountInvalid
    val currencySymbol = BasicLocaleFormatter.currencySymbol(uiState.currencyCode)

    Scaffold(
        modifier = Modifier.fillMaxSize().background(colors.background).imePadding(),
        containerColor = colors.background,
        topBar = {
            Surface(color = colors.background) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = spacing.md, vertical = spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        onClick = onDone,
                        shape = CircleShape,
                        color = colors.surfaceVariant,
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AppGlyph(kind = AppGlyphKind.ARROW_BACK, size = 18.dp)
                        }
                    }
                    Text(
                        text = stringResource(
                            if (initialSession == null) Res.string.expense_add_title else Res.string.expense_edit_title,
                        ),
                        style = typography.title.copy(fontWeight = FontWeight.Bold),
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(horizontal = spacing.md),
                    )
                    Surface(
                        onClick = onDone,
                        shape = CircleShape,
                        color = colors.surfaceVariant,
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AppGlyph(kind = AppGlyphKind.CLOSE, size = 18.dp)
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = colors.surface,
                shadowElevation = 8.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                    HorizontalDivider(color = colors.outlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.md, vertical = spacing.sm),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        OutlinedButton(
                            text = stringResource(Res.string.action_cancel),
                            onClick = onDone,
                            enabled = !uiState.isSubmitting,
                            modifier = Modifier.weight(1f),
                        )
                        PrimaryButton(
                            text = stringResource(Res.string.expense_save_cta),
                            onClick = {
                                if (!canSave) {
                                    showValidationErrors = true
                                    return@PrimaryButton
                                }
                                onEvent(
                                    FarmUiEvent.SaveExpenseSession(
                                        existingId = initialSession?.id,
                                        cropScoped = cropScoped && est != null,
                                        occurredAtEpochMs = dateMillis,
                                        category = category,
                                        customCategory = customCategory,
                                        amount = parsedAmount!!,
                                        notes = notesText,
                                        photoUri = photoUris.takeIf { it.isNotEmpty() }?.joinToString("\n"),
                                    ),
                                )
                            },
                            enabled = !uiState.isSubmitting,
                            loading = uiState.isSubmitting,
                            modifier = Modifier.weight(1.4f),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        CenteredMaxWidthContainer(maxWidth = 640.dp) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.md, vertical = spacing.sm)
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                uiState.error?.let { err ->
                    ErrorMessage(message = err.localizedText())
                }

                // Scope Selector: Crop vs General Farm
                if (est != null) {
                    ExpFieldBlock(label = stringResource(Res.string.expense_scope_label)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        ) {
                            val cropLabel = est.resolvedDisplayName()
                            ExpScopePill(
                                label = cropLabel,
                                selected = cropScoped,
                                onClick = { cropScoped = true },
                                modifier = Modifier.weight(1f),
                            )
                            ExpScopePill(
                                label = farm?.name?.takeIf { it.isNotBlank() } ?: stringResource(Res.string.expense_scope_general),
                                selected = !cropScoped,
                                onClick = { cropScoped = false },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // 1. Date
                ExpFieldBlock(label = stringResource(Res.string.expense_date_label)) {
                    Surface(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceVariant,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        ) {
                            AppGlyph(kind = AppGlyphKind.CALENDAR, size = 18.dp)
                            Text(
                                text = formatEpochMillisDate(dateMillis, language),
                                style = typography.body,
                                color = colors.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            AppGlyph(kind = AppGlyphKind.CHEVRON_DOWN, size = 18.dp)
                        }
                    }
                }

                // 2. Category Selection + Conditional Custom Input
                ExpFieldBlock(
                    label = stringResource(Res.string.expense_category_label),
                    errorText = if (showValidationErrors && customCategoryInvalid) {
                        stringResource(Res.string.expense_error_custom_category)
                    } else {
                        null
                    },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                            verticalArrangement = Arrangement.spacedBy(spacing.xs),
                            maxItemsInEachRow = 3,
                        ) {
                            ExpenseCategory.entries.forEach { cat ->
                                val selected = category == cat
                                Surface(
                                    onClick = { category = cat },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) colors.primaryContainer else colors.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) colors.primary else colors.outlineVariant,
                                    ),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = spacing.sm, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        CompositionLocalProvider(
                                            LocalContentColor provides if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                        ) {
                                            AppGlyph(kind = cat.glyphKind(), size = 18.dp)
                                        }
                                        Text(
                                            text = cat.localizedLabel(),
                                            style = typography.label.copy(
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            ),
                                            color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = category == ExpenseCategory.OTHER) {
                            ExpInputBox(
                                value = customCategory,
                                onValueChange = { customCategory = it },
                                placeholder = stringResource(Res.string.expense_custom_category_hint),
                                isError = showValidationErrors && customCategoryInvalid,
                            )
                        }
                    }
                }

                // 3. Amount
                ExpFieldBlock(
                    label = stringResource(Res.string.expense_amount_label),
                    errorText = if (showValidationErrors && amountInvalid) {
                        stringResource(Res.string.expense_error_amount)
                    } else {
                        null
                    },
                ) {
                    ExpInputBox(
                        value = amountText,
                        onValueChange = { amountText = filterExpNumber(it) },
                        placeholder = "0",
                        keyboardType = KeyboardType.Decimal,
                        leadingText = currencySymbol,
                        isError = showValidationErrors && amountInvalid,
                    )
                }

                // 4. Notes / Observation
                ExpFieldBlock(
                    label = stringResource(Res.string.expense_notes_label),
                    trailingLabel = stringResource(Res.string.spray_optional_tag),
                ) {
                    ExpInputBox(
                        value = notesText,
                        onValueChange = { notesText = it },
                        placeholder = stringResource(Res.string.expense_notes_hint),
                        singleLine = false,
                        minHeightDp = 92,
                    )
                }

                // 5. Photos (Max 3)
                AnimatedVisibility(visible = permissionDenied) {
                    WarningMessage(message = stringResource(Res.string.photo_permission_denied))
                }
                mediaError?.let { WarningMessage(message = it) }

                if (photoUris.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        photoUris.forEachIndexed { idx, path ->
                            Box(modifier = Modifier.size(92.dp)) {
                                LocalCropPhoto(
                                    localFilePath = path,
                                    contentDescription = stringResource(Res.string.photo_preview_title),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { previewPhotoPath = path },
                                )
                                Surface(
                                    onClick = { photoUris.removeAt(idx) },
                                    shape = CircleShape,
                                    color = colors.surface.copy(alpha = 0.92f),
                                    contentColor = colors.onSurface,
                                    border = BorderStroke(1.dp, colors.outlineVariant),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(24.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        AppGlyph(
                                            kind = AppGlyphKind.CLOSE,
                                            size = 14.dp,
                                            contentDescription = stringResource(Res.string.fert_remove_photo),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (photoUris.size < MAX_EXPENSE_PHOTOS) {
                    Surface(
                        onClick = { mediaLauncher.launchCamera() },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.md, vertical = spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.successContainer,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CompositionLocalProvider(LocalContentColor provides colors.success) {
                                        AppGlyph(kind = AppGlyphKind.CAMERA, size = 20.dp)
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (photoUris.isEmpty()) {
                                        stringResource(Res.string.expense_photos_label)
                                    } else {
                                        "${stringResource(Res.string.fert_add_more_photo)} (${photoUris.size}/$MAX_EXPENSE_PHOTOS)"
                                    },
                                    style = typography.label,
                                    color = colors.success,
                                )
                                Text(
                                    text = stringResource(Res.string.expense_photos_hint),
                                    style = typography.caption,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Surface(
                                onClick = {
                                    val remaining = (MAX_EXPENSE_PHOTOS - photoUris.size).coerceAtLeast(0)
                                    if (remaining > 0) {
                                        mediaLauncher.launchGallery(
                                            allowMultiple = remaining > 1,
                                            maxItems = remaining,
                                        )
                                    }
                                },
                                shape = CircleShape,
                                color = colors.surfaceVariant,
                                modifier = Modifier.size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    AppGlyph(
                                        kind = AppGlyphKind.GALLERY,
                                        size = 18.dp,
                                        contentDescription = stringResource(Res.string.photo_pick_gallery),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(spacing.md))
            }
        }
    }

    if (showDatePicker) {
        AppDatePickerDialog(
            initialSelectedMillis = dateMillis,
            onDateSelected = {
                dateMillis = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }

    previewPhotoPath?.let { path ->
        Dialog(
            onDismissRequest = { previewPhotoPath = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.onSurface.copy(alpha = 0.92f))
                    .clickable { previewPhotoPath = null }
                    .padding(spacing.lg),
                contentAlignment = Alignment.Center,
            ) {
                LocalCropPhoto(
                    localFilePath = path,
                    contentDescription = stringResource(Res.string.photo_preview_title),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun ExpScopePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.primaryContainer else colors.surfaceVariant,
        border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant),
        modifier = modifier.height(44.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(
                text = label,
                style = typography.label.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
                color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ExpFieldBlock(
    label: String,
    modifier: Modifier = Modifier,
    trailingLabel: String? = null,
    errorText: String? = null,
    content: @Composable () -> Unit,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = typography.label,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (trailingLabel != null) {
                Text(
                    text = trailingLabel,
                    style = typography.caption,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        content()
        if (errorText != null) {
            Text(
                text = errorText,
                style = typography.caption,
                color = colors.error,
            )
        }
    }
}

@Composable
private fun ExpInputBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minHeightDp: Int = 52,
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingText: String? = null,
    isError: Boolean = false,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceVariant,
        border = BorderStroke(1.dp, if (isError) colors.error else colors.outlineVariant),
        modifier = modifier.fillMaxWidth().heightIn(min = minHeightDp.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.md, vertical = 14.dp),
            verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            if (leadingText != null) {
                Text(
                    text = leadingText,
                    style = typography.body,
                    color = colors.onSurfaceVariant,
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = typography.body,
                        color = colors.onSurfaceVariant,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    textStyle = typography.body.copy(color = colors.onSurface),
                    cursorBrush = SolidColor(colors.primary),
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private fun filterExpNumber(input: String): String =
    input.filter { ch ->
        ch.isDigit() || (ch == '.' && input.count { it == '.' } <= 1)
    }

private fun formatExpNum(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
