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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.components.cards.OutlinedCard
import com.suyogshejal.shetmitra.core.design.components.common.StatusBadge
import com.suyogshejal.shetmitra.core.design.components.common.StatusTone
import com.suyogshejal.shetmitra.core.design.components.feedback.ErrorMessage
import com.suyogshejal.shetmitra.core.design.components.feedback.SuccessMessage
import com.suyogshejal.shetmitra.core.design.components.feedback.WarningMessage
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.components.inputs.AppDatePickerField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppDropdown
import com.suyogshejal.shetmitra.core.design.components.inputs.AppNumberField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextField
import com.suyogshejal.shetmitra.core.design.components.navigation.AppTopBar
import com.suyogshejal.shetmitra.core.design.components.selection.FilterChip
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.core.media.MediaPickResult
import com.suyogshejal.shetmitra.core.media.rememberMediaLauncher
import com.suyogshejal.shetmitra.features.farm.domain.ApplicationMethod
import com.suyogshejal.shetmitra.features.farm.domain.AreaUnit
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerCatalog
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerProductEntry
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerQuantityCalculator
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerQuantityUnit
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerSession
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerType
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.LocaleFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_delete
import shetmitra.shared.generated.resources.action_save
import shetmitra.shared.generated.resources.applied_area_label
import shetmitra.shared.generated.resources.applied_date_label
import shetmitra.shared.generated.resources.cost_labour_label
import shetmitra.shared.generated.resources.cost_other_label
import shetmitra.shared.generated.resources.cost_product_label
import shetmitra.shared.generated.resources.cost_total_label
import shetmitra.shared.generated.resources.farm_notes_label
import shetmitra.shared.generated.resources.fert_add_more_photo
import shetmitra.shared.generated.resources.fert_add_product_cta
import shetmitra.shared.generated.resources.fert_add_title
import shetmitra.shared.generated.resources.fert_app_details_section
import shetmitra.shared.generated.resources.fert_app_photos_hint
import shetmitra.shared.generated.resources.fert_app_photos_label
import shetmitra.shared.generated.resources.fert_attach_photo
import shetmitra.shared.generated.resources.fert_bag_total_fmt
import shetmitra.shared.generated.resources.fert_bag_weight_kg
import shetmitra.shared.generated.resources.fert_custom_unit_label
import shetmitra.shared.generated.resources.fert_edit_title
import shetmitra.shared.generated.resources.fert_expense_section
import shetmitra.shared.generated.resources.fert_method_label
import shetmitra.shared.generated.resources.fert_num_bags
import shetmitra.shared.generated.resources.fert_product_name
import shetmitra.shared.generated.resources.fert_product_photo_label
import shetmitra.shared.generated.resources.fert_product_summary_bag_fmt
import shetmitra.shared.generated.resources.fert_products_section
import shetmitra.shared.generated.resources.fert_remove_photo
import shetmitra.shared.generated.resources.fert_saved_success
import shetmitra.shared.generated.resources.fert_total_mass_fmt
import shetmitra.shared.generated.resources.fert_total_row_label
import shetmitra.shared.generated.resources.fert_total_used_title
import shetmitra.shared.generated.resources.fert_total_volume_fmt
import shetmitra.shared.generated.resources.fert_unit_label
import shetmitra.shared.generated.resources.photo_permission_denied
import shetmitra.shared.generated.resources.photo_pick_gallery
import shetmitra.shared.generated.resources.photo_preview_title
import shetmitra.shared.generated.resources.photo_take_camera
import shetmitra.shared.generated.resources.rec_qty_label
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

private class KhatProductDraft(
    name: String = "",
    type: FertilizerType = FertilizerType.CHEMICAL,
    qty: String = "",
    unit: FertilizerQuantityUnit = FertilizerQuantityUnit.BAG,
    bagWeightKg: String = "50",
    customUnitLabel: String = "",
    cost: String = "",
    photoUri: String? = null,
) {
    var name by mutableStateOf(name)
    var type by mutableStateOf(type)
    var qty by mutableStateOf(qty)
    var unit by mutableStateOf(unit)
    var bagWeightKg by mutableStateOf(bagWeightKg)
    var customUnitLabel by mutableStateOf(customUnitLabel)
    var cost by mutableStateOf(cost)
    var photoUri by mutableStateOf(photoUri)
}

