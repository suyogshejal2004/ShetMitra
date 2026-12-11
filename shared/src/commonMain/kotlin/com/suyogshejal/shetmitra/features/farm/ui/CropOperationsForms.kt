package com.suyogshejal.shetmitra.features.farm.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.components.cards.ActionCard
import com.suyogshejal.shetmitra.core.design.components.cards.OutlinedCard
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.components.inputs.AppDatePickerField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppDropdown
import com.suyogshejal.shetmitra.core.design.components.inputs.AppNumberField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextArea
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextField
import com.suyogshejal.shetmitra.core.design.components.selection.FilterChip
import com.suyogshejal.shetmitra.core.design.components.sheets.AppModalBottomSheet
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.features.farm.domain.ApplicationMethod
import com.suyogshejal.shetmitra.features.farm.domain.AreaUnit
import com.suyogshejal.shetmitra.features.farm.domain.CropObservation
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerProductEntry
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerQuantityUnit
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerSession
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerType
import com.suyogshejal.shetmitra.features.farm.domain.ObservationCategory
import com.suyogshejal.shetmitra.features.farm.domain.ObservationSeverity
import com.suyogshejal.shetmitra.features.farm.domain.ObservationStatus
import com.suyogshejal.shetmitra.features.farm.domain.SprayCategory
import com.suyogshejal.shetmitra.features.farm.domain.SprayProductEntry
import com.suyogshejal.shetmitra.features.farm.domain.SprayProductUnit
import com.suyogshejal.shetmitra.features.farm.domain.SprayPurpose
import com.suyogshejal.shetmitra.features.farm.domain.SpraySession
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.LocaleFormatter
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
import shetmitra.shared.generated.resources.fert_add_product_cta
import shetmitra.shared.generated.resources.fert_add_title
import shetmitra.shared.generated.resources.fert_brand_label
import shetmitra.shared.generated.resources.fert_method_label
import shetmitra.shared.generated.resources.fert_product_name
import shetmitra.shared.generated.resources.fert_recent_products
import shetmitra.shared.generated.resources.fert_type_label
import shetmitra.shared.generated.resources.obs_add_title
import shetmitra.shared.generated.resources.obs_category_label
import shetmitra.shared.generated.resources.obs_severity_label
import shetmitra.shared.generated.resources.photo_add_title
import shetmitra.shared.generated.resources.rec_qty_label
import shetmitra.shared.generated.resources.rec_title_label
import shetmitra.shared.generated.resources.rec_type_expense
import shetmitra.shared.generated.resources.rec_type_fertilizer
import shetmitra.shared.generated.resources.rec_type_irrigation
import shetmitra.shared.generated.resources.rec_type_pest
import shetmitra.shared.generated.resources.rec_type_spray
import shetmitra.shared.generated.resources.spray_active_ing
import shetmitra.shared.generated.resources.spray_add_title
import shetmitra.shared.generated.resources.spray_category_label
import shetmitra.shared.generated.resources.spray_label_ref
import shetmitra.shared.generated.resources.spray_linked_obs
import shetmitra.shared.generated.resources.spray_phi_label
import shetmitra.shared.generated.resources.spray_product_name
import shetmitra.shared.generated.resources.spray_purpose_label
import shetmitra.shared.generated.resources.spray_rei_label
import shetmitra.shared.generated.resources.spray_safety_notes
import shetmitra.shared.generated.resources.spray_target_label
import shetmitra.shared.generated.resources.spray_water_label
import shetmitra.shared.generated.resources.workspace_quick_add
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

enum class QuickAddAction {
    PROGRESS_PHOTO,
    FERTILIZER,
    SPRAY,
    OBSERVATION,
    IRRIGATION,
    OTHER_EXPENSE,
}

