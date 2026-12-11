package com.suyogshejal.shetmitra.features.farm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.buttons.AppFloatingActionButton
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.components.cards.ListItemCard
import com.suyogshejal.shetmitra.core.design.components.cards.SectionContainer
import com.suyogshejal.shetmitra.core.design.components.cards.StatisticCard
import com.suyogshejal.shetmitra.core.design.components.dialogs.CustomDialog
import com.suyogshejal.shetmitra.core.design.components.feedback.EmptyState
import com.suyogshejal.shetmitra.core.design.components.feedback.ErrorMessage
import com.suyogshejal.shetmitra.core.design.components.inputs.AppDropdown
import com.suyogshejal.shetmitra.core.design.components.inputs.AppNumberField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextArea
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextField
import com.suyogshejal.shetmitra.core.design.components.navigation.AppTopBar
import com.suyogshejal.shetmitra.core.design.components.navigation.TabBar
import com.suyogshejal.shetmitra.core.design.components.selection.FilterChip
import com.suyogshejal.shetmitra.core.design.components.common.StatusBadge
import com.suyogshejal.shetmitra.core.design.components.common.StatusTone
import com.suyogshejal.shetmitra.core.design.components.sheets.AppModalBottomSheet
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.layout.AdaptiveGrid
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.features.farm.domain.CropCatalog
import com.suyogshejal.shetmitra.features.farm.domain.CropLifecyclePolicy
import com.suyogshejal.shetmitra.features.farm.domain.CropType
import com.suyogshejal.shetmitra.features.farm.domain.CycleStatus
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecord
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecordType
import com.suyogshejal.shetmitra.features.farm.domain.LifecycleStrategy
import com.suyogshejal.shetmitra.features.farm.domain.SeasonComparisonEngine
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.LocaleFormatter
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_cancel
import shetmitra.shared.generated.resources.compare_metric_expense
import shetmitra.shared.generated.resources.compare_metric_profit
import shetmitra.shared.generated.resources.compare_metric_revenue
import shetmitra.shared.generated.resources.compare_metric_yield
import shetmitra.shared.generated.resources.compare_missing_data
import shetmitra.shared.generated.resources.crop_type_label
import shetmitra.shared.generated.resources.cycle_active_label
import shetmitra.shared.generated.resources.cycle_bahar_label
import shetmitra.shared.generated.resources.cycle_complete_cta
import shetmitra.shared.generated.resources.cycle_ratoon_label
import shetmitra.shared.generated.resources.cycle_season_label
import shetmitra.shared.generated.resources.cycle_start_next_bahar
import shetmitra.shared.generated.resources.cycle_start_next_ratoon
import shetmitra.shared.generated.resources.cycle_start_next_season
import shetmitra.shared.generated.resources.farm_notes_label
import shetmitra.shared.generated.resources.rec_amount_label
import shetmitra.shared.generated.resources.rec_harvest_kg_label
import shetmitra.shared.generated.resources.rec_labour_count_label
import shetmitra.shared.generated.resources.rec_qty_label
import shetmitra.shared.generated.resources.rec_save_cta
import shetmitra.shared.generated.resources.rec_title_label
import shetmitra.shared.generated.resources.rec_unit_label
import shetmitra.shared.generated.resources.rec_unit_price_label
import shetmitra.shared.generated.resources.workspace_compare_seasons
import shetmitra.shared.generated.resources.workspace_empty_records_desc
import shetmitra.shared.generated.resources.workspace_empty_records_title
import shetmitra.shared.generated.resources.workspace_quick_add
import shetmitra.shared.generated.resources.workspace_tab_activities
import shetmitra.shared.generated.resources.workspace_tab_expenses
import shetmitra.shared.generated.resources.workspace_tab_harvest
import shetmitra.shared.generated.resources.workspace_tab_journal
import shetmitra.shared.generated.resources.workspace_tab_overview

