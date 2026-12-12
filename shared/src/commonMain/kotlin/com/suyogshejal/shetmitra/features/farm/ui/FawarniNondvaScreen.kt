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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.components.cards.FilledCard
import com.suyogshejal.shetmitra.core.design.components.feedback.ErrorMessage
import com.suyogshejal.shetmitra.core.design.components.feedback.WarningMessage
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.components.inputs.AppDatePickerDialog
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.core.media.MediaPickResult
import com.suyogshejal.shetmitra.core.media.rememberMediaLauncher
import com.suyogshejal.shetmitra.features.farm.domain.ApplicationMethod
import com.suyogshejal.shetmitra.features.farm.domain.AreaUnit
import com.suyogshejal.shetmitra.features.farm.domain.SprayCalculationResult
import com.suyogshejal.shetmitra.features.farm.domain.SprayCategory
import com.suyogshejal.shetmitra.features.farm.domain.SprayDosageBasis
import com.suyogshejal.shetmitra.features.farm.domain.SprayDosageCalculator
import com.suyogshejal.shetmitra.features.farm.domain.SprayProductEntry
import com.suyogshejal.shetmitra.features.farm.domain.SprayProductUnit
import com.suyogshejal.shetmitra.features.farm.domain.SprayPurpose
import com.suyogshejal.shetmitra.features.farm.domain.SpraySession
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.LocaleFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_delete
import shetmitra.shared.generated.resources.applied_area_label
import shetmitra.shared.generated.resources.applied_date_label
import shetmitra.shared.generated.resources.cost_product_label
import shetmitra.shared.generated.resources.farm_notes_label
import shetmitra.shared.generated.resources.fert_add_more_photo
import shetmitra.shared.generated.resources.fert_remove_photo
import shetmitra.shared.generated.resources.fert_unit_label
import shetmitra.shared.generated.resources.photo_permission_denied
import shetmitra.shared.generated.resources.photo_pick_gallery
import shetmitra.shared.generated.resources.photo_preview_title
import shetmitra.shared.generated.resources.rec_qty_label
import shetmitra.shared.generated.resources.rec_type_spray
import shetmitra.shared.generated.resources.spray_add_product_cta
import shetmitra.shared.generated.resources.spray_basis_custom
import shetmitra.shared.generated.resources.spray_basis_per_acre
import shetmitra.shared.generated.resources.spray_basis_per_liter
import shetmitra.shared.generated.resources.spray_basis_per_tank
import shetmitra.shared.generated.resources.spray_calc_summary
import shetmitra.shared.generated.resources.spray_dosage_basis_label
import shetmitra.shared.generated.resources.spray_dosage_per_acre
import shetmitra.shared.generated.resources.spray_dosage_per_liter
import shetmitra.shared.generated.resources.spray_dosage_per_tank
import shetmitra.shared.generated.resources.spray_edit_title
import shetmitra.shared.generated.resources.spray_hint_notes
import shetmitra.shared.generated.resources.spray_hint_product
import shetmitra.shared.generated.resources.spray_hint_qty
import shetmitra.shared.generated.resources.spray_hint_target
import shetmitra.shared.generated.resources.spray_logging_for_crop
import shetmitra.shared.generated.resources.spray_new_record_eyebrow
import shetmitra.shared.generated.resources.spray_num_tanks
import shetmitra.shared.generated.resources.spray_optional_tag
import shetmitra.shared.generated.resources.spray_photos_hint
import shetmitra.shared.generated.resources.spray_photos_label
import shetmitra.shared.generated.resources.spray_product_name
import shetmitra.shared.generated.resources.spray_save_cta
import shetmitra.shared.generated.resources.spray_tank_capacity_l
import shetmitra.shared.generated.resources.spray_target_label
import shetmitra.shared.generated.resources.spray_total_water_req
import shetmitra.shared.generated.resources.spray_water_label
import shetmitra.shared.generated.resources.spray_within_area_fmt
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

private class SprayProductDraft(
    name: String = "",
    qty: String = "",
    unit: SprayProductUnit = SprayProductUnit.ML,
    dosageBasis: SprayDosageBasis = SprayDosageBasis.CUSTOM,
    doseValue: String = "",
    doseUnit: SprayProductUnit = SprayProductUnit.ML,
) {
    var name by mutableStateOf(name)
    var qty by mutableStateOf(qty)
    var unit by mutableStateOf(unit)
    var dosageBasis by mutableStateOf(dosageBasis)
    var doseValue by mutableStateOf(doseValue)
    var doseUnit by mutableStateOf(doseUnit)
}

