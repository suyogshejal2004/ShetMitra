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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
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
import com.suyogshejal.shetmitra.features.farm.domain.AreaUnit
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationDurationUnit
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationMethod
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationSession
import com.suyogshejal.shetmitra.features.farm.domain.WaterSource
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.BasicLocaleFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_cancel
import shetmitra.shared.generated.resources.farm_notes_label
import shetmitra.shared.generated.resources.fert_add_more_photo
import shetmitra.shared.generated.resources.fert_remove_photo
import shetmitra.shared.generated.resources.fert_unit_label
import shetmitra.shared.generated.resources.irrigation_add_title
import shetmitra.shared.generated.resources.irrigation_area_label
import shetmitra.shared.generated.resources.irrigation_custom_method_hint
import shetmitra.shared.generated.resources.irrigation_custom_method_label
import shetmitra.shared.generated.resources.irrigation_custom_source_hint
import shetmitra.shared.generated.resources.irrigation_custom_source_label
import shetmitra.shared.generated.resources.irrigation_date_label
import shetmitra.shared.generated.resources.irrigation_duration_hint
import shetmitra.shared.generated.resources.irrigation_duration_label
import shetmitra.shared.generated.resources.irrigation_edit_title
import shetmitra.shared.generated.resources.irrigation_error_area
import shetmitra.shared.generated.resources.irrigation_error_custom_method
import shetmitra.shared.generated.resources.irrigation_error_custom_source
import shetmitra.shared.generated.resources.irrigation_error_duration
import shetmitra.shared.generated.resources.irrigation_error_expense
import shetmitra.shared.generated.resources.irrigation_expense_label
import shetmitra.shared.generated.resources.irrigation_method_label
import shetmitra.shared.generated.resources.irrigation_notes_hint
import shetmitra.shared.generated.resources.irrigation_photos_hint
import shetmitra.shared.generated.resources.irrigation_photos_label
import shetmitra.shared.generated.resources.irrigation_save_cta
import shetmitra.shared.generated.resources.irrigation_source_label
import shetmitra.shared.generated.resources.photo_permission_denied
import shetmitra.shared.generated.resources.photo_pick_gallery
import shetmitra.shared.generated.resources.photo_preview_title
import shetmitra.shared.generated.resources.spray_logging_for_crop
import shetmitra.shared.generated.resources.spray_optional_tag
import shetmitra.shared.generated.resources.spray_within_area_fmt
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

private const val MAX_IRRIGATION_PHOTOS = 2