@Composable
fun CropWorkspaceScreen(
    uiState: FarmUiState,
    language: AppLanguage,
    onEvent: (FarmUiEvent) -> Unit,
    onOpenComparison: () -> Unit,
    onBack: () -> Unit,
) {
    val est = uiState.selectedEstablishment
    val activeCycle = uiState.selectedCycle
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing

    var selectedTab by remember { mutableIntStateOf(0) }
    var showQuickAddSheet by remember { mutableStateOf(false) }
    var quickAddInitialType by remember { mutableStateOf(FarmRecordType.EXPENSE) }
    var showNextCycleDialog by remember { mutableStateOf(false) }

    val tabs = listOf(
        stringResource(Res.string.workspace_tab_overview),
        stringResource(Res.string.workspace_tab_activities),
        stringResource(Res.string.workspace_tab_expenses),
        stringResource(Res.string.workspace_tab_journal),
        stringResource(Res.string.workspace_tab_harvest),
    )

    Scaffold(
        modifier = Modifier.fillMaxSize().background(colors.background).safeContentPadding(),
        containerColor = colors.background,
        topBar = {
            AppTopBar(
                title = est?.let {
                    val cropTitle = it.resolvedDisplayName()
                    if (it.variety.isBlank()) cropTitle else "$cropTitle — ${it.variety}"
                } ?: "",
                onNavigateBack = onBack,
            )
        },
        floatingActionButton = {
            if (activeCycle != null) {
                AppFloatingActionButton(
                    onClick = {
                        quickAddInitialType = FarmRecordType.EXPENSE
                        showQuickAddSheet = true
                    },
                    contentDescription = stringResource(Res.string.workspace_quick_add),
                    icon = { AppGlyph(kind = AppGlyphKind.ADD) },
                )
            }
        },
    ) { padding ->
        CenteredMaxWidthContainer(
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
            ) {
                if (est != null) {
                    Column(
                        modifier = Modifier.padding(horizontal = spacing.lg, vertical = spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        uiState.error?.let { ErrorMessage(message = it.localizedText()) }

                        Surface(
                            shape = AppTheme.shapes.card,
                            color = colors.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(spacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(spacing.md),
                            ) {
                                CropArtwork(
                                    kind = CropCatalog.visualKindFor(est.cropCatalogId, est.cropType),
                                    imageRes = CropCatalog.imageResFor(est.cropCatalogId, est.cropType),
                                    contentDescription = est.resolvedDisplayName(),
                                    modifier = Modifier.size(48.dp),
                                    shape = AppTheme.shapes.smallControl,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = est.resolvedDisplayName(),
                                        style = AppTheme.typography.title,
                                        color = colors.onSurface,
                                    )
                                    val areaStr = "${LocaleFormatter.formatDecimal(est.cultivationArea, 2, language)} ${est.areaUnit.localizedLabel()}"
                                    val sub = if (est.variety.isBlank()) areaStr else "${est.variety} • $areaStr"
                                    Text(
                                        text = sub,
                                        style = AppTheme.typography.caption,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                                StatusBadge(text = est.status.name, tone = StatusTone.SUCCESS)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        ) {
                            uiState.cycles.forEach { cycle ->
                                FilterChip(
                                    label = cycle.title,
                                    selected = cycle.id == uiState.selectedCycleId,
                                    onClick = { onEvent(FarmUiEvent.SelectCycle(cycle.id)) },
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        ) {
                            if (activeCycle != null) {
                                StatusBadge(
                                    text = "${stringResource(Res.string.cycle_active_label)}: ${activeCycle.status.localizedLabel()}",
                                    tone = if (activeCycle.status == CycleStatus.ACTIVE) StatusTone.SUCCESS else StatusTone.INFO,
                                )
                                if (activeCycle.status == CycleStatus.ACTIVE) {
                                    OutlinedButton(
                                        text = stringResource(Res.string.cycle_complete_cta),
                                        onClick = { onEvent(FarmUiEvent.CompleteCycle(activeCycle.id)) },
                                    )
                                }
                            }

                            val nextActionLabel = when (est.lifecycleStrategy) {
                                LifecycleStrategy.BAHAR_CONTINUOUS -> stringResource(Res.string.cycle_start_next_bahar)
                                LifecycleStrategy.PLANT_AND_RATOON -> stringResource(Res.string.cycle_start_next_ratoon)
                                LifecycleStrategy.SINGLE_SEASON -> stringResource(Res.string.cycle_start_next_season)
                            }
                            if (est.cropType != CropType.OTHER || activeCycle?.status == CycleStatus.COMPLETED) {
                                OutlinedButton(
                                    text = nextActionLabel,
                                    onClick = { showNextCycleDialog = true },
                                )
                            }
                            if (uiState.cycles.size >= 2) {
                                PrimaryButton(
                                    text = stringResource(Res.string.workspace_compare_seasons),
                                    onClick = {
                                        onEvent(FarmUiEvent.RunComparison)
                                        onOpenComparison()
                                    },
                                )
                            }
                        }
                    }

                    TabBar(
                        tabs = tabs,
                        selectedIndex = selectedTab,
                        onSelect = { selectedTab = it },
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(spacing.md),
                    ) {
                        when (selectedTab) {
                            0 -> OverviewTabContent(
                                records = uiState.records,
                                cultivationAcres = est.areaUnit.toAcres(est.cultivationArea),
                                activeCycle = activeCycle,
                                language = language,
                                onQuickAdd = { type ->
                                    quickAddInitialType = type
                                    showQuickAddSheet = true
                                },
                            )
                            1 -> FilteredRecordsList(
                                records = uiState.records.filter {
                                    it.recordType in setOf(
                                        FarmRecordType.ACTIVITY,
                                        FarmRecordType.FERTILIZER,
                                        FarmRecordType.SPRAY,
                                        FarmRecordType.IRRIGATION,
                                        FarmRecordType.LABOUR,
                                    )
                                },
                                language = language,
                                onQuickAdd = {
                                    quickAddInitialType = FarmRecordType.ACTIVITY
                                    showQuickAddSheet = true
                                },
                            )
                            2 -> FilteredRecordsList(
                                records = uiState.records.filter {
                                    it.amount != null || it.recordType == FarmRecordType.EXPENSE
                                },
                                language = language,
                                onQuickAdd = {
                                    quickAddInitialType = FarmRecordType.EXPENSE
                                    showQuickAddSheet = true
                                },
                            )
                            3 -> FilteredRecordsList(
                                records = uiState.records.filter {
                                    it.recordType in setOf(FarmRecordType.JOURNAL_NOTE, FarmRecordType.PEST_OBSERVATION)
                                },
                                language = language,
                                onQuickAdd = {
                                    quickAddInitialType = FarmRecordType.JOURNAL_NOTE
                                    showQuickAddSheet = true
                                },
                            )
                            4 -> FilteredRecordsList(
                                records = uiState.records.filter { it.recordType == FarmRecordType.HARVEST },
                                language = language,
                                onQuickAdd = {
                                    quickAddInitialType = FarmRecordType.HARVEST
                                    showQuickAddSheet = true
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showQuickAddSheet) {
        QuickAddRecordSheet(
            initialType = quickAddInitialType,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showQuickAddSheet = false },
            onSave = { event ->
                onEvent(event)
                showQuickAddSheet = false
            },
        )
    }

    if (showNextCycleDialog && est != null) {
        val nextSpec = CropLifecyclePolicy.nextCycleSpec(est.lifecycleStrategy, uiState.cycles)
        val defaultNextTitle = when (est.lifecycleStrategy) {
            LifecycleStrategy.BAHAR_CONTINUOUS -> stringResource(Res.string.cycle_bahar_label, nextSpec.second)
            LifecycleStrategy.PLANT_AND_RATOON -> stringResource(Res.string.cycle_ratoon_label, nextSpec.second)
            LifecycleStrategy.SINGLE_SEASON -> stringResource(Res.string.cycle_season_label, nextSpec.second)
        }
        var nextTitle by remember(defaultNextTitle) { mutableStateOf(defaultNextTitle) }
        CustomDialog(
            title = stringResource(
                when (est.lifecycleStrategy) {
                    LifecycleStrategy.BAHAR_CONTINUOUS -> Res.string.cycle_start_next_bahar
                    LifecycleStrategy.PLANT_AND_RATOON -> Res.string.cycle_start_next_ratoon
                    LifecycleStrategy.SINGLE_SEASON -> Res.string.cycle_start_next_season
                },
            ),
            onDismiss = { showNextCycleDialog = false },
            confirmButton = {
                PrimaryButton(
                    text = stringResource(Res.string.rec_save_cta),
                    onClick = {
                        onEvent(FarmUiEvent.StartNextCycle(nextTitle))
                        showNextCycleDialog = false
                    },
                    enabled = !uiState.isSubmitting && nextTitle.isNotBlank(),
                )
            },
            dismissButton = {
                TextButton(text = stringResource(Res.string.action_cancel), onClick = { showNextCycleDialog = false })
            },
        ) {
            AppTextField(
                value = nextTitle,
                onValueChange = { nextTitle = it },
                label = stringResource(Res.string.rec_title_label),
                required = true,
            )
        }
    }
}

@Composable
private fun OverviewTabContent(
    records: List<FarmRecord>,
    cultivationAcres: Double,
    activeCycle: com.suyogshejal.shetmitra.features.farm.domain.ProductionCycle?,
    language: AppLanguage,
    onQuickAdd: (FarmRecordType) -> Unit,
) {
    val spacing = AppTheme.spacing
    val missingText = stringResource(Res.string.compare_missing_data)

    if (activeCycle != null) {
        val metrics = SeasonComparisonEngine.computeSeasonMetrics(activeCycle, cultivationAcres, records)
        AdaptiveGrid(
            items = listOf(0, 1, 2, 3),
            compactColumns = 2,
            mediumColumns = 2,
            expandedColumns = 4,
        ) { index ->
            when (index) {
                0 -> StatisticCard(
                    label = stringResource(Res.string.compare_metric_expense),
                    value = metrics.totalExpense?.let { LocaleFormatter.formatCurrency(it, "INR", language) } ?: missingText,
                )
                1 -> StatisticCard(
                    label = stringResource(Res.string.compare_metric_yield),
                    value = metrics.totalHarvestKg?.let { LocaleFormatter.formatDecimal(it, 1, language) } ?: missingText,
                )
                2 -> StatisticCard(
                    label = stringResource(Res.string.compare_metric_revenue),
                    value = metrics.totalRevenue?.let { LocaleFormatter.formatCurrency(it, "INR", language) } ?: missingText,
                )
                else -> StatisticCard(
                    label = stringResource(Res.string.compare_metric_profit),
                    value = metrics.netProfitOrLoss?.let { LocaleFormatter.formatCurrency(it, "INR", language) } ?: missingText,
                )
            }
        }
    }

    SectionContainer(title = stringResource(Res.string.workspace_quick_add)) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            listOf(
                FarmRecordType.EXPENSE,
                FarmRecordType.FERTILIZER,
                FarmRecordType.SPRAY,
                FarmRecordType.IRRIGATION,
                FarmRecordType.LABOUR,
                FarmRecordType.HARVEST,
                FarmRecordType.PEST_OBSERVATION,
            ).forEach { type ->
                OutlinedButton(
                    text = type.localizedLabel(),
                    onClick = { onQuickAdd(type) },
                )
            }
        }
    }

    FilteredRecordsList(
        records = records,
        language = language,
        onQuickAdd = { onQuickAdd(FarmRecordType.EXPENSE) },
    )
}

@Composable
private fun FilteredRecordsList(
    records: List<FarmRecord>,
    language: AppLanguage,
    onQuickAdd: () -> Unit,
) {
    if (records.isEmpty()) {
        EmptyState(
            title = stringResource(Res.string.workspace_empty_records_title),
            description = stringResource(Res.string.workspace_empty_records_desc),
            primaryActionLabel = stringResource(Res.string.workspace_quick_add),
            onPrimaryAction = onQuickAdd,
        )
    } else {
        records.forEach { rec ->
            val details = buildList {
                add(rec.recordType.localizedLabel())
                rec.amount?.let { add(LocaleFormatter.formatCurrency(it, "INR", language)) }
                rec.harvestKg?.let { add("${LocaleFormatter.formatDecimal(it, 1, language)} kg") }
                rec.quantity?.let { qty ->
                    val unitPart = rec.unit?.let { " $it" }.orEmpty()
                    add("${LocaleFormatter.formatDecimal(qty, 1, language)}$unitPart")
                }
            }.joinToString(" • ")
            ListItemCard(
                title = rec.title,
                subtitle = details,
            )
        }
    }
}

@Composable
private fun QuickAddRecordSheet(
    initialType: FarmRecordType,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (FarmUiEvent.AddRecord) -> Unit,
) {
    val spacing = AppTheme.spacing
    var recordType by remember(initialType) { mutableStateOf(initialType) }
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("") }
    var unitText by remember { mutableStateOf("") }
    var harvestKgText by remember { mutableStateOf("") }
    var unitPriceText by remember { mutableStateOf("") }
    var labourCountText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    val recordTypeLabels = FarmRecordType.entries.associateWith { it.localizedLabel() }

    AppModalBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.workspace_quick_add),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            AppDropdown(
                label = stringResource(Res.string.crop_type_label),
                options = FarmRecordType.entries,
                selectedOption = recordType,
                optionLabel = { recordTypeLabels[it].orEmpty() },
                onSelect = { recordType = it },
            )
            AppTextField(
                value = title,
                onValueChange = { title = it },
                label = stringResource(Res.string.rec_title_label),
                required = true,
            )

            if (recordType in setOf(
                    FarmRecordType.EXPENSE,
                    FarmRecordType.FERTILIZER,
                    FarmRecordType.SPRAY,
                    FarmRecordType.IRRIGATION,
                    FarmRecordType.LABOUR,
                    FarmRecordType.HARVEST,
                )
            ) {
                AppNumberField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = stringResource(Res.string.rec_amount_label),
                )
            }

            if (recordType in setOf(FarmRecordType.FERTILIZER, FarmRecordType.SPRAY, FarmRecordType.IRRIGATION)) {
                AppNumberField(
                    value = quantityText,
                    onValueChange = { quantityText = it },
                    label = stringResource(Res.string.rec_qty_label),
                )
                AppTextField(
                    value = unitText,
                    onValueChange = { unitText = it },
                    label = stringResource(Res.string.rec_unit_label),
                )
            }

            if (recordType == FarmRecordType.LABOUR) {
                AppNumberField(
                    value = labourCountText,
                    onValueChange = { labourCountText = it },
                    label = stringResource(Res.string.rec_labour_count_label),
                    allowDecimal = false,
                )
            }

            if (recordType == FarmRecordType.HARVEST) {
                AppNumberField(
                    value = harvestKgText,
                    onValueChange = { harvestKgText = it },
                    label = stringResource(Res.string.rec_harvest_kg_label),
                )
                AppNumberField(
                    value = unitPriceText,
                    onValueChange = { unitPriceText = it },
                    label = stringResource(Res.string.rec_unit_price_label),
                )
            }

            AppTextArea(
                value = notes,
                onValueChange = { notes = it },
                label = stringResource(Res.string.farm_notes_label),
            )

            PrimaryButton(
                text = stringResource(Res.string.rec_save_cta),
                onClick = {
                    onSave(
                        FarmUiEvent.AddRecord(
                            recordType = recordType,
                            title = title,
                            notes = notes,
                            amount = amountText.toDoubleOrNull(),
                            quantity = quantityText.toDoubleOrNull(),
                            unit = unitText.ifBlank { null },
                            harvestKg = harvestKgText.toDoubleOrNull(),
                            unitPrice = unitPriceText.toDoubleOrNull(),
                            labourCount = labourCountText.toIntOrNull(),
                            wageAmount = if (recordType == FarmRecordType.LABOUR) amountText.toDoubleOrNull() else null,
                        ),
                    )
                },
                enabled = !isSubmitting && title.isNotBlank(),
                fullWidth = true,
            )
        }
    }
}
