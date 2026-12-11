package com.suyogshejal.shetmitra.features.farm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.suyogshejal.shetmitra.core.common.AppError
import com.suyogshejal.shetmitra.core.design.components.buttons.AppFloatingActionButton
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.components.cards.ActionCard
import com.suyogshejal.shetmitra.core.design.components.cards.InformationCard
import com.suyogshejal.shetmitra.core.design.components.cards.ListItemCard
import com.suyogshejal.shetmitra.core.design.components.cards.SectionContainer
import com.suyogshejal.shetmitra.core.design.components.dialogs.CustomDialog
import com.suyogshejal.shetmitra.core.design.components.feedback.EmptyState
import com.suyogshejal.shetmitra.core.design.components.feedback.ErrorMessage
import com.suyogshejal.shetmitra.core.design.components.inputs.AppDropdown
import com.suyogshejal.shetmitra.core.design.components.inputs.AppNumberField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextArea
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextField
import com.suyogshejal.shetmitra.core.design.components.navigation.AppTopBar
import com.suyogshejal.shetmitra.core.design.components.selection.FilterChip
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.features.farm.domain.AreaUnit
import com.suyogshejal.shetmitra.features.farm.domain.CropType
import com.suyogshejal.shetmitra.features.farm.domain.CycleStatus
import com.suyogshejal.shetmitra.features.farm.domain.Farm
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecordType
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.LocaleFormatter
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_cancel
import shetmitra.shared.generated.resources.error_network_description
import shetmitra.shared.generated.resources.state_error_generic
import shetmitra.shared.generated.resources.crop_add_cta
import shetmitra.shared.generated.resources.crop_area_label
import shetmitra.shared.generated.resources.crop_establishments_empty_desc
import shetmitra.shared.generated.resources.crop_establishments_empty_title
import shetmitra.shared.generated.resources.crop_establishments_title
import shetmitra.shared.generated.resources.crop_initial_cycle_bahar
import shetmitra.shared.generated.resources.crop_initial_cycle_label
import shetmitra.shared.generated.resources.crop_initial_cycle_plant
import shetmitra.shared.generated.resources.crop_initial_cycle_season
import shetmitra.shared.generated.resources.crop_other
import shetmitra.shared.generated.resources.crop_pomegranate
import shetmitra.shared.generated.resources.crop_save_cta
import shetmitra.shared.generated.resources.crop_sugarcane
import shetmitra.shared.generated.resources.crop_type_label
import shetmitra.shared.generated.resources.crop_variety_label
import shetmitra.shared.generated.resources.cycle_status_active
import shetmitra.shared.generated.resources.cycle_status_archived
import shetmitra.shared.generated.resources.cycle_status_completed
import shetmitra.shared.generated.resources.farm_add_cta
import shetmitra.shared.generated.resources.farm_add_plot_cta
import shetmitra.shared.generated.resources.farm_archive_cta
import shetmitra.shared.generated.resources.farm_area_label
import shetmitra.shared.generated.resources.farm_edit_cta
import shetmitra.shared.generated.resources.farm_empty_desc
import shetmitra.shared.generated.resources.farm_empty_title
import shetmitra.shared.generated.resources.farm_location_label
import shetmitra.shared.generated.resources.farm_name_label
import shetmitra.shared.generated.resources.farm_nav_title
import shetmitra.shared.generated.resources.farm_notes_label
import shetmitra.shared.generated.resources.farm_plots_empty_desc
import shetmitra.shared.generated.resources.farm_plots_empty_title
import shetmitra.shared.generated.resources.farm_plots_title
import shetmitra.shared.generated.resources.farm_restore_cta
import shetmitra.shared.generated.resources.farm_save_cta
import shetmitra.shared.generated.resources.farm_show_archived
import shetmitra.shared.generated.resources.plot_name_label
import shetmitra.shared.generated.resources.plot_save_cta
import shetmitra.shared.generated.resources.plot_soil_label
import shetmitra.shared.generated.resources.rec_type_activity
import shetmitra.shared.generated.resources.rec_type_expense
import shetmitra.shared.generated.resources.rec_type_fertilizer
import shetmitra.shared.generated.resources.rec_type_harvest
import shetmitra.shared.generated.resources.rec_type_irrigation
import shetmitra.shared.generated.resources.rec_type_journal
import shetmitra.shared.generated.resources.rec_type_labour
import shetmitra.shared.generated.resources.rec_type_pest
import shetmitra.shared.generated.resources.rec_type_spray
import shetmitra.shared.generated.resources.unit_acre
import shetmitra.shared.generated.resources.unit_guntha
import shetmitra.shared.generated.resources.unit_hectare