@OptIn(ExperimentalTime::class)
@Composable
fun KhatNondvaScreen(
    uiState: FarmUiState,
    initialSession: FertilizerSession?,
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

    var savedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(effects) {
        effects.collectLatest { effect ->
            if (effect is FarmUiEffect.Saved) {
                savedBanner = true
                onDone()
            }
        }
    }

    val drafts = remember(initialSession?.id, initialSession?.updatedAtEpochMs) {
        mutableStateListOf<KhatProductDraft>().apply {
            if (initialSession != null && initialSession.products.isNotEmpty()) {
                initialSession.products.forEachIndexed { idx, p ->
                    val fallbackCost = if (idx == 0 && initialSession.products.size == 1 && p.productCost == null) {
                        initialSession.productCostTotal
                    } else {
                        p.productCost
                    }
                    add(
                        KhatProductDraft(
                            name = p.productName,
                            type = p.fertilizerType,
                            qty = formatEditableNumber(p.quantity),
                            unit = p.quantityUnit,
                            bagWeightKg = formatEditableNumber(p.bagWeightKg ?: FertilizerQuantityCalculator.DEFAULT_BAG_WEIGHT_KG),
                            customUnitLabel = p.customUnitLabel,
                            cost = fallbackCost?.let(::formatEditableNumber).orEmpty(),
                            photoUri = p.photoUri,
                        ),
                    )
                }
            } else {
                add(KhatProductDraft())
            }
        }
    }

    var dateMillis by remember(initialSession?.id, initialSession?.updatedAtEpochMs) {
        mutableLongStateOf(initialSession?.appliedAtEpochMs ?: Clock.System.now().toEpochMilliseconds())
    }
    var areaText by remember(initialSession?.id, initialSession?.updatedAtEpochMs, est?.id) {
        mutableStateOf(formatEditableNumber(initialSession?.appliedArea ?: est?.cultivationArea ?: 1.0))
    }
    var areaUnit by remember(initialSession?.id, initialSession?.updatedAtEpochMs, est?.id) {
        mutableStateOf(initialSession?.areaUnit ?: est?.areaUnit ?: AreaUnit.ACRE)
    }
    var method by remember(initialSession?.id, initialSession?.updatedAtEpochMs) {
        mutableStateOf(initialSession?.applicationMethod ?: ApplicationMethod.SOIL)
    }
    var labourCostText by remember(initialSession?.id, initialSession?.updatedAtEpochMs) {
        mutableStateOf(initialSession?.labourCost?.let(::formatEditableNumber).orEmpty())
    }
    var otherCostText by remember(initialSession?.id, initialSession?.updatedAtEpochMs) {
        mutableStateOf(initialSession?.otherCost?.let(::formatEditableNumber).orEmpty())
    }
    var notes by remember(initialSession?.id, initialSession?.updatedAtEpochMs) {
        mutableStateOf(initialSession?.notes.orEmpty())
    }
    val sessionPhotoUris = remember(initialSession?.id, initialSession?.updatedAtEpochMs) {
        mutableStateListOf<String>().apply {
            initialSession?.photoUris?.take(MAX_APPLICATION_PHOTOS)?.let(::addAll)
        }
    }
    var previewPhotoPath by remember { mutableStateOf<String?>(null) }

    var activePhotoTargetIndex by remember { mutableStateOf<Int?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }
    var mediaError by remember { mutableStateOf<String?>(null) }

    val mediaLauncher = rememberMediaLauncher { result ->
        when (result) {
            is MediaPickResult.Success -> {
                val paths = result.media.map { it.localPath }
                val idx = activePhotoTargetIndex
                if (idx == null) {
                    val remaining = (MAX_APPLICATION_PHOTOS - sessionPhotoUris.size).coerceAtLeast(0)
                    sessionPhotoUris.addAll(paths.take(remaining))
                } else if (idx in drafts.indices) {
                    paths.firstOrNull()?.let { drafts[idx].photoUri = it }
                }
                permissionDenied = false
                mediaError = null
            }
            MediaPickResult.Cancelled -> Unit
            is MediaPickResult.PermissionDenied -> permissionDenied = true
            is MediaPickResult.Error -> mediaError = result.reason
        }
    }

    val typeLabels = FertilizerType.entries.associateWith { it.localizedLabel() }
    val unitLabels = FertilizerQuantityUnit.entries.associateWith { it.localizedLabel() }
    val areaUnitLabels = AreaUnit.entries.associateWith { it.localizedLabel() }
    val methodLabels = ApplicationMethod.entries.associateWith { it.localizedLabel() }

    val builtEntries = drafts.map { d ->
        FertilizerProductEntry(
            id = "",
            sessionId = initialSession?.id.orEmpty(),
            productName = d.name.trim(),
            fertilizerType = d.type,
            brand = "",
            quantity = d.qty.toDoubleOrNull() ?: 0.0,
            quantityUnit = d.unit,
            bagWeightKg = if (d.unit == FertilizerQuantityUnit.BAG) {
                d.bagWeightKg.toDoubleOrNull() ?: FertilizerQuantityCalculator.DEFAULT_BAG_WEIGHT_KG
            } else null,
            customUnitLabel = d.customUnitLabel.trim(),
            productCost = d.cost.toDoubleOrNull(),
            photoUri = d.photoUri,
        )
    }

    val totalSummary = FertilizerQuantityCalculator.summarize(builtEntries)
    val productCostSum = drafts.mapNotNull { it.cost.toDoubleOrNull() }.takeIf { it.isNotEmpty() }?.sum()
    val labourCost = labourCostText.toDoubleOrNull()
    val otherCost = otherCostText.toDoubleOrNull()
    val totalExpense = listOfNotNull(productCostSum, labourCost, otherCost).takeIf { it.isNotEmpty() }?.sum()

    val validProducts = drafts.isNotEmpty() && drafts.all { d ->
        val qtyOk = (d.qty.toDoubleOrNull() ?: 0.0) > 0.0
        val bagOk = d.unit != FertilizerQuantityUnit.BAG || (d.bagWeightKg.toDoubleOrNull() ?: 0.0) > 0.0
        d.name.isNotBlank() && qtyOk && bagOk
    }
    val validArea = (areaText.toDoubleOrNull() ?: 0.0) > 0.0

    Scaffold(
        modifier = Modifier.fillMaxSize().background(colors.background).imePadding(),
        containerColor = colors.background,
        topBar = {
            AppTopBar(
                title = stringResource(
                    if (initialSession != null) Res.string.fert_edit_title else Res.string.fert_add_title,
                ),
                onNavigateBack = onDone,
            )
        },
        bottomBar = {
            Surface(color = colors.surface, shadowElevation = 6.dp) {
                CenteredMaxWidthContainer(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.lg, vertical = spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.md),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(Res.string.cost_total_label),
                                style = typography.caption,
                                color = colors.onSurfaceVariant,
                            )
                            Text(
                                text = totalExpense?.let { LocaleFormatter.formatCurrency(it, "INR", language) } ?: "—",
                                style = typography.title,
                                color = colors.primary,
                            )
                        }
                        PrimaryButton(
                            text = stringResource(Res.string.action_save),
                            onClick = {
                                onEvent(
                                    FarmUiEvent.SaveFertilizerSession(
                                        existingId = initialSession?.id,
                                        appliedAtEpochMs = dateMillis,
                                        appliedArea = areaText.toDoubleOrNull() ?: 1.0,
                                        areaUnit = areaUnit,
                                        applicationMethod = method,
                                        notes = notes,
                                        products = builtEntries,
                                        productCostTotal = productCostSum,
                                        labourCost = labourCost,
                                        otherCost = otherCost,
                                        photoUri = sessionPhotoUris.take(MAX_APPLICATION_PHOTOS).joinToString("\n").ifBlank { null },
                                    ),
                                )
                            },
                            enabled = !uiState.isSubmitting && validProducts && validArea,
                            loading = uiState.isSubmitting,
                            modifier = Modifier.weight(1.2f),
                        )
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
                    .padding(horizontal = spacing.md, vertical = spacing.sm)
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                if (est != null && cycle != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusBadge(text = est.resolvedDisplayName(), tone = StatusTone.SUCCESS)
                        StatusBadge(text = cycle.title, tone = StatusTone.INFO)
                    }
                }

                uiState.error?.let { ErrorMessage(message = it.localizedText()) }
                AnimatedVisibility(visible = savedBanner) {
                    SuccessMessage(message = stringResource(Res.string.fert_saved_success))
                }
                AnimatedVisibility(visible = permissionDenied) {
                    WarningMessage(message = stringResource(Res.string.photo_permission_denied))
                }
                mediaError?.let { WarningMessage(message = it) }

                // 1. Fertilizer Products (Flat card list — no nested cards)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.fert_products_section),
                        style = typography.title,
                        color = colors.onSurface,
                    )
                    TextButton(
                        text = "+ ${stringResource(Res.string.fert_add_product_cta)}",
                        onClick = { drafts.add(KhatProductDraft()) },
                    )
                }

                drafts.forEachIndexed { idx, draft ->
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(spacing.sm),
                            modifier = Modifier.animateContentSize(),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = typography.label,
                                    color = colors.primary,
                                )
                                if (drafts.size > 1) {
                                    TextButton(
                                        text = stringResource(Res.string.action_delete),
                                        onClick = { drafts.removeAt(idx) },
                                    )
                                }
                            }

                            // Single Fertilizer Name field with inline quick-pick chips (recent + catalog)
                            AppTextField(
                                value = draft.name,
                                onValueChange = { draft.name = it },
                                label = stringResource(Res.string.fert_product_name),
                                required = true,
                            )

                            val quickCatalog = remember(draft.name) {
                                val q = draft.name.trim()
                                val exact = FertilizerCatalog.items.any { it.englishName.equals(q, ignoreCase = true) }
                                if (q.isBlank() || exact) {
                                    FertilizerCatalog.items.take(8)
                                } else {
                                    FertilizerCatalog.items.filter { FertilizerCatalog.matches(it, q) }.take(8)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                            ) {
                                uiState.recentFertilizerProducts.take(4).forEach { recent ->
                                    if (FertilizerCatalog.items.none { it.englishName.equals(recent, ignoreCase = true) }) {
                                        FilterChip(
                                            label = recent,
                                            selected = draft.name == recent,
                                            onClick = { draft.name = recent },
                                        )
                                    }
                                }
                                quickCatalog.forEach { item ->
                                    FilterChip(
                                        label = item.englishName,
                                        selected = draft.name == item.englishName,
                                        onClick = {
                                            draft.name = item.englishName
                                            draft.type = item.defaultType
                                            draft.unit = item.defaultUnit
                                            if (item.defaultBagWeightKg != null) {
                                                draft.bagWeightKg = item.defaultBagWeightKg.toInt().toString()
                                            }
                                        },
                                    )
                                }
                            }

                            // 1-tap Fertilizer Type chips (no heavy dropdown)
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                            ) {
                                FertilizerType.entries.forEach { t ->
                                    FilterChip(
                                        label = typeLabels[t].orEmpty(),
                                        selected = draft.type == t,
                                        onClick = { draft.type = t },
                                    )
                                }
                            }

                            // Quantity & Unit side-by-side in one clean 2-column row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                verticalAlignment = Alignment.Top,
                            ) {
                                AppNumberField(
                                    value = draft.qty,
                                    onValueChange = { draft.qty = it },
                                    label = if (draft.unit == FertilizerQuantityUnit.BAG) {
                                        stringResource(Res.string.fert_num_bags)
                                    } else {
                                        stringResource(Res.string.rec_qty_label)
                                    },
                                    required = true,
                                    modifier = Modifier.weight(1f),
                                )
                                AppDropdown(
                                    label = stringResource(Res.string.fert_unit_label),
                                    options = FertilizerQuantityUnit.entries,
                                    selectedOption = draft.unit,
                                    optionLabel = { unitLabels[it].orEmpty() },
                                    onSelect = { nextUnit ->
                                        draft.unit = nextUnit
                                        if (nextUnit == FertilizerQuantityUnit.BAG && draft.bagWeightKg.isBlank()) {
                                            draft.bagWeightKg = "50"
                                        }
                                    },
                                    required = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            if (draft.unit == FertilizerQuantityUnit.BAG) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    AppNumberField(
                                        value = draft.bagWeightKg,
                                        onValueChange = { draft.bagWeightKg = it },
                                        label = stringResource(Res.string.fert_bag_weight_kg),
                                        required = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                    val bags = draft.qty.toDoubleOrNull() ?: 0.0
                                    val perBag = draft.bagWeightKg.toDoubleOrNull() ?: 0.0
                                    if (bags > 0.0 && perBag > 0.0) {
                                        val totalKg = bags * perBag
                                        val totalQ = totalKg / 100.0
                                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                                            StatusBadge(
                                                text = stringResource(
                                                    Res.string.fert_bag_total_fmt,
                                                    LocaleFormatter.formatDecimal(totalKg, 1, language),
                                                    LocaleFormatter.formatDecimal(totalQ, 2, language),
                                                ),
                                                tone = StatusTone.INFO,
                                            )
                                        }
                                    }
                                }
                            } else if (draft.unit == FertilizerQuantityUnit.QUINTAL) {
                                val qVal = draft.qty.toDoubleOrNull() ?: 0.0
                                if (qVal > 0.0) {
                                    StatusBadge(
                                        text = "${LocaleFormatter.formatDecimal(qVal * 100.0, 1, language)} ${unitLabels[FertilizerQuantityUnit.KG].orEmpty()}",
                                        tone = StatusTone.INFO,
                                    )
                                }
                            } else if (draft.unit == FertilizerQuantityUnit.OTHER) {
                                AppTextField(
                                    value = draft.customUnitLabel,
                                    onValueChange = { draft.customUnitLabel = it },
                                    label = stringResource(Res.string.fert_custom_unit_label),
                                )
                            }

                            // Cost + Labeled Product Photo in one clean row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                AppNumberField(
                                    value = draft.cost,
                                    onValueChange = { draft.cost = it },
                                    label = stringResource(Res.string.cost_product_label),
                                    modifier = Modifier.weight(1f),
                                )
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.fert_product_photo_label),
                                        style = typography.caption,
                                        color = colors.onSurfaceVariant,
                                    )
                                    if (draft.photoUri != null) {
                                        PhotoThumbnailChip(
                                            localPath = draft.photoUri!!,
                                            onPreview = { previewPhotoPath = draft.photoUri },
                                            onRemove = { draft.photoUri = null },
                                        )
                                    } else {
                                        CompactPhotoButtons(
                                            onCamera = {
                                                activePhotoTargetIndex = idx
                                                mediaLauncher.launchCamera()
                                            },
                                            onGallery = {
                                                activePhotoTargetIndex = idx
                                                mediaLauncher.launchGallery(allowMultiple = false)
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. एकूण वापरलेले खत (Total Fertilizer Used) Summary Card
                val validForSummary = builtEntries.filter { it.productName.isNotBlank() && it.quantity > 0.0 }
                if (validForSummary.isNotEmpty()) {
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            Text(
                                text = stringResource(Res.string.fert_total_used_title),
                                style = typography.title,
                                color = colors.onSurface,
                            )
                            validForSummary.forEach { item ->
                                val qtyLabel = when (item.quantityUnit) {
                                    FertilizerQuantityUnit.BAG -> stringResource(
                                        Res.string.fert_product_summary_bag_fmt,
                                        LocaleFormatter.formatDecimal(item.quantity, 1, language),
                                        LocaleFormatter.formatDecimal(
                                            item.bagWeightKg ?: FertilizerQuantityCalculator.DEFAULT_BAG_WEIGHT_KG,
                                            0,
                                            language,
                                        ),
                                    )
                                    FertilizerQuantityUnit.OTHER -> "${LocaleFormatter.formatDecimal(item.quantity, 1, language)} ${item.customUnitLabel.ifBlank { unitLabels[item.quantityUnit].orEmpty() }}"
                                    else -> "${LocaleFormatter.formatDecimal(item.quantity, 1, language)} ${unitLabels[item.quantityUnit].orEmpty()}"
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(text = item.productName, style = typography.body, color = colors.onSurface)
                                    Text(text = qtyLabel, style = typography.label, color = colors.onSurfaceVariant)
                                }
                            }

                            HorizontalDivider(color = colors.outlineVariant)

                            if (totalSummary.totalMassKg != null && totalSummary.totalMassQuintals != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = stringResource(Res.string.fert_total_row_label),
                                        style = typography.title,
                                        color = colors.onSurface,
                                    )
                                    Text(
                                        text = stringResource(
                                            Res.string.fert_total_mass_fmt,
                                            LocaleFormatter.formatDecimal(totalSummary.totalMassKg, 1, language),
                                            LocaleFormatter.formatDecimal(totalSummary.totalMassQuintals, 2, language),
                                        ),
                                        style = typography.title,
                                        color = colors.primary,
                                    )
                                }
                            }
                            if (totalSummary.totalVolumeLiters != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = stringResource(Res.string.fert_total_row_label),
                                        style = typography.title,
                                        color = colors.onSurface,
                                    )
                                    Text(
                                        text = stringResource(
                                            Res.string.fert_total_volume_fmt,
                                            LocaleFormatter.formatDecimal(totalSummary.totalVolumeLiters, 2, language),
                                        ),
                                        style = typography.title,
                                        color = colors.primary,
                                    )
                                }
                            }
                            totalSummary.otherTotalsByUnit.forEach { (unitName, sum) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(text = stringResource(Res.string.fert_total_row_label), style = typography.body, color = colors.onSurface)
                                    Text(
                                        text = "${LocaleFormatter.formatDecimal(sum, 1, language)} $unitName",
                                        style = typography.label,
                                        color = colors.primary,
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Application Details & Expenses (Clean flat card, no nesting)
                Text(
                    text = stringResource(Res.string.fert_app_details_section),
                    style = typography.title,
                    color = colors.onSurface,
                )
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        AppDatePickerField(
                            label = stringResource(Res.string.applied_date_label),
                            formattedDate = formatEpochMillisDate(dateMillis, language),
                            initialSelectedMillis = dateMillis,
                            onDateSelected = { dateMillis = it },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        ) {
                            AppNumberField(
                                value = areaText,
                                onValueChange = { areaText = it },
                                label = stringResource(Res.string.applied_area_label),
                                required = true,
                                modifier = Modifier.weight(1f),
                            )
                            AppDropdown(
                                label = stringResource(Res.string.fert_unit_label),
                                options = AreaUnit.entries,
                                selectedOption = areaUnit,
                                optionLabel = { areaUnitLabels[it].orEmpty() },
                                onSelect = { areaUnit = it },
                                modifier = Modifier.weight(0.95f),
                            )
                        }
                        Text(
                            text = stringResource(Res.string.fert_method_label),
                            style = typography.caption,
                            color = colors.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        ) {
                            ApplicationMethod.entries.forEach { m ->
                                FilterChip(
                                    label = methodLabels[m].orEmpty(),
                                    selected = method == m,
                                    onClick = { method = m },
                                )
                            }
                        }

                        HorizontalDivider(color = colors.outlineVariant)

                        Text(
                            text = stringResource(Res.string.fert_expense_section),
                            style = typography.label,
                            color = colors.onSurface,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        ) {
                            AppNumberField(
                                value = labourCostText,
                                onValueChange = { labourCostText = it },
                                label = stringResource(Res.string.cost_labour_label),
                                modifier = Modifier.weight(1f),
                            )
                            AppNumberField(
                                value = otherCostText,
                                onValueChange = { otherCostText = it },
                                label = stringResource(Res.string.cost_other_label),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        AppTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = stringResource(Res.string.farm_notes_label),
                            singleLine = false,
                            maxLines = 3,
                        )
                    }
                }

                // 4. Optional Application Photos (up to 3) — Camera primary button + Gallery icon + Tap to Preview
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(Res.string.fert_app_photos_label),
                                style = typography.label,
                                color = colors.onSurface,
                            )
                            Text(
                                text = stringResource(Res.string.fert_app_photos_hint),
                                style = typography.caption,
                                color = colors.onSurfaceVariant,
                            )
                        }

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
                                                .clip(AppTheme.shapes.smallControl)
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

                        if (sessionPhotoUris.size < MAX_APPLICATION_PHOTOS) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    onClick = {
                                        activePhotoTargetIndex = null
                                        mediaLauncher.launchCamera()
                                    },
                                    shape = AppTheme.shapes.button,
                                    color = colors.surfaceVariant,
                                    border = BorderStroke(1.dp, colors.outlineVariant),
                                    modifier = Modifier.weight(1f).height(46.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = spacing.md),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        AppGlyph(kind = AppGlyphKind.CAMERA, size = 20.dp)
                                        Spacer(modifier = Modifier.width(spacing.xs))
                                        Text(
                                            text = if (sessionPhotoUris.isEmpty()) {
                                                stringResource(Res.string.photo_take_camera)
                                            } else {
                                                "${stringResource(Res.string.fert_add_more_photo)} (${sessionPhotoUris.size}/$MAX_APPLICATION_PHOTOS)"
                                            },
                                            style = typography.label,
                                            color = colors.onSurface,
                                        )
                                    }
                                }
                                Surface(
                                    onClick = {
                                        val remaining = (MAX_APPLICATION_PHOTOS - sessionPhotoUris.size).coerceAtLeast(0)
                                        if (remaining > 0) {
                                            activePhotoTargetIndex = null
                                            mediaLauncher.launchGallery(
                                                allowMultiple = remaining > 1,
                                                maxItems = remaining,
                                            )
                                        }
                                    },
                                    shape = AppTheme.shapes.button,
                                    color = colors.surfaceVariant,
                                    border = BorderStroke(1.dp, colors.outlineVariant),
                                    modifier = Modifier.size(46.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        AppGlyph(
                                            kind = AppGlyphKind.GALLERY,
                                            size = 20.dp,
                                            contentDescription = stringResource(Res.string.photo_pick_gallery),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(spacing.md))
            }
        }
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