@OptIn(ExperimentalTime::class)
@Composable
fun SinchanaNondvaScreen(
    uiState: FarmUiState,
    initialSession: IrrigationSession?,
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
        mutableLongStateOf(initialSession?.irrigatedAtEpochMs ?: Clock.System.now().toEpochMilliseconds())
    }
    var showDatePicker by remember { mutableStateOf(false) }

    var method by remember(initialSession?.id) {
        mutableStateOf(initialSession?.method ?: IrrigationMethod.DRIP)
    }
    var customMethod by remember(initialSession?.id) {
        mutableStateOf(initialSession?.customMethod.orEmpty())
    }

    var waterSource by remember(initialSession?.id) {
        mutableStateOf(initialSession?.waterSource ?: WaterSource.WELL)
    }
    var customWaterSource by remember(initialSession?.id) {
        mutableStateOf(initialSession?.customWaterSource.orEmpty())
    }

    var durationText by remember(initialSession?.id) {
        mutableStateOf(initialSession?.durationValue?.let(::formatIrrNum).orEmpty())
    }
    var durationUnit by remember(initialSession?.id) {
        mutableStateOf(initialSession?.durationUnit ?: IrrigationDurationUnit.HOURS)
    }

    var areaText by remember(initialSession?.id, est?.id) {
        mutableStateOf(
            initialSession?.irrigatedArea?.let(::formatIrrNum)
                ?: est?.cultivationArea?.let(::formatIrrNum)
                ?: "",
        )
    }
    var areaUnit by remember(initialSession?.id, est?.id) {
        mutableStateOf(initialSession?.areaUnit ?: AreaUnit.ACRE)
    }

    var expenseText by remember(initialSession?.id) {
        mutableStateOf(initialSession?.expense?.let(::formatIrrNum).orEmpty())
    }
    var notesText by remember(initialSession?.id) {
        mutableStateOf(initialSession?.notes.orEmpty())
    }

    val photoUris = remember(initialSession?.id) {
        mutableStateListOf<String>().apply {
            initialSession?.photoUris?.take(MAX_IRRIGATION_PHOTOS)?.let(::addAll)
        }
    }
    var previewPhotoPath by remember { mutableStateOf<String?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }
    var mediaError by remember { mutableStateOf<String?>(null) }
    var showValidationErrors by remember { mutableStateOf(false) }

    val mediaLauncher = rememberMediaLauncher { result ->
        when (result) {
            is MediaPickResult.Success -> {
                val remaining = (MAX_IRRIGATION_PHOTOS - photoUris.size).coerceAtLeast(0)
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

    val areaUnitLabels = AreaUnit.entries.associateWith { it.localizedLabel() }
    val methodLabels = IrrigationMethod.entries.associateWith { it.localizedLabel() }
    val sourceLabels = WaterSource.entries.associateWith { it.localizedLabel() }
    val durationUnitLabels = IrrigationDurationUnit.entries.associateWith { it.localizedLabel() }

    val parsedDuration = durationText.toDoubleOrNull()
    val parsedArea = areaText.toDoubleOrNull()
    val trimmedExpense = expenseText.trim()
    val parsedExpense = if (trimmedExpense.isEmpty()) null else trimmedExpense.toDoubleOrNull()

    val customMethodInvalid = method == IrrigationMethod.OTHER && customMethod.isBlank()
    val customSourceInvalid = waterSource == WaterSource.OTHER && customWaterSource.isBlank()
    val durationInvalid = parsedDuration == null || parsedDuration <= 0.0
    val areaInvalid = parsedArea == null || parsedArea <= 0.0
    val expenseInvalid = trimmedExpense.isNotEmpty() && (parsedExpense == null || parsedExpense < 0.0)

    val canSave = !uiState.isSubmitting &&
        !customMethodInvalid &&
        !customSourceInvalid &&
        !durationInvalid &&
        !areaInvalid &&
        !expenseInvalid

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
                            if (initialSession == null) Res.string.irrigation_add_title else Res.string.irrigation_edit_title,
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
                            text = stringResource(Res.string.irrigation_save_cta),
                            onClick = {
                                if (!canSave) {
                                    showValidationErrors = true
                                    return@PrimaryButton
                                }
                                onEvent(
                                    FarmUiEvent.SaveIrrigationSession(
                                        existingId = initialSession?.id,
                                        irrigatedAtEpochMs = dateMillis,
                                        method = method,
                                        customMethod = customMethod,
                                        waterSource = waterSource,
                                        customWaterSource = customWaterSource,
                                        durationValue = parsedDuration!!,
                                        durationUnit = durationUnit,
                                        irrigatedArea = parsedArea!!,
                                        areaUnit = areaUnit,
                                        expense = parsedExpense,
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

                // Crop Context Banner
                if (est != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.successContainer,
                        border = BorderStroke(1.dp, colors.success.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.md, vertical = spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.success.copy(alpha = 0.14f),
                                modifier = Modifier.size(36.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CompositionLocalProvider(LocalContentColor provides colors.success) {
                                        AppGlyph(kind = AppGlyphKind.RECORDS, size = 18.dp)
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(Res.string.spray_logging_for_crop),
                                    style = typography.caption,
                                    color = colors.success,
                                )
                                val cropTitle = est.resolvedDisplayName()
                                val variety = est.variety.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
                                val farmSuffix = farm?.name?.takeIf { it.isNotBlank() }?.let { " — $it" }.orEmpty()
                                Text(
                                    text = "$cropTitle$variety$farmSuffix",
                                    style = typography.label.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // 1. Date
                IrrFieldBlock(label = stringResource(Res.string.irrigation_date_label)) {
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

                // 2. Irrigation Method + Conditional Custom Method
                IrrFieldBlock(
                    label = stringResource(Res.string.irrigation_method_label),
                    errorText = if (showValidationErrors && customMethodInvalid) stringResource(Res.string.irrigation_error_custom_method) else null,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        IrrDropdownBox(
                            options = IrrigationMethod.entries,
                            selected = method,
                            labelOf = { methodLabels[it].orEmpty() },
                            onSelect = { method = it },
                        )
                        AnimatedVisibility(visible = method == IrrigationMethod.OTHER) {
                            IrrInputBox(
                                value = customMethod,
                                onValueChange = { customMethod = it },
                                placeholder = stringResource(Res.string.irrigation_custom_method_hint),
                                isError = showValidationErrors && customMethodInvalid,
                            )
                        }
                    }
                }

                // 3. Water Source + Conditional Custom Source
                IrrFieldBlock(
                    label = stringResource(Res.string.irrigation_source_label),
                    errorText = if (showValidationErrors && customSourceInvalid) stringResource(Res.string.irrigation_error_custom_source) else null,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        IrrDropdownBox(
                            options = WaterSource.entries,
                            selected = waterSource,
                            labelOf = { sourceLabels[it].orEmpty() },
                            onSelect = { waterSource = it },
                        )
                        AnimatedVisibility(visible = waterSource == WaterSource.OTHER) {
                            IrrInputBox(
                                value = customWaterSource,
                                onValueChange = { customWaterSource = it },
                                placeholder = stringResource(Res.string.irrigation_custom_source_hint),
                                isError = showValidationErrors && customSourceInvalid,
                            )
                        }
                    }
                }

                // 4. Duration + Hours / Minutes selector
                IrrFieldBlock(
                    label = stringResource(Res.string.irrigation_duration_label),
                    errorText = if (showValidationErrors && durationInvalid) stringResource(Res.string.irrigation_error_duration) else null,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IrrInputBox(
                            value = durationText,
                            onValueChange = { durationText = filterIrrNumber(it, allowDecimal = true) },
                            placeholder = stringResource(Res.string.irrigation_duration_hint),
                            keyboardType = KeyboardType.Decimal,
                            isError = showValidationErrors && durationInvalid,
                            modifier = Modifier.weight(1f),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IrrigationDurationUnit.entries.forEach { unit ->
                                val selected = durationUnit == unit
                                Surface(
                                    onClick = { durationUnit = unit },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) colors.primaryContainer else colors.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) colors.primary else colors.outlineVariant,
                                    ),
                                    modifier = Modifier.height(52.dp),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = spacing.md),
                                    ) {
                                        Text(
                                            text = durationUnitLabels[unit].orEmpty(),
                                            style = typography.label.copy(
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            ),
                                            color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. Irrigated Area + Unit (Default: Acre)
                IrrFieldBlock(
                    label = stringResource(Res.string.irrigation_area_label),
                    errorText = if (showValidationErrors && areaInvalid) stringResource(Res.string.irrigation_error_area) else null,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IrrInputBox(
                                value = areaText,
                                onValueChange = { areaText = filterIrrNumber(it, allowDecimal = true) },
                                placeholder = "2.5",
                                keyboardType = KeyboardType.Decimal,
                                isError = showValidationErrors && areaInvalid,
                                modifier = Modifier.weight(1.2f),
                            )
                            IrrDropdownBox(
                                options = AreaUnit.entries,
                                selected = areaUnit,
                                labelOf = { areaUnitLabels[it].orEmpty() },
                                onSelect = { areaUnit = it },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (est != null) {
                            Text(
                                text = stringResource(
                                    Res.string.spray_within_area_fmt,
                                    formatIrrNum(est.cultivationArea),
                                    areaUnitLabels[est.areaUnit].orEmpty(),
                                ),
                                style = typography.caption,
                                color = colors.success,
                            )
                        }
                    }
                }

                // 6. Expense (Optional, currency-aware)
                IrrFieldBlock(
                    label = stringResource(Res.string.irrigation_expense_label),
                    trailingLabel = stringResource(Res.string.spray_optional_tag),
                    errorText = if (showValidationErrors && expenseInvalid) stringResource(Res.string.irrigation_error_expense) else null,
                ) {
                    IrrInputBox(
                        value = expenseText,
                        onValueChange = { expenseText = filterIrrNumber(it, allowDecimal = true) },
                        placeholder = "0",
                        keyboardType = KeyboardType.Decimal,
                        leadingText = currencySymbol,
                        isError = showValidationErrors && expenseInvalid,
                    )
                }

                // 7. Notes (Optional)
                IrrFieldBlock(
                    label = stringResource(Res.string.farm_notes_label),
                    trailingLabel = stringResource(Res.string.spray_optional_tag),
                ) {
                    IrrInputBox(
                        value = notesText,
                        onValueChange = { notesText = it },
                        placeholder = stringResource(Res.string.irrigation_notes_hint),
                        singleLine = false,
                        minHeightDp = 92,
                    )
                }

                // 8. Photos (Max 2)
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

                if (photoUris.size < MAX_IRRIGATION_PHOTOS) {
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
                                        stringResource(Res.string.irrigation_photos_label)
                                    } else {
                                        "${stringResource(Res.string.fert_add_more_photo)} (${photoUris.size}/$MAX_IRRIGATION_PHOTOS)"
                                    },
                                    style = typography.label,
                                    color = colors.success,
                                )
                                Text(
                                    text = stringResource(Res.string.irrigation_photos_hint),
                                    style = typography.caption,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Surface(
                                onClick = {
                                    val remaining = (MAX_IRRIGATION_PHOTOS - photoUris.size).coerceAtLeast(0)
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
private fun IrrFieldBlock(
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
private fun IrrInputBox(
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> IrrDropdownBox(
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier,
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceVariant,
            border = BorderStroke(1.dp, if (expanded) colors.primary else colors.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true),
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = labelOf(selected),
                    style = typography.body,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                AppGlyph(kind = AppGlyphKind.CHEVRON_DOWN, size = 18.dp)
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.exposedDropdownSize(matchAnchorWidth = true),
            containerColor = colors.surface,
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = labelOf(option),
                            style = typography.body,
                            color = colors.onSurface,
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

private fun filterIrrNumber(input: String, allowDecimal: Boolean): String =
    input.filter { ch ->
        ch.isDigit() || (allowDecimal && ch == '.' && input.count { it == '.' } <= 1)
    }

private fun formatIrrNum(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