@Composable
internal fun AppError.localizedText(): String = when (this) {
    AppError.NetworkUnavailable -> stringResource(Res.string.error_network_description)
    is AppError.Validation -> reasonKey.ifBlank { stringResource(Res.string.state_error_generic) }
    else -> stringResource(Res.string.state_error_generic)
}

@Composable
internal fun AreaUnit.localizedLabel(): String = when (this) {
    AreaUnit.ACRE -> stringResource(Res.string.unit_acre)
    AreaUnit.HECTARE -> stringResource(Res.string.unit_hectare)
    AreaUnit.GUNTHA -> stringResource(Res.string.unit_guntha)
}

@Composable
internal fun CropType.localizedLabel(): String = when (this) {
    CropType.POMEGRANATE -> stringResource(Res.string.crop_pomegranate)
    CropType.SUGARCANE -> stringResource(Res.string.crop_sugarcane)
    CropType.OTHER -> stringResource(Res.string.crop_other)
}

@Composable
internal fun CycleStatus.localizedLabel(): String = when (this) {
    CycleStatus.ACTIVE -> stringResource(Res.string.cycle_status_active)
    CycleStatus.COMPLETED -> stringResource(Res.string.cycle_status_completed)
    CycleStatus.ARCHIVED -> stringResource(Res.string.cycle_status_archived)
}

@Composable
internal fun FarmRecordType.localizedLabel(): String = when (this) {
    FarmRecordType.ACTIVITY -> stringResource(Res.string.rec_type_activity)
    FarmRecordType.EXPENSE -> stringResource(Res.string.rec_type_expense)
    FarmRecordType.FERTILIZER -> stringResource(Res.string.rec_type_fertilizer)
    FarmRecordType.SPRAY -> stringResource(Res.string.rec_type_spray)
    FarmRecordType.IRRIGATION -> stringResource(Res.string.rec_type_irrigation)
    FarmRecordType.LABOUR -> stringResource(Res.string.rec_type_labour)
    FarmRecordType.PEST_OBSERVATION -> stringResource(Res.string.rec_type_pest)
    FarmRecordType.HARVEST -> stringResource(Res.string.rec_type_harvest)
    FarmRecordType.JOURNAL_NOTE -> stringResource(Res.string.rec_type_journal)
}

@Composable
fun FarmListScreen(
    uiState: FarmUiState,
    ownerUid: String?,
    language: AppLanguage,
    onEvent: (FarmUiEvent) -> Unit,
    onOpenFarm: (String) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    var editingFarm by remember { mutableStateOf<Farm?>(null) }
    var showFarmDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize().background(colors.background).safeContentPadding(),
        containerColor = colors.background,
        topBar = {
            AppTopBar(
                title = stringResource(Res.string.farm_nav_title),
                onNavigateBack = onBack,
            )
        },
        floatingActionButton = {
            AppFloatingActionButton(
                onClick = {
                    editingFarm = null
                    showFarmDialog = true
                },
                contentDescription = stringResource(Res.string.farm_add_cta),
                icon = { AppGlyph(kind = AppGlyphKind.ADD) },
            )
        },
    ) { padding ->
        FarmListBody(
            uiState = uiState,
            language = language,
            onEvent = onEvent,
            onOpenFarm = onOpenFarm,
            onEditFarm = {
                editingFarm = it
                showFarmDialog = true
            },
            onAddFarm = {
                editingFarm = null
                showFarmDialog = true
            },
            modifier = Modifier.fillMaxSize().padding(padding),
        )
    }

    if (showFarmDialog) {
        FarmEditorDialog(
            initial = editingFarm,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showFarmDialog = false },
            onSave = { name, location, area, unit, notes ->
                onEvent(
                    FarmUiEvent.SaveFarm(
                        existingId = editingFarm?.id,
                        ownerUid = ownerUid,
                        name = name,
                        location = location,
                        totalArea = area,
                        areaUnit = unit,
                        notes = notes,
                    ),
                )
                showFarmDialog = false
            },
        )
    }
}