private const val MAX_APPLICATION_PHOTOS = 3

private fun formatEditableNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()

@Composable
private fun CompactPhotoButtons(
    onCamera: () -> Unit,
    onGallery: () -> Unit,
) {
    val colors = AppTheme.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onCamera,
            shape = AppTheme.shapes.smallControl,
            color = colors.surfaceVariant,
            border = BorderStroke(1.dp, colors.outlineVariant),
            modifier = Modifier.size(48.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                AppGlyph(
                    kind = AppGlyphKind.CAMERA,
                    size = 20.dp,
                    contentDescription = stringResource(Res.string.photo_take_camera),
                )
            }
        }
        Surface(
            onClick = onGallery,
            shape = AppTheme.shapes.smallControl,
            color = colors.surfaceVariant,
            border = BorderStroke(1.dp, colors.outlineVariant),
            modifier = Modifier.size(48.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                AppGlyph(
                    kind = AppGlyphKind.GALLERY,
                    size = 20.dp,
                    contentDescription = stringResource(Res.string.photo_pick_gallery),
                )
            }
        }
    }
}

@Composable
private fun PhotoThumbnailChip(
    localPath: String,
    onPreview: () -> Unit,
    onRemove: () -> Unit,
) {
    val colors = AppTheme.colors
    Box(modifier = Modifier.size(48.dp)) {
        LocalCropPhoto(
            localFilePath = localPath,
            contentDescription = stringResource(Res.string.photo_preview_title),
            modifier = Modifier
                .fillMaxSize()
                .clip(AppTheme.shapes.smallControl)
                .clickable(onClick = onPreview),
        )
        Surface(
            onClick = onRemove,
            shape = CircleShape,
            color = colors.surface.copy(alpha = 0.9f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(20.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                AppGlyph(
                    kind = AppGlyphKind.CLOSE,
                    size = 12.dp,
                    contentDescription = stringResource(Res.string.fert_remove_photo),
                )
            }
        }
    }
}