@Composable
fun QuickAddMenuSheet(
    onDismiss: () -> Unit,
    onSelect: (QuickAddAction) -> Unit,
) {
    val spacing = AppTheme.spacing
    AppModalBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.workspace_quick_add),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            ActionCard(
                title = stringResource(Res.string.photo_add_title),
                subtitle = "",
                leadingIcon = { AppGlyph(kind = AppGlyphKind.INFO) },
                onClick = { onSelect(QuickAddAction.PROGRESS_PHOTO) },
            )
            ActionCard(
                title = stringResource(Res.string.rec_type_fertilizer),
                subtitle = "",
                leadingIcon = { AppGlyph(kind = AppGlyphKind.ADD) },
                onClick = { onSelect(QuickAddAction.FERTILIZER) },
            )
            ActionCard(
                title = stringResource(Res.string.rec_type_spray),
                subtitle = "",
                leadingIcon = { AppGlyph(kind = AppGlyphKind.WARNING) },
                onClick = { onSelect(QuickAddAction.SPRAY) },
            )
            ActionCard(
                title = stringResource(Res.string.obs_add_title),
                subtitle = "",
                leadingIcon = { AppGlyph(kind = AppGlyphKind.EYE) },
                onClick = { onSelect(QuickAddAction.OBSERVATION) },
            )
            ActionCard(
                title = stringResource(Res.string.rec_type_irrigation),
                subtitle = "",
                leadingIcon = { AppGlyph(kind = AppGlyphKind.CLOCK) },
                onClick = { onSelect(QuickAddAction.IRRIGATION) },
            )
            ActionCard(
                title = stringResource(Res.string.rec_type_expense),
                subtitle = "",
                leadingIcon = { AppGlyph(kind = AppGlyphKind.RECORDS) },
                onClick = { onSelect(QuickAddAction.OTHER_EXPENSE) },
            )
        }
    }
}

private class MutableFertilizerDraft(
    name: String = "",
    type: FertilizerType = FertilizerType.CHEMICAL,
    brand: String = "",
    qty: String = "",
    unit: FertilizerQuantityUnit = FertilizerQuantityUnit.KG,
    cost: String = "",
) {
    var name by mutableStateOf(name)
    var type by mutableStateOf(type)
    var brand by mutableStateOf(brand)
    var qty by mutableStateOf(qty)
    var unit by mutableStateOf(unit)
    var cost by mutableStateOf(cost)
}