@OptIn(ExperimentalTime::class)
@Composable
fun FawarniNondvaScreen(
    uiState: FarmUiState,
    initialSession: SpraySession?,
    effects: Flow<FarmUiEffect>,
    language: AppLanguage,
    onEvent: (FarmUiEvent) -> Unit,
    onDone: () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    val est = uiState.selectedEstablishment
    val cycle = uiState.selectedCycle

    LaunchedEffect(effects) {
        effects.collectLatest { effect ->
            if (effect is FarmUiEffect.Saved) {
                onDone()
            }
        }
    }

    val drafts = remember(initialSession?.id, initialSession?.updatedAtEpochMs) {
        mutableStateListOf<SprayProductDraft>().apply {
            if (initialSession != null && initialSession.products.isNotEmpty()) {
                initialSession.products.forEach { p ->
                    add(
                        SprayProductDraft(
                            name = p.productName,
                            qty = formatSprayNum(p.quantity),
                            unit = p.quantityUnit,
                        ),
                    )
                }
            } else {
                add(SprayProductDraft())
            }
        }
    }

    var dateMillis by remember(initialSession?.id, initialSession?.updatedAtEpochMs) {
        mutableLongStateOf(initialSession?.appliedAtEpochMs ?: Clock.System.now().toEpochMilliseconds())
    }
    var showDatePicker by remember { mutableStateOf(false) }

    var targetName by remember(initialSession?.id, initialSession?.updatedAtEpochMs) {
        mutableStateOf(initialSession?.targetName.orEmpty())
    }
    var areaText by remember(initialSession?.id, initialSession?.updatedAtEpochMs, est?.id) {
        mutableStateOf(formatSprayNum(initialSession?.appliedArea ?: est?.cultivationArea ?: 1.0))
    }
    val areaUnit = remember(initialSession?.id, initialSession?.updatedAtEpochMs, est?.id) {
        initialSession?.areaUnit ?: est?.areaUnit ?: AreaUnit.ACRE
    }
    var tankCapText by remember(initialSession?.id) { mutableStateOf("15") }
    var tankCountText by remember(initialSession?.id) { mutableStateOf("4") }
    var sharedWaterText by remember(initialSession?.id, initialSession?.updatedAtEpochMs) {
        mutableStateOf(initialSession?.waterVolumeLiters?.let(::formatSprayNum) ?: "60")
    }
    var costText by remember(initialSession?.id, initialSession?.updatedAtEpochMs) {
        val initialCost = initialSession?.totalExpense ?: initialSession?.productCostTotal
        mutableStateOf(initialCost?.let(::formatSprayNum).orEmpty())
    }
    var notes by remember(initialSession?.id, initialSession?.updatedAtEpochMs) {
        mutableStateOf(initialSession?.safetyNotes.orEmpty())
    }
    val sessionPhotoUris = remember(initialSession?.id, initialSession?.updatedAtEpochMs) {
        mutableStateListOf<String>().apply {
            initialSession?.photoUris?.take(MAX_SPRAY_PHOTOS)?.let(::addAll)
        }
    }
    var previewPhotoPath by remember { mutableStateOf<String?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }
    var mediaError by remember { mutableStateOf<String?>(null) }

    val mediaLauncher = rememberMediaLauncher { result ->
        when (result) {
            is MediaPickResult.Success -> {
                val remaining = (MAX_SPRAY_PHOTOS - sessionPhotoUris.size).coerceAtLeast(0)
                sessionPhotoUris.addAll(result.media.map { it.localPath }.take(remaining))
                permissionDenied = false
                mediaError = null
            }
            MediaPickResult.Cancelled -> Unit
            is MediaPickResult.PermissionDenied -> permissionDenied = true
            is MediaPickResult.Error -> mediaError = result.reason
        }
    }

    val unitLabels = SprayProductUnit.entries.associateWith { it.localizedLabel() }
    val areaUnitLabels = AreaUnit.entries.associateWith { it.localizedLabel() }
    val basisLabels = mapOf(
        SprayDosageBasis.CUSTOM to stringResource(Res.string.spray_basis_custom),
        SprayDosageBasis.PER_TANK to stringResource(Res.string.spray_basis_per_tank),
        SprayDosageBasis.PER_LITER to stringResource(Res.string.spray_basis_per_liter),
        SprayDosageBasis.PER_ACRE to stringResource(Res.string.spray_basis_per_acre),
    )

    val waterWord = when (language) {
        AppLanguage.MARATHI -> "पाणी"
        AppLanguage.HINDI -> "पानी"
        else -> "water"
    }
    val tankWord = when (language) {
        AppLanguage.MARATHI -> "पंप"
        AppLanguage.HINDI -> "पंप"
        else -> "tank"
    }
    val areaWord = areaUnitLabels[areaUnit].orEmpty()
    val parsedArea = areaText.toDoubleOrNull() ?: 0.0
    val usesPerTank = drafts.any { it.dosageBasis == SprayDosageBasis.PER_TANK }
    val usesPerLiter = drafts.any { it.dosageBasis == SprayDosageBasis.PER_LITER }

    val tankCapVal = tankCapText.toDoubleOrNull() ?: 0.0
    val tankCountVal = tankCountText.toIntOrNull() ?: 0
    val effectiveWaterLiters = when {
        usesPerTank && tankCapVal > 0.0 && tankCountVal > 0 -> tankCapVal * tankCountVal
        usesPerLiter -> sharedWaterText.toDoubleOrNull() ?: 0.0
        else -> initialSession?.waterVolumeLiters ?: 0.0
    }

    val draftCalculations: List<SprayCalculationResult> = drafts.map { d ->
        if (d.dosageBasis == SprayDosageBasis.CUSTOM) {
            SprayCalculationResult.INVALID
        } else {
            SprayDosageCalculator.calculate(
                basis = d.dosageBasis,
                dosageValue = d.doseValue.toDoubleOrNull() ?: 0.0,
                dosageUnit = d.doseUnit,
                waterLiters = effectiveWaterLiters,
                tankCapacityLiters = tankCapVal,
                tankCount = tankCountVal,
                sprayArea = parsedArea,
                unitLabel = unitLabels[d.doseUnit].orEmpty(),
                waterWord = waterWord,
                tankWord = tankWord,
                areaWord = areaWord,
            )
        }
    }

    val parsedCost = costText.toDoubleOrNull()
    val builtProducts = drafts.mapIndexed { idx, d ->
        val calc = draftCalculations[idx]
        val finalQty = if (d.dosageBasis != SprayDosageBasis.CUSTOM && calc.isValid) {
            calc.productQty
        } else {
            d.qty.toDoubleOrNull() ?: 0.0
        }
        val finalUnit = if (d.dosageBasis != SprayDosageBasis.CUSTOM && calc.isValid) {
            calc.productUnit
        } else {
            d.unit
        }
        SprayProductEntry(
            id = "",
            sessionId = initialSession?.id.orEmpty(),
            productName = d.name.trim(),
            category = SprayCategory.INSECTICIDE,
            activeIngredient = "",
            quantity = finalQty,
            quantityUnit = finalUnit,
            productCost = if (idx == 0) parsedCost else null,
        )
    }

    val validProducts = builtProducts.isNotEmpty() && builtProducts.all { p ->
        p.productName.isNotBlank() && p.quantity > 0.0
    }
    val validArea = parsedArea > 0.0
    val canSave = !uiState.isSubmitting && validProducts && validArea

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
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Surface(
                        onClick = onDone,
                        shape = CircleShape,
                        color = colors.surface,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AppGlyph(kind = AppGlyphKind.ARROW_BACK, size = 20.dp)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(Res.string.spray_new_record_eyebrow),
                            style = typography.caption,
                            color = colors.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(
                                if (initialSession != null) Res.string.spray_edit_title else Res.string.rec_type_spray,
                            ),
                            style = typography.headline,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                        )
                    }
                    Surface(
                        onClick = onDone,
                        shape = CircleShape,
                        color = colors.surfaceVariant,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AppGlyph(kind = AppGlyphKind.CLOSE, size = 18.dp)
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(color = colors.background) {
                CenteredMaxWidthContainer(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = spacing.md, vertical = spacing.sm),
                    ) {
                        Surface(
                            onClick = {
                                if (canSave) {
                                    onEvent(
                                        FarmUiEvent.SaveSpraySession(
                                            existingId = initialSession?.id,
                                            appliedAtEpochMs = dateMillis,
                                            purpose = initialSession?.purpose ?: SprayPurpose.PEST_CONTROL,
                                            targetName = targetName,
                                            waterVolumeLiters = effectiveWaterLiters.takeIf { it > 0.0 },
                                            appliedArea = parsedArea,
                                            areaUnit = areaUnit,
                                            applicationMethod = initialSession?.applicationMethod ?: ApplicationMethod.FOLIAR,
                                            preHarvestIntervalDays = initialSession?.preHarvestIntervalDays,
                                            reEntryIntervalHours = initialSession?.reEntryIntervalHours,
                                            safetyNotes = notes,
                                            products = builtProducts,
                                            productCostTotal = parsedCost,
                                            labourCost = null,
                                            otherCost = null,
                                            photoUri = sessionPhotoUris.take(MAX_SPRAY_PHOTOS).joinToString("\n").ifBlank { null },
                                        ),
                                    )
                                }
                            },
                            enabled = canSave,
                            shape = RoundedCornerShape(16.dp),
                            color = if (canSave) colors.primary else colors.disabled,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val contentColor = if (canSave) colors.onPrimary else colors.onDisabled
                                CompositionLocalProvider(LocalContentColor provides contentColor) {
                                    AppGlyph(kind = AppGlyphKind.CHECK, size = 18.dp)
                                    Spacer(modifier = Modifier.width(spacing.xs))
                                    Text(
                                        text = stringResource(Res.string.spray_save_cta),
                                        style = typography.title,
                                        color = contentColor,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
    ) { padding ->
        CenteredMaxWidthContainer(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.md, vertical = spacing.xs)
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                // 1. Green Crop Context Banner
                if (est != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.successContainer,
                        border = BorderStroke(1.dp, colors.success.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.success.copy(alpha = 0.14f),
                                modifier = Modifier.size(38.dp),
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
                                    color = colors.onSuccessContainer,
                                )
                                val subtitle = listOfNotNull(
                                    est.resolvedDisplayName(),
                                    cycle?.title,
                                ).joinToString(" • ")
                                Text(
                                    text = subtitle,
                                    style = typography.title,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                uiState.error?.let { ErrorMessage(message = it.localizedText()) }
                AnimatedVisibility(visible = permissionDenied) {
                    WarningMessage(message = stringResource(Res.string.photo_permission_denied))
                }
                mediaError?.let { WarningMessage(message = it) }

                // 2. Date Field
                LabeledFieldGroup(label = stringResource(Res.string.applied_date_label)) {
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
                            CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) {
                                AppGlyph(kind = AppGlyphKind.CALENDAR, size = 18.dp)
                            }
                        }
                    }
                }

                // 3. Target Pest / Disease (Optional)
                LabeledFieldGroup(
                    label = stringResource(Res.string.spray_target_label),
                    trailingLabel = stringResource(Res.string.spray_optional_tag),
                ) {
                    CleanInputBox(
                        value = targetName,
                        onValueChange = { targetName = it },
                        placeholder = stringResource(Res.string.spray_hint_target),
                    )
                }

                // 4. Shared Tank / Water Setup (shown once whenever any medicine uses Per Tank or Per Liter)
                AnimatedVisibility(visible = usesPerTank || usesPerLiter) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        if (usesPerTank) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            ) {
                                LabeledFieldGroup(
                                    label = "${stringResource(Res.string.spray_tank_capacity_l)} *",
                                    modifier = Modifier.weight(1f),
                                ) {
                                    CleanInputBox(
                                        value = tankCapText,
                                        onValueChange = { tankCapText = filterNumber(it, true) },
                                        placeholder = "15",
                                        keyboardType = KeyboardType.Decimal,
                                    )
                                }
                                LabeledFieldGroup(
                                    label = "${stringResource(Res.string.spray_num_tanks)} *",
                                    modifier = Modifier.weight(1f),
                                ) {
                                    CleanInputBox(
                                        value = tankCountText,
                                        onValueChange = { tankCountText = filterNumber(it, false) },
                                        placeholder = "4",
                                        keyboardType = KeyboardType.Number,
                                    )
                                }
                            }
                        } else if (usesPerLiter) {
                            LabeledFieldGroup(label = "${stringResource(Res.string.spray_water_label)} *") {
                                CleanInputBox(
                                    value = sharedWaterText,
                                    onValueChange = { sharedWaterText = filterNumber(it, true) },
                                    placeholder = "60",
                                    keyboardType = KeyboardType.Decimal,
                                )
                            }
                        }
                    }
                }

                // 5. Each Medicine (#1, #2, ...) with its own Dosage Basis + Praman + Unit
                drafts.forEachIndexed { idx, draft ->
                    val calc = draftCalculations[idx]
                    Column(
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                        modifier = Modifier.animateContentSize(),
                    ) {
                        if (idx > 0) {
                            HorizontalDivider(color = colors.outlineVariant)
                        }

                        LabeledFieldGroup(
                            label = if (drafts.size == 1) {
                                "${stringResource(Res.string.spray_product_name)} *"
                            } else {
                                "${stringResource(Res.string.spray_product_name)} #${idx + 1} *"
                            },
                            trailingLabel = if (drafts.size > 1) stringResource(Res.string.action_delete) else null,
                            onTrailingClick = if (drafts.size > 1) ({ drafts.removeAt(idx) }) else null,
                        ) {
                            CleanInputBox(
                                value = draft.name,
                                onValueChange = { draft.name = it },
                                placeholder = stringResource(Res.string.spray_hint_product),
                            )
                        }

                        LabeledFieldGroup(label = stringResource(Res.string.spray_dosage_basis_label)) {
                            CleanDropdownBox(
                                options = SprayDosageBasis.entries,
                                selected = draft.dosageBasis,
                                labelOf = { basisLabels[it].orEmpty() },
                                onSelect = { nextBasis ->
                                    draft.dosageBasis = nextBasis
                                },
                            )
                        }

                        when (draft.dosageBasis) {
                            SprayDosageBasis.CUSTOM -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                ) {
                                    LabeledFieldGroup(
                                        label = "${stringResource(Res.string.rec_qty_label)} *",
                                        modifier = Modifier.weight(1.1f),
                                    ) {
                                        CleanInputBox(
                                            value = draft.qty,
                                            onValueChange = { draft.qty = filterNumber(it, true) },
                                            placeholder = stringResource(Res.string.spray_hint_qty),
                                            keyboardType = KeyboardType.Decimal,
                                        )
                                    }
                                    LabeledFieldGroup(
                                        label = stringResource(Res.string.fert_unit_label),
                                        modifier = Modifier.weight(0.9f),
                                    ) {
                                        CleanDropdownBox(
                                            options = SprayProductUnit.entries,
                                            selected = draft.unit,
                                            labelOf = { unitLabels[it].orEmpty() },
                                            onSelect = { draft.unit = it },
                                        )
                                    }
                                }
                            }
                            SprayDosageBasis.PER_TANK -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                ) {
                                    LabeledFieldGroup(
                                        label = "${stringResource(Res.string.spray_dosage_per_tank)} *",
                                        modifier = Modifier.weight(1.1f),
                                    ) {
                                        CleanInputBox(
                                            value = draft.doseValue,
                                            onValueChange = { draft.doseValue = filterNumber(it, true) },
                                            placeholder = "30",
                                            keyboardType = KeyboardType.Decimal,
                                        )
                                    }
                                    LabeledFieldGroup(
                                        label = stringResource(Res.string.fert_unit_label),
                                        modifier = Modifier.weight(0.9f),
                                    ) {
                                        CleanDropdownBox(
                                            options = listOf(SprayProductUnit.ML, SprayProductUnit.GRAM),
                                            selected = if (draft.doseUnit in listOf(SprayProductUnit.ML, SprayProductUnit.GRAM)) draft.doseUnit else SprayProductUnit.ML,
                                            labelOf = { unitLabels[it].orEmpty() },
                                            onSelect = { draft.doseUnit = it },
                                        )
                                    }
                                }
                            }
                            SprayDosageBasis.PER_LITER -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                ) {
                                    LabeledFieldGroup(
                                        label = "${stringResource(Res.string.spray_dosage_per_liter)} *",
                                        modifier = Modifier.weight(1.1f),
                                    ) {
                                        CleanInputBox(
                                            value = draft.doseValue,
                                            onValueChange = { draft.doseValue = filterNumber(it, true) },
                                            placeholder = "2.0",
                                            keyboardType = KeyboardType.Decimal,
                                        )
                                    }
                                    LabeledFieldGroup(
                                        label = stringResource(Res.string.fert_unit_label),
                                        modifier = Modifier.weight(0.9f),
                                    ) {
                                        CleanDropdownBox(
                                            options = listOf(SprayProductUnit.ML, SprayProductUnit.GRAM),
                                            selected = if (draft.doseUnit in listOf(SprayProductUnit.ML, SprayProductUnit.GRAM)) draft.doseUnit else SprayProductUnit.ML,
                                            labelOf = { unitLabels[it].orEmpty() },
                                            onSelect = { draft.doseUnit = it },
                                        )
                                    }
                                }
                            }
                            SprayDosageBasis.PER_ACRE -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                ) {
                                    LabeledFieldGroup(
                                        label = "${stringResource(Res.string.spray_dosage_per_acre)} *",
                                        modifier = Modifier.weight(1.1f),
                                    ) {
                                        CleanInputBox(
                                            value = draft.doseValue,
                                            onValueChange = { draft.doseValue = filterNumber(it, true) },
                                            placeholder = "500",
                                            keyboardType = KeyboardType.Decimal,
                                        )
                                    }
                                    LabeledFieldGroup(
                                        label = stringResource(Res.string.fert_unit_label),
                                        modifier = Modifier.weight(0.9f),
                                    ) {
                                        CleanDropdownBox(
                                            options = SprayProductUnit.entries,
                                            selected = draft.doseUnit,
                                            labelOf = { unitLabels[it].orEmpty() },
                                            onSelect = { draft.doseUnit = it },
                                        )
                                    }
                                }
                            }
                        }

                        if (draft.dosageBasis != SprayDosageBasis.CUSTOM && calc.isValid) {
                            Text(
                                text = "✓ ${calc.formulaDescription}",
                                style = typography.caption,
                                color = colors.success,
                            )
                        }
                    }
                }

                // Combined Calculation Summary (shown when at least one medicine uses Per Tank / Per Liter / Per Acre)
                val validCalculated = drafts.indices.filter { drafts[it].dosageBasis != SprayDosageBasis.CUSTOM && draftCalculations[it].isValid }
                if (validCalculated.isNotEmpty()) {
                    FilledCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(Res.string.spray_calc_summary),
                                style = typography.label,
                                color = colors.primary,
                            )
                            validCalculated.forEach { idx ->
                                val calc = draftCalculations[idx]
                                val prodLabel = drafts[idx].name.ifBlank { "#${idx + 1}" }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = prodLabel,
                                        style = typography.body,
                                        color = colors.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${formatSprayNum(calc.productQty)} ${unitLabels[calc.productUnit].orEmpty()}",
                                        style = typography.title,
                                        color = colors.primary,
                                    )
                                }
                            }
                            if (effectiveWaterLiters > 0.0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = stringResource(Res.string.spray_total_water_req),
                                        style = typography.body,
                                        color = colors.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${formatSprayNum(effectiveWaterLiters)} L",
                                        style = typography.label,
                                        color = colors.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }

                TextButton(
                    text = "+ ${stringResource(Res.string.spray_add_product_cta)}",
                    onClick = {
                        val defaultBasis = drafts.firstOrNull()?.dosageBasis ?: SprayDosageBasis.CUSTOM
                        drafts.add(SprayProductDraft(dosageBasis = defaultBasis))
                    },
                )

                // 6. Applied Area with suffix & green helper
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LabeledFieldGroup(label = "${stringResource(Res.string.applied_area_label)} (${areaUnitLabels[areaUnit].orEmpty()})") {
                        CleanInputBox(
                            value = areaText,
                            onValueChange = { areaText = filterNumber(it, true) },
                            placeholder = "2.0",
                            keyboardType = KeyboardType.Decimal,
                            trailingText = areaUnitLabels[areaUnit].orEmpty(),
                        )
                    }
                    if (est != null && parsedArea > 0.0 && parsedArea <= est.cultivationArea && areaUnit == est.areaUnit) {
                        Text(
                            text = "✓ ${
                                stringResource(
                                    Res.string.spray_within_area_fmt,
                                    LocaleFormatter.formatDecimal(est.cultivationArea, 1, language),
                                    areaUnitLabels[est.areaUnit].orEmpty(),
                                )
                            }",
                            style = typography.caption,
                            color = colors.success,
                        )
                    }
                }

                // 7. Cost (Optional) with leading ₹
                LabeledFieldGroup(
                    label = stringResource(Res.string.cost_product_label),
                    trailingLabel = stringResource(Res.string.spray_optional_tag),
                ) {
                    CleanInputBox(
                        value = costText,
                        onValueChange = { costText = filterNumber(it, true) },
                        placeholder = "0",
                        keyboardType = KeyboardType.Decimal,
                        leadingText = "₹",
                    )
                }

                // 8. Notes / Observations (Optional)
                LabeledFieldGroup(
                    label = stringResource(Res.string.farm_notes_label),
                    trailingLabel = stringResource(Res.string.spray_optional_tag),
                ) {
                    CleanInputBox(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = stringResource(Res.string.spray_hint_notes),
                        singleLine = false,
                        minHeightDp = 92,
                    )
                }

                // 9. Photo Attachment Card
                if (sessionPhotoUris.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        sessionPhotoUris.forEachIndexed { photoIdx, path ->
                            Box(modifier = Modifier.size(88.dp)) {
                                LocalCropPhoto(
                                    localFilePath = path,
                                    contentDescription = stringResource(Res.string.photo_preview_title),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { previewPhotoPath = path },
                                )
                                Surface(
                                    onClick = { sessionPhotoUris.removeAt(photoIdx) },
                                    shape = CircleShape,
                                    color = colors.surface.copy(alpha = 0.92f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(22.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        AppGlyph(
                                            kind = AppGlyphKind.CLOSE,
                                            size = 13.dp,
                                            contentDescription = stringResource(Res.string.fert_remove_photo),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (sessionPhotoUris.size < MAX_SPRAY_PHOTOS) {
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
                                    text = if (sessionPhotoUris.isEmpty()) {
                                        stringResource(Res.string.spray_photos_label)
                                    } else {
                                        "${stringResource(Res.string.fert_add_more_photo)} (${sessionPhotoUris.size}/$MAX_SPRAY_PHOTOS)"
                                    },
                                    style = typography.label,
                                    color = colors.success,
                                )
                                Text(
                                    text = stringResource(Res.string.spray_photos_hint),
                                    style = typography.caption,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Surface(
                                onClick = {
                                    val remaining = (MAX_SPRAY_PHOTOS - sessionPhotoUris.size).coerceAtLeast(0)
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
                    modifier = Modifier.fillMaxWidth().height(420.dp).clip(AppTheme.shapes.card),
                )
                Surface(
                    onClick = { previewPhotoPath = null },
                    shape = CircleShape,
                    color = colors.surface,
                    modifier = Modifier.align(Alignment.TopEnd).padding(spacing.md).size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppGlyph(
                            kind = AppGlyphKind.CLOSE,
                            size = 20.dp,
                            contentDescription = stringResource(Res.string.fert_remove_photo),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LabeledFieldGroup(
    label: String,
    modifier: Modifier = Modifier,
    trailingLabel: String? = null,
    onTrailingClick: (() -> Unit)? = null,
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
                    color = if (onTrailingClick != null) colors.error else colors.onSurfaceVariant,
                    modifier = if (onTrailingClick != null) Modifier.clickable(onClick = onTrailingClick) else Modifier,
                )
            }
        }
        content()
    }
}

@Composable
private fun CleanInputBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minHeightDp: Int = 52,
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingText: String? = null,
    trailingText: String? = null,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceVariant,
        border = BorderStroke(1.dp, colors.outlineVariant),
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
            if (trailingText != null) {
                Text(
                    text = trailingText,
                    style = typography.label,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> CleanDropdownBox(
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

private const val MAX_SPRAY_PHOTOS = 3

private fun filterNumber(input: String, allowDecimal: Boolean): String =
    input.filter { ch ->
        ch.isDigit() || (allowDecimal && ch == '.' && input.count { it == '.' } <= 1)
    }

private fun formatSprayNum(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