@Composable
fun FarmListBody(
    uiState: FarmUiState,
    language: AppLanguage,
    onEvent: (FarmUiEvent) -> Unit,
    onOpenFarm: (String) -> Unit,
    onEditFarm: (Farm) -> Unit,
    onAddFarm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    CenteredMaxWidthContainer(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            uiState.error?.let { ErrorMessage(message = it.localizedText()) }

            FilterChip(
                label = stringResource(Res.string.farm_show_archived),
                selected = uiState.includeArchivedFarms,
                onClick = { onEvent(FarmUiEvent.SetIncludeArchivedFarms(!uiState.includeArchivedFarms)) },
            )

            if (uiState.farms.isEmpty()) {
                EmptyState(
                    title = stringResource(Res.string.farm_empty_title),
                    description = stringResource(Res.string.farm_empty_desc),
                    primaryActionLabel = stringResource(Res.string.farm_add_cta),
                    onPrimaryAction = onAddFarm,
                )
            } else {
                uiState.farms.forEach { farm ->
                    val areaText = "${LocaleFormatter.formatDecimal(farm.totalArea, 2, language)} ${farm.areaUnit.localizedLabel()}"
                    ListItemCard(
                        title = farm.name,
                        subtitle = "${farm.location} • $areaText",
                        trailing = {
                            Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                                TextButton(
                                    text = stringResource(Res.string.farm_edit_cta),
                                    onClick = { onEditFarm(farm) },
                                )
                                TextButton(
                                    text = stringResource(
                                        if (farm.isArchived) Res.string.farm_restore_cta else Res.string.farm_archive_cta
                                    ),
                                    onClick = { onEvent(FarmUiEvent.SetFarmArchived(farm.id, !farm.isArchived)) },
                                )
                            }
                        },
                        onClick = {
                            onEvent(FarmUiEvent.SelectFarm(farm.id))
                            onOpenFarm(farm.id)
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun FarmEditorModal(
    initial: Farm?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, location: String, area: Double, unit: AreaUnit, notes: String) -> Unit,
) {
    FarmEditorDialog(
        initial = initial,
        isSubmitting = isSubmitting,
        onDismiss = onDismiss,
        onSave = onSave,
    )
}

@Composable
fun FarmDetailScreen(
    uiState: FarmUiState,
    ownerUid: String?,
    language: AppLanguage,
    onEvent: (FarmUiEvent) -> Unit,
    onOpenWorkspace: (String) -> Unit,
    onBack: () -> Unit,
) {
    val farm = uiState.selectedFarm
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    var showEditFarmDialog by remember { mutableStateOf(false) }
    var showPlotDialog by remember { mutableStateOf(false) }
    var showCropDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize().background(colors.background).safeContentPadding(),
        containerColor = colors.background,
        topBar = {
            AppTopBar(
                title = farm?.name ?: stringResource(Res.string.farm_nav_title),
                onNavigateBack = onBack,
            )
        },
    ) { padding ->
        CenteredMaxWidthContainer(
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(spacing.lg),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                uiState.error?.let { ErrorMessage(message = it.localizedText()) }

                if (farm != null) {
                    val farmArea = "${LocaleFormatter.formatDecimal(farm.totalArea, 2, language)} ${farm.areaUnit.localizedLabel()}"
                    InformationCard(
                        title = farm.name,
                        description = "${farm.location} • $farmArea",
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        OutlinedButton(
                            text = stringResource(Res.string.farm_edit_cta),
                            onClick = { showEditFarmDialog = true },
                        )
                        OutlinedButton(
                            text = stringResource(
                                if (farm.isArchived) Res.string.farm_restore_cta else Res.string.farm_archive_cta
                            ),
                            onClick = { onEvent(FarmUiEvent.SetFarmArchived(farm.id, !farm.isArchived)) },
                        )
                    }

                    SectionContainer(title = stringResource(Res.string.farm_plots_title)) {
                        if (uiState.plots.isEmpty()) {
                            EmptyState(
                                title = stringResource(Res.string.farm_plots_empty_title),
                                description = stringResource(Res.string.farm_plots_empty_desc),
                                primaryActionLabel = stringResource(Res.string.farm_add_plot_cta),
                                onPrimaryAction = { showPlotDialog = true },
                            )
                        } else {
                            uiState.plots.forEach { plot ->
                                val plotArea = "${LocaleFormatter.formatDecimal(plot.area, 2, language)} ${plot.areaUnit.localizedLabel()}"
                                val subtitle = if (plot.soilType.isBlank()) plotArea else "$plotArea • ${plot.soilType}"
                                ListItemCard(title = plot.name, subtitle = subtitle)
                            }
                            OutlinedButton(
                                text = stringResource(Res.string.farm_add_plot_cta),
                                onClick = { showPlotDialog = true },
                                fullWidth = true,
                            )
                        }
                    }

                    SectionContainer(title = stringResource(Res.string.crop_establishments_title)) {
                        if (uiState.establishments.isEmpty()) {
                            EmptyState(
                                title = stringResource(Res.string.crop_establishments_empty_title),
                                description = stringResource(Res.string.crop_establishments_empty_desc),
                                primaryActionLabel = if (uiState.plots.isNotEmpty()) stringResource(Res.string.crop_add_cta) else null,
                                onPrimaryAction = if (uiState.plots.isNotEmpty()) { { showCropDialog = true } } else null,
                            )
                        } else {
                            uiState.establishments.forEach { est ->
                                val plotName = uiState.plots.firstOrNull { it.id == est.plotId }?.name.orEmpty()
                                val area = "${LocaleFormatter.formatDecimal(est.cultivationArea, 2, language)} ${est.areaUnit.localizedLabel()}"
                                val title = "${est.cropType.localizedLabel()} — ${est.variety}"
                                val subtitle = if (plotName.isBlank()) area else "$plotName • $area"
                                ActionCard(
                                    title = title,
                                    subtitle = subtitle,
                                    onClick = {
                                        onEvent(FarmUiEvent.SelectEstablishment(est.id))
                                        onOpenWorkspace(est.id)
                                    },
                                )
                            }
                            PrimaryButton(
                                text = stringResource(Res.string.crop_add_cta),
                                onClick = { showCropDialog = true },
                                enabled = uiState.plots.isNotEmpty(),
                                fullWidth = true,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditFarmDialog && farm != null) {
        FarmEditorDialog(
            initial = farm,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showEditFarmDialog = false },
            onSave = { name, location, area, unit, notes ->
                onEvent(
                    FarmUiEvent.SaveFarm(
                        existingId = farm.id,
                        ownerUid = ownerUid,
                        name = name,
                        location = location,
                        totalArea = area,
                        areaUnit = unit,
                        notes = notes,
                    ),
                )
                showEditFarmDialog = false
            },
        )
    }

    if (showPlotDialog && farm != null) {
        PlotEditorDialog(
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showPlotDialog = false },
            onSave = { name, area, unit, soil, notes ->
                onEvent(
                    FarmUiEvent.SavePlot(
                        farmId = farm.id,
                        name = name,
                        area = area,
                        areaUnit = unit,
                        soilType = soil,
                        notes = notes,
                    ),
                )
                showPlotDialog = false
            },
        )
    }

    if (showCropDialog && farm != null && uiState.plots.isNotEmpty()) {
        val defaultBahar = stringResource(Res.string.crop_initial_cycle_bahar)
        val defaultPlant = stringResource(Res.string.crop_initial_cycle_plant)
        val defaultSeason = stringResource(Res.string.crop_initial_cycle_season)

        var selectedPlot by remember { mutableStateOf(uiState.plots.first()) }
        var cropType by remember { mutableStateOf(CropType.POMEGRANATE) }
        var variety by remember { mutableStateOf("") }
        var areaText by remember { mutableStateOf("") }
        var areaUnit by remember { mutableStateOf(selectedPlot.areaUnit) }
        var cycleTitle by remember { mutableStateOf(defaultBahar) }
        var notes by remember { mutableStateOf("") }

        val cropLabels = CropType.entries.associateWith { it.localizedLabel() }
        val unitLabels = AreaUnit.entries.associateWith { it.localizedLabel() }

        CustomDialog(
            title = stringResource(Res.string.crop_add_cta),
            onDismiss = { showCropDialog = false },
            confirmButton = {
                PrimaryButton(
                    text = stringResource(Res.string.crop_save_cta),
                    onClick = {
                        val area = areaText.toDoubleOrNull() ?: 0.0
                        onEvent(
                            FarmUiEvent.CreateEstablishment(
                                farmId = farm.id,
                                plotId = selectedPlot.id,
                                cropType = cropType,
                                variety = variety,
                                cultivationArea = area,
                                areaUnit = areaUnit,
                                initialCycleTitle = cycleTitle,
                                notes = notes,
                            ),
                        )
                        showCropDialog = false
                    },
                    enabled = !uiState.isSubmitting && variety.isNotBlank() && (areaText.toDoubleOrNull() ?: 0.0) > 0.0,
                )
            },
            dismissButton = {
                TextButton(
                    text = stringResource(Res.string.action_cancel),
                    onClick = { showCropDialog = false },
                )
            },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppDropdown(
                    label = stringResource(Res.string.plot_name_label),
                    options = uiState.plots,
                    selectedOption = selectedPlot,
                    optionLabel = { it.name },
                    onSelect = { selectedPlot = it },
                )
                AppDropdown(
                    label = stringResource(Res.string.crop_type_label),
                    options = CropType.entries,
                    selectedOption = cropType,
                    optionLabel = { cropLabels[it].orEmpty() },
                    onSelect = { next ->
                        cropType = next
                        cycleTitle = when (next) {
                            CropType.POMEGRANATE -> defaultBahar
                            CropType.SUGARCANE -> defaultPlant
                            CropType.OTHER -> defaultSeason
                        }
                    },
                )
                AppTextField(
                    value = variety,
                    onValueChange = { variety = it },
                    label = stringResource(Res.string.crop_variety_label),
                    required = true,
                )
                AppNumberField(
                    value = areaText,
                    onValueChange = { areaText = it },
                    label = stringResource(Res.string.crop_area_label),
                    required = true,
                )
                AppDropdown(
                    label = stringResource(Res.string.crop_area_label),
                    options = AreaUnit.entries,
                    selectedOption = areaUnit,
                    optionLabel = { unitLabels[it].orEmpty() },
                    onSelect = { areaUnit = it },
                )
                AppTextField(
                    value = cycleTitle,
                    onValueChange = { cycleTitle = it },
                    label = stringResource(Res.string.crop_initial_cycle_label),
                    required = true,
                )
                AppTextArea(
                    value = notes,
                    onValueChange = { notes = it },
                    label = stringResource(Res.string.farm_notes_label),
                )
            }
        }
    }
}

@Composable
private fun FarmEditorDialog(
    initial: Farm?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, location: String, area: Double, unit: AreaUnit, notes: String) -> Unit,
) {
    val spacing = AppTheme.spacing
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var location by remember(initial) { mutableStateOf(initial?.location.orEmpty()) }
    var areaText by remember(initial) { mutableStateOf(initial?.totalArea?.toString().orEmpty()) }
    var areaUnit by remember(initial) { mutableStateOf(initial?.areaUnit ?: AreaUnit.ACRE) }
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }
    val unitLabels = AreaUnit.entries.associateWith { it.localizedLabel() }

    CustomDialog(
        title = stringResource(if (initial == null) Res.string.farm_add_cta else Res.string.farm_edit_cta),
        onDismiss = onDismiss,
        confirmButton = {
            PrimaryButton(
                text = stringResource(Res.string.farm_save_cta),
                onClick = { onSave(name, location, areaText.toDoubleOrNull() ?: 0.0, areaUnit, notes) },
                enabled = !isSubmitting && name.isNotBlank() && location.isNotBlank() && (areaText.toDoubleOrNull() ?: 0.0) > 0.0,
            )
        },
        dismissButton = {
            TextButton(text = stringResource(Res.string.action_cancel), onClick = onDismiss)
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            AppTextField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(Res.string.farm_name_label),
                required = true,
            )
            AppTextField(
                value = location,
                onValueChange = { location = it },
                label = stringResource(Res.string.farm_location_label),
                required = true,
            )
            AppNumberField(
                value = areaText,
                onValueChange = { areaText = it },
                label = stringResource(Res.string.farm_area_label),
                required = true,
            )
            AppDropdown(
                label = stringResource(Res.string.farm_area_label),
                options = AreaUnit.entries,
                selectedOption = areaUnit,
                optionLabel = { unitLabels[it].orEmpty() },
                onSelect = { areaUnit = it },
            )
            AppTextArea(
                value = notes,
                onValueChange = { notes = it },
                label = stringResource(Res.string.farm_notes_label),
            )
        }
    }
}

@Composable
private fun PlotEditorDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, area: Double, unit: AreaUnit, soil: String, notes: String) -> Unit,
) {
    val spacing = AppTheme.spacing
    var name by remember { mutableStateOf("") }
    var areaText by remember { mutableStateOf("") }
    var areaUnit by remember { mutableStateOf(AreaUnit.ACRE) }
    var soilType by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    val unitLabels = AreaUnit.entries.associateWith { it.localizedLabel() }

    CustomDialog(
        title = stringResource(Res.string.farm_add_plot_cta),
        onDismiss = onDismiss,
        confirmButton = {
            PrimaryButton(
                text = stringResource(Res.string.plot_save_cta),
                onClick = { onSave(name, areaText.toDoubleOrNull() ?: 0.0, areaUnit, soilType, notes) },
                enabled = !isSubmitting && name.isNotBlank() && (areaText.toDoubleOrNull() ?: 0.0) > 0.0,
            )
        },
        dismissButton = {
            TextButton(text = stringResource(Res.string.action_cancel), onClick = onDismiss)
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            AppTextField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(Res.string.plot_name_label),
                required = true,
            )
            AppNumberField(
                value = areaText,
                onValueChange = { areaText = it },
                label = stringResource(Res.string.farm_area_label),
                required = true,
            )
            AppDropdown(
                label = stringResource(Res.string.farm_area_label),
                options = AreaUnit.entries,
                selectedOption = areaUnit,
                optionLabel = { unitLabels[it].orEmpty() },
                onSelect = { areaUnit = it },
            )
            AppTextField(
                value = soilType,
                onValueChange = { soilType = it },
                label = stringResource(Res.string.plot_soil_label),
            )
            AppTextArea(
                value = notes,
                onValueChange = { notes = it },
                label = stringResource(Res.string.farm_notes_label),
            )
        }
    }
}