@OptIn(ExperimentalTime::class)
@Composable
fun FertilizerFormSheet(
    initial: FertilizerSession? = null,
    defaultArea: Double,
    defaultAreaUnit: AreaUnit,
    recentProducts: List<String>,
    language: AppLanguage,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (FarmUiEvent.SaveFertilizerSession) -> Unit,
) {
    val spacing = AppTheme.spacing
    val colors = AppTheme.colors
    val drafts = remember(initial) {
        mutableStateListOf<MutableFertilizerDraft>().apply {
            if (initial != null && initial.products.isNotEmpty()) {
                initial.products.forEach {
                    add(
                        MutableFertilizerDraft(
                            name = it.productName,
                            type = it.fertilizerType,
                            brand = it.brand,
                            qty = it.quantity.toString(),
                            unit = it.quantityUnit,
                            cost = it.productCost?.toString().orEmpty(),
                        ),
                    )
                }
            } else {
                add(MutableFertilizerDraft())
            }
        }
    }

    var dateMillis by remember(initial) {
        mutableLongStateOf(initial?.appliedAtEpochMs ?: Clock.System.now().toEpochMilliseconds())
    }
    var areaText by remember(initial) { mutableStateOf((initial?.appliedArea ?: defaultArea).toString()) }
    var areaUnit by remember(initial) { mutableStateOf(initial?.areaUnit ?: defaultAreaUnit) }
    var method by remember(initial) { mutableStateOf(initial?.applicationMethod ?: ApplicationMethod.SOIL) }
    var labourCostText by remember(initial) { mutableStateOf(initial?.labourCost?.toString().orEmpty()) }
    var otherCostText by remember(initial) { mutableStateOf(initial?.otherCost?.toString().orEmpty()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }

    val typeLabels = FertilizerType.entries.associateWith { it.localizedLabel() }
    val unitLabels = FertilizerQuantityUnit.entries.associateWith { it.localizedLabel() }
    val areaUnitLabels = AreaUnit.entries.associateWith { it.localizedLabel() }
    val methodLabels = ApplicationMethod.entries.associateWith { it.localizedLabel() }

    val productCostSum = drafts.mapNotNull { it.cost.toDoubleOrNull() }.takeIf { it.isNotEmpty() }?.sum()
    val labourCost = labourCostText.toDoubleOrNull()
    val otherCost = otherCostText.toDoubleOrNull()
    val computedTotal = listOfNotNull(productCostSum, labourCost, otherCost).takeIf { it.isNotEmpty() }?.sum()

    val validProducts = drafts.all { it.name.isNotBlank() && (it.qty.toDoubleOrNull() ?: 0.0) > 0.0 }
    val validArea = (areaText.toDoubleOrNull() ?: 0.0) > 0.0

    AppModalBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.fert_add_title),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
            modifier = Modifier.animateContentSize(),
        ) {
            if (recentProducts.isNotEmpty()) {
                Text(
                    text = stringResource(Res.string.fert_recent_products),
                    style = AppTheme.typography.caption,
                    color = colors.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    recentProducts.forEach { prodName ->
                        FilterChip(
                            label = prodName,
                            selected = drafts.lastOrNull()?.name == prodName,
                            onClick = { drafts.lastOrNull()?.let { it.name = prodName } },
                        )
                    }
                }
            }

            drafts.forEachIndexed { idx, draft ->
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "#${idx + 1}",
                                style = AppTheme.typography.label,
                                color = colors.primary,
                            )
                            if (drafts.size > 1) {
                                TextButton(
                                    text = stringResource(Res.string.action_delete),
                                    onClick = { drafts.removeAt(idx) },
                                )
                            }
                        }
                        AppTextField(
                            value = draft.name,
                            onValueChange = { draft.name = it },
                            label = stringResource(Res.string.fert_product_name),
                            required = true,
                        )
                        AppDropdown(
                            label = stringResource(Res.string.fert_type_label),
                            options = FertilizerType.entries,
                            selectedOption = draft.type,
                            optionLabel = { typeLabels[it].orEmpty() },
                            onSelect = { draft.type = it },
                        )
                        AppTextField(
                            value = draft.brand,
                            onValueChange = { draft.brand = it },
                            label = stringResource(Res.string.fert_brand_label),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        ) {
                            AppNumberField(
                                value = draft.qty,
                                onValueChange = { draft.qty = it },
                                label = stringResource(Res.string.rec_qty_label),
                                required = true,
                                modifier = Modifier.weight(1f),
                            )
                            AppDropdown(
                                label = stringResource(Res.string.rec_qty_label),
                                options = FertilizerQuantityUnit.entries,
                                selectedOption = draft.unit,
                                optionLabel = { unitLabels[it].orEmpty() },
                                onSelect = { draft.unit = it },
                                modifier = Modifier.weight(0.9f),
                            )
                        }
                        AppNumberField(
                            value = draft.cost,
                            onValueChange = { draft.cost = it },
                            label = stringResource(Res.string.cost_product_label),
                        )
                    }
                }
            }

            OutlinedButton(
                text = stringResource(Res.string.fert_add_product_cta),
                onClick = { drafts.add(MutableFertilizerDraft()) },
                fullWidth = true,
            )

            AppDatePickerField(
                label = stringResource(Res.string.applied_date_label),
                formattedDate = formatEpochMillisDate(dateMillis, language),
                initialSelectedMillis = dateMillis,
                onDateSelected = { dateMillis = it },
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                AppNumberField(
                    value = areaText,
                    onValueChange = { areaText = it },
                    label = stringResource(Res.string.applied_area_label),
                    required = true,
                    modifier = Modifier.weight(1f),
                )
                AppDropdown(
                    label = stringResource(Res.string.applied_area_label),
                    options = AreaUnit.entries,
                    selectedOption = areaUnit,
                    optionLabel = { areaUnitLabels[it].orEmpty() },
                    onSelect = { areaUnit = it },
                    modifier = Modifier.weight(0.9f),
                )
            }

            AppDropdown(
                label = stringResource(Res.string.fert_method_label),
                options = ApplicationMethod.entries,
                selectedOption = method,
                optionLabel = { methodLabels[it].orEmpty() },
                onSelect = { method = it },
            )

            HorizontalDivider(color = colors.outlineVariant)

            AppNumberField(
                value = labourCostText,
                onValueChange = { labourCostText = it },
                label = stringResource(Res.string.cost_labour_label),
            )
            AppNumberField(
                value = otherCostText,
                onValueChange = { otherCostText = it },
                label = stringResource(Res.string.cost_other_label),
            )
            if (computedTotal != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = spacing.xs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(text = stringResource(Res.string.cost_total_label), style = AppTheme.typography.title, color = colors.onSurface)
                    Text(text = LocaleFormatter.formatCurrency(computedTotal, "INR", language), style = AppTheme.typography.title, color = colors.primary)
                }
            }

            AppTextArea(
                value = notes,
                onValueChange = { notes = it },
                label = stringResource(Res.string.farm_notes_label),
            )

            PrimaryButton(
                text = stringResource(Res.string.action_save),
                onClick = {
                    val products = drafts.map { d ->
                        FertilizerProductEntry(
                            id = "",
                            sessionId = initial?.id.orEmpty(),
                            productName = d.name.trim(),
                            fertilizerType = d.type,
                            brand = d.brand.trim(),
                            quantity = d.qty.toDoubleOrNull() ?: 0.0,
                            quantityUnit = d.unit,
                            productCost = d.cost.toDoubleOrNull(),
                        )
                    }
                    onSave(
                        FarmUiEvent.SaveFertilizerSession(
                            existingId = initial?.id,
                            appliedAtEpochMs = dateMillis,
                            appliedArea = areaText.toDoubleOrNull() ?: defaultArea,
                            areaUnit = areaUnit,
                            applicationMethod = method,
                            notes = notes,
                            products = products,
                            productCostTotal = productCostSum,
                            labourCost = labourCost,
                            otherCost = otherCost,
                        ),
                    )
                },
                enabled = !isSubmitting && validProducts && validArea,
                loading = isSubmitting,
                fullWidth = true,
            )
        }
    }
}

private class MutableSprayDraft(
    name: String = "",
    brand: String = "",
    category: SprayCategory = SprayCategory.INSECTICIDE,
    activeIngredient: String = "",
    qty: String = "",
    unit: SprayProductUnit = SprayProductUnit.ML,
    cost: String = "",
) {
    var name by mutableStateOf(name)
    var brand by mutableStateOf(brand)
    var category by mutableStateOf(category)
    var activeIngredient by mutableStateOf(activeIngredient)
    var qty by mutableStateOf(qty)
    var unit by mutableStateOf(unit)
    var cost by mutableStateOf(cost)
}

@OptIn(ExperimentalTime::class)
@Composable
fun SprayFormSheet(
    initial: SpraySession? = null,
    defaultArea: Double,
    defaultAreaUnit: AreaUnit,
    recentProducts: List<String>,
    observations: List<CropObservation>,
    language: AppLanguage,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (FarmUiEvent.SaveSpraySession) -> Unit,
) {
    val spacing = AppTheme.spacing
    val colors = AppTheme.colors
    val drafts = remember(initial) {
        mutableStateListOf<MutableSprayDraft>().apply {
            if (initial != null && initial.products.isNotEmpty()) {
                initial.products.forEach {
                    add(
                        MutableSprayDraft(
                            name = it.productName,
                            brand = it.brand,
                            category = it.category,
                            activeIngredient = it.activeIngredient,
                            qty = it.quantity.toString(),
                            unit = it.quantityUnit,
                            cost = it.productCost?.toString().orEmpty(),
                        ),
                    )
                }
            } else {
                add(MutableSprayDraft())
            }
        }
    }

    var dateMillis by remember(initial) {
        mutableLongStateOf(initial?.appliedAtEpochMs ?: Clock.System.now().toEpochMilliseconds())
    }
    var purpose by remember(initial) { mutableStateOf(initial?.purpose ?: SprayPurpose.PEST_CONTROL) }
    var targetName by remember(initial) { mutableStateOf(initial?.targetName.orEmpty()) }
    var linkedObs by remember(initial) {
        mutableStateOf(observations.firstOrNull { it.id == initial?.linkedObservationId })
    }
    var waterText by remember(initial) { mutableStateOf(initial?.waterVolumeLiters?.toString().orEmpty()) }
    var areaText by remember(initial) { mutableStateOf((initial?.appliedArea ?: defaultArea).toString()) }
    var areaUnit by remember(initial) { mutableStateOf(initial?.areaUnit ?: defaultAreaUnit) }
    var method by remember(initial) { mutableStateOf(initial?.applicationMethod ?: ApplicationMethod.FOLIAR) }
    var phiText by remember(initial) { mutableStateOf(initial?.preHarvestIntervalDays?.toString().orEmpty()) }
    var reiText by remember(initial) { mutableStateOf(initial?.reEntryIntervalHours?.toString().orEmpty()) }
    var labelRef by remember(initial) { mutableStateOf(initial?.labelReference.orEmpty()) }
    var safetyNotes by remember(initial) { mutableStateOf(initial?.safetyNotes.orEmpty()) }
    var labourCostText by remember(initial) { mutableStateOf(initial?.labourCost?.toString().orEmpty()) }
    var otherCostText by remember(initial) { mutableStateOf(initial?.otherCost?.toString().orEmpty()) }

    val catLabels = SprayCategory.entries.associateWith { it.localizedLabel() }
    val unitLabels = SprayProductUnit.entries.associateWith { it.localizedLabel() }
    val purposeLabels = SprayPurpose.entries.associateWith { it.localizedLabel() }
    val areaUnitLabels = AreaUnit.entries.associateWith { it.localizedLabel() }
    val methodLabels = ApplicationMethod.entries.associateWith { it.localizedLabel() }

    val productCostSum = drafts.mapNotNull { it.cost.toDoubleOrNull() }.takeIf { it.isNotEmpty() }?.sum()
    val labourCost = labourCostText.toDoubleOrNull()
    val otherCost = otherCostText.toDoubleOrNull()
    val computedTotal = listOfNotNull(productCostSum, labourCost, otherCost).takeIf { it.isNotEmpty() }?.sum()

    val validProducts = drafts.all { it.name.isNotBlank() && (it.qty.toDoubleOrNull() ?: 0.0) > 0.0 }
    val validArea = (areaText.toDoubleOrNull() ?: 0.0) > 0.0

    AppModalBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.spray_add_title),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
            modifier = Modifier.animateContentSize(),
        ) {
            if (recentProducts.isNotEmpty()) {
                Text(
                    text = stringResource(Res.string.fert_recent_products),
                    style = AppTheme.typography.caption,
                    color = colors.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    recentProducts.forEach { prodName ->
                        FilterChip(
                            label = prodName,
                            selected = drafts.lastOrNull()?.name == prodName,
                            onClick = { drafts.lastOrNull()?.let { it.name = prodName } },
                        )
                    }
                }
            }

            drafts.forEachIndexed { idx, draft ->
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(text = "#${idx + 1}", style = AppTheme.typography.label, color = colors.primary)
                            if (drafts.size > 1) {
                                TextButton(
                                    text = stringResource(Res.string.action_delete),
                                    onClick = { drafts.removeAt(idx) },
                                )
                            }
                        }
                        AppTextField(
                            value = draft.name,
                            onValueChange = { draft.name = it },
                            label = stringResource(Res.string.spray_product_name),
                            required = true,
                        )
                        AppDropdown(
                            label = stringResource(Res.string.spray_category_label),
                            options = SprayCategory.entries,
                            selectedOption = draft.category,
                            optionLabel = { catLabels[it].orEmpty() },
                            onSelect = { draft.category = it },
                        )
                        AppTextField(
                            value = draft.brand,
                            onValueChange = { draft.brand = it },
                            label = stringResource(Res.string.fert_brand_label),
                        )
                        AppTextField(
                            value = draft.activeIngredient,
                            onValueChange = { draft.activeIngredient = it },
                            label = stringResource(Res.string.spray_active_ing),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        ) {
                            AppNumberField(
                                value = draft.qty,
                                onValueChange = { draft.qty = it },
                                label = stringResource(Res.string.rec_qty_label),
                                required = true,
                                modifier = Modifier.weight(1f),
                            )
                            AppDropdown(
                                label = stringResource(Res.string.rec_qty_label),
                                options = SprayProductUnit.entries,
                                selectedOption = draft.unit,
                                optionLabel = { unitLabels[it].orEmpty() },
                                onSelect = { draft.unit = it },
                                modifier = Modifier.weight(0.9f),
                            )
                        }
                        AppNumberField(
                            value = draft.cost,
                            onValueChange = { draft.cost = it },
                            label = stringResource(Res.string.cost_product_label),
                        )
                    }
                }
            }

            OutlinedButton(
                text = stringResource(Res.string.fert_add_product_cta),
                onClick = { drafts.add(MutableSprayDraft()) },
                fullWidth = true,
            )

            AppDropdown(
                label = stringResource(Res.string.spray_purpose_label),
                options = SprayPurpose.entries,
                selectedOption = purpose,
                optionLabel = { purposeLabels[it].orEmpty() },
                onSelect = { purpose = it },
            )
            AppTextField(
                value = targetName,
                onValueChange = { targetName = it },
                label = stringResource(Res.string.spray_target_label),
            )
            if (observations.isNotEmpty()) {
                AppDropdown(
                    label = stringResource(Res.string.spray_linked_obs),
                    options = observations,
                    selectedOption = linkedObs,
                    optionLabel = { it.title },
                    onSelect = { linkedObs = it },
                )
            }

            AppDatePickerField(
                label = stringResource(Res.string.applied_date_label),
                formattedDate = formatEpochMillisDate(dateMillis, language),
                initialSelectedMillis = dateMillis,
                onDateSelected = { dateMillis = it },
                modifier = Modifier.fillMaxWidth(),
            )
            AppNumberField(
                value = waterText,
                onValueChange = { waterText = it },
                label = stringResource(Res.string.spray_water_label),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                AppNumberField(
                    value = areaText,
                    onValueChange = { areaText = it },
                    label = stringResource(Res.string.applied_area_label),
                    required = true,
                    modifier = Modifier.weight(1f),
                )
                AppDropdown(
                    label = stringResource(Res.string.applied_area_label),
                    options = AreaUnit.entries,
                    selectedOption = areaUnit,
                    optionLabel = { areaUnitLabels[it].orEmpty() },
                    onSelect = { areaUnit = it },
                    modifier = Modifier.weight(0.9f),
                )
            }
            AppDropdown(
                label = stringResource(Res.string.fert_method_label),
                options = ApplicationMethod.entries,
                selectedOption = method,
                optionLabel = { methodLabels[it].orEmpty() },
                onSelect = { method = it },
            )

            HorizontalDivider(color = colors.outlineVariant)

            AppNumberField(
                value = phiText,
                onValueChange = { phiText = it },
                label = stringResource(Res.string.spray_phi_label),
                allowDecimal = false,
            )
            AppNumberField(
                value = reiText,
                onValueChange = { reiText = it },
                label = stringResource(Res.string.spray_rei_label),
                allowDecimal = false,
            )
            AppTextField(
                value = labelRef,
                onValueChange = { labelRef = it },
                label = stringResource(Res.string.spray_label_ref),
            )
            AppTextArea(
                value = safetyNotes,
                onValueChange = { safetyNotes = it },
                label = stringResource(Res.string.spray_safety_notes),
            )

            HorizontalDivider(color = colors.outlineVariant)

            AppNumberField(
                value = labourCostText,
                onValueChange = { labourCostText = it },
                label = stringResource(Res.string.cost_labour_label),
            )
            AppNumberField(
                value = otherCostText,
                onValueChange = { otherCostText = it },
                label = stringResource(Res.string.cost_other_label),
            )
            if (computedTotal != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = spacing.xs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(text = stringResource(Res.string.cost_total_label), style = AppTheme.typography.title, color = colors.onSurface)
                    Text(text = LocaleFormatter.formatCurrency(computedTotal, "INR", language), style = AppTheme.typography.title, color = colors.primary)
                }
            }

            PrimaryButton(
                text = stringResource(Res.string.action_save),
                onClick = {
                    val products = drafts.map { d ->
                        SprayProductEntry(
                            id = "",
                            sessionId = initial?.id.orEmpty(),
                            productName = d.name.trim(),
                            brand = d.brand.trim(),
                            category = d.category,
                            activeIngredient = d.activeIngredient.trim(),
                            quantity = d.qty.toDoubleOrNull() ?: 0.0,
                            quantityUnit = d.unit,
                            productCost = d.cost.toDoubleOrNull(),
                        )
                    }
                    onSave(
                        FarmUiEvent.SaveSpraySession(
                            existingId = initial?.id,
                            appliedAtEpochMs = dateMillis,
                            purpose = purpose,
                            targetName = targetName,
                            linkedObservationId = linkedObs?.id,
                            waterVolumeLiters = waterText.toDoubleOrNull(),
                            appliedArea = areaText.toDoubleOrNull() ?: defaultArea,
                            areaUnit = areaUnit,
                            applicationMethod = method,
                            preHarvestIntervalDays = phiText.toIntOrNull(),
                            reEntryIntervalHours = reiText.toIntOrNull(),
                            labelReference = labelRef,
                            safetyNotes = safetyNotes,
                            products = products,
                            productCostTotal = productCostSum,
                            labourCost = labourCost,
                            otherCost = otherCost,
                        ),
                    )
                },
                enabled = !isSubmitting && validProducts && validArea,
                loading = isSubmitting,
                fullWidth = true,
            )
        }
    }
}

@OptIn(ExperimentalTime::class)
@Composable
fun ObservationFormSheet(
    initial: CropObservation? = null,
    language: AppLanguage,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (FarmUiEvent.SaveObservation) -> Unit,
) {
    val spacing = AppTheme.spacing
    var category by remember(initial) { mutableStateOf(initial?.category ?: ObservationCategory.GENERAL) }
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var description by remember(initial) { mutableStateOf(initial?.description.orEmpty()) }
    var severity by remember(initial) { mutableStateOf(initial?.severity) }
    var status by remember(initial) { mutableStateOf(initial?.status ?: ObservationStatus.OPEN) }
    var dateMillis by remember(initial) {
        mutableLongStateOf(initial?.observedAtEpochMs ?: Clock.System.now().toEpochMilliseconds())
    }

    val catLabels = ObservationCategory.entries.associateWith { it.localizedLabel() }
    val sevLabels = ObservationSeverity.entries.associateWith { it.localizedLabel() }
    val statusLabels = ObservationStatus.entries.associateWith { it.localizedLabel() }

    AppModalBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.obs_add_title),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            AppDropdown(
                label = stringResource(Res.string.obs_category_label),
                options = ObservationCategory.entries,
                selectedOption = category,
                optionLabel = { catLabels[it].orEmpty() },
                onSelect = { category = it },
            )
            AppTextField(
                value = title,
                onValueChange = { title = it },
                label = stringResource(Res.string.rec_title_label),
                required = true,
            )
            AppDatePickerField(
                label = stringResource(Res.string.applied_date_label),
                formattedDate = formatEpochMillisDate(dateMillis, language),
                initialSelectedMillis = dateMillis,
                onDateSelected = { dateMillis = it },
                modifier = Modifier.fillMaxWidth(),
            )
            if (category == ObservationCategory.PEST || category == ObservationCategory.DISEASE) {
                AppDropdown(
                    label = stringResource(Res.string.obs_severity_label),
                    options = ObservationSeverity.entries,
                    selectedOption = severity,
                    optionLabel = { sevLabels[it].orEmpty() },
                    onSelect = { severity = it },
                )
            }
            AppDropdown(
                label = stringResource(Res.string.rec_type_pest),
                options = ObservationStatus.entries,
                selectedOption = status,
                optionLabel = { statusLabels[it].orEmpty() },
                onSelect = { status = it },
            )
            AppTextArea(
                value = description,
                onValueChange = { description = it },
                label = stringResource(Res.string.farm_notes_label),
            )
            PrimaryButton(
                text = stringResource(Res.string.action_save),
                onClick = {
                    onSave(
                        FarmUiEvent.SaveObservation(
                            existingId = initial?.id,
                            observedAtEpochMs = dateMillis,
                            category = category,
                            title = title,
                            description = description,
                            severity = severity,
                            status = status,
                        ),
                    )
                },
                enabled = !isSubmitting && title.isNotBlank(),
                loading = isSubmitting,
                fullWidth = true,
            )
        }
    }
}
