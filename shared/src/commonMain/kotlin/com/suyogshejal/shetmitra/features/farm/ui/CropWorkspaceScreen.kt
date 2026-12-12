package com.suyogshejal.shetmitra.features.farm.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.buttons.AppFloatingActionButton
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.components.cards.ListItemCard
import com.suyogshejal.shetmitra.core.design.components.cards.OutlinedCard
import com.suyogshejal.shetmitra.core.design.components.cards.SectionContainer
import com.suyogshejal.shetmitra.core.design.components.cards.StatisticCard
import com.suyogshejal.shetmitra.core.design.components.common.StatusBadge
import com.suyogshejal.shetmitra.core.design.components.common.StatusTone
import com.suyogshejal.shetmitra.core.design.components.dialogs.CustomDialog
import com.suyogshejal.shetmitra.core.design.components.dialogs.DestructiveConfirmationDialog
import com.suyogshejal.shetmitra.core.design.components.dialogs.InformationDialog
import com.suyogshejal.shetmitra.core.design.components.feedback.EmptyState
import com.suyogshejal.shetmitra.core.design.components.feedback.ErrorMessage
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.components.inputs.AppNumberField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextArea
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextField
import com.suyogshejal.shetmitra.core.design.components.navigation.AppTopBar
import com.suyogshejal.shetmitra.core.design.components.navigation.TabBar
import com.suyogshejal.shetmitra.core.design.components.selection.FilterChip
import com.suyogshejal.shetmitra.core.design.components.sheets.AppModalBottomSheet
import com.suyogshejal.shetmitra.core.design.layout.AdaptiveGrid
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.features.farm.domain.CropCatalog
import com.suyogshejal.shetmitra.features.farm.domain.CropLifecyclePolicy
import com.suyogshejal.shetmitra.features.farm.domain.CropObservation
import com.suyogshejal.shetmitra.features.farm.domain.CropProgressPhoto
import com.suyogshejal.shetmitra.features.farm.domain.CropType
import com.suyogshejal.shetmitra.features.farm.domain.CycleStatus
import com.suyogshejal.shetmitra.features.farm.domain.ExpenseSession
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecord
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecordType
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerQuantityCalculator
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerQuantityUnit
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerSession
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationSession
import com.suyogshejal.shetmitra.features.farm.domain.LifecycleStrategy
import com.suyogshejal.shetmitra.features.farm.domain.SeasonComparisonEngine
import com.suyogshejal.shetmitra.features.farm.domain.SpraySession
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.LocaleFormatter
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_cancel
import shetmitra.shared.generated.resources.action_delete
import shetmitra.shared.generated.resources.action_ok
import shetmitra.shared.generated.resources.compare_metric_expense
import shetmitra.shared.generated.resources.compare_missing_data
import shetmitra.shared.generated.resources.cycle_active_label
import shetmitra.shared.generated.resources.cycle_bahar_label
import shetmitra.shared.generated.resources.cycle_complete_cta
import shetmitra.shared.generated.resources.cycle_ratoon_label
import shetmitra.shared.generated.resources.cycle_season_label
import shetmitra.shared.generated.resources.cycle_start_next_bahar
import shetmitra.shared.generated.resources.cycle_start_next_ratoon
import shetmitra.shared.generated.resources.cycle_start_next_season
import shetmitra.shared.generated.resources.delete_session_desc
import shetmitra.shared.generated.resources.delete_session_title
import shetmitra.shared.generated.resources.expense_linked_badge
import shetmitra.shared.generated.resources.expense_total_cycle
import shetmitra.shared.generated.resources.farm_notes_label
import shetmitra.shared.generated.resources.fert_view_details
import shetmitra.shared.generated.resources.obs_add_title
import shetmitra.shared.generated.resources.photo_add_title
import shetmitra.shared.generated.resources.photo_filter_all
import shetmitra.shared.generated.resources.rec_amount_label
import shetmitra.shared.generated.resources.rec_save_cta
import shetmitra.shared.generated.resources.rec_title_label
import shetmitra.shared.generated.resources.rec_type_expense
import shetmitra.shared.generated.resources.rec_type_fertilizer
import shetmitra.shared.generated.resources.rec_type_irrigation
import shetmitra.shared.generated.resources.rec_type_spray
import shetmitra.shared.generated.resources.wizard_edit
import shetmitra.shared.generated.resources.workspace_activities_count
import shetmitra.shared.generated.resources.workspace_compare_seasons
import shetmitra.shared.generated.resources.workspace_empty_records_desc
import shetmitra.shared.generated.resources.workspace_empty_records_title
import shetmitra.shared.generated.resources.workspace_irrigation_soon
import shetmitra.shared.generated.resources.workspace_latest_photo
import shetmitra.shared.generated.resources.workspace_photos_count
import shetmitra.shared.generated.resources.workspace_planted_on
import shetmitra.shared.generated.resources.workspace_quick_add
import shetmitra.shared.generated.resources.workspace_recent_activities
import shetmitra.shared.generated.resources.workspace_tab_activities
import shetmitra.shared.generated.resources.workspace_tab_expenses
import shetmitra.shared.generated.resources.workspace_tab_overview
import shetmitra.shared.generated.resources.workspace_tab_progress
import shetmitra.shared.generated.resources.workspace_tab_seasons

@Composable
fun CropWorkspaceScreen(
    uiState: FarmUiState,
    language: AppLanguage,
    onEvent: (FarmUiEvent) -> Unit,
    onOpenFertilizerPreview: (FertilizerSession) -> Unit,
    onOpenFertilizerEntry: (FertilizerSession?) -> Unit,
    onOpenSprayPreview: (SpraySession) -> Unit,
    onOpenSprayEntry: (SpraySession?) -> Unit,
    onOpenIrrigationPreview: (IrrigationSession) -> Unit,
    onOpenIrrigationEntry: (IrrigationSession?) -> Unit,
    onOpenExpensePreview: (ExpenseSession) -> Unit,
    onOpenExpenseEntry: (ExpenseSession?) -> Unit,
    onOpenComparison: () -> Unit,
    onBack: () -> Unit,
) {
    val est = uiState.selectedEstablishment
    val activeCycle = uiState.selectedCycle
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing

    var selectedTab by remember { mutableIntStateOf(0) }
    var showQuickAddMenu by remember { mutableStateOf(false) }
    var showAddPhotoSheet by remember { mutableStateOf(false) }
    var editingObservation by remember { mutableStateOf<CropObservation?>(null) }
    var showObservationSheet by remember { mutableStateOf(false) }
    var showNextCycleDialog by remember { mutableStateOf(false) }

    val tabs = listOf(
        stringResource(Res.string.workspace_tab_overview),
        stringResource(Res.string.workspace_tab_progress),
        stringResource(Res.string.workspace_tab_activities),
        stringResource(Res.string.workspace_tab_expenses),
        stringResource(Res.string.workspace_tab_seasons),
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
                    onClick = { showQuickAddMenu = true },
                    contentDescription = stringResource(Res.string.workspace_quick_add),
                    icon = { AppGlyph(kind = AppGlyphKind.ADD) },
                )
            }
        },
    ) { padding ->
        CenteredMaxWidthContainer(
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (est != null) {
                    uiState.error?.let {
                        ErrorMessage(
                            message = it.localizedText(),
                            modifier = Modifier.padding(horizontal = spacing.lg, vertical = spacing.xs),
                        )
                    }

                    TabBar(
                        tabs = tabs,
                        selectedIndex = selectedTab,
                        onSelect = { selectedTab = it },
                    )

                    AnimatedContent(
                        targetState = selectedTab,
                        label = "workspaceTab",
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    ) { tab ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(spacing.lg),
                            verticalArrangement = Arrangement.spacedBy(spacing.md),
                        ) {
                            when (tab) {
                                0 -> WorkspaceOverviewTab(
                                    uiState = uiState,
                                    language = language,
                                    onQuickAction = { action ->
                                        when (action) {
                                            QuickAddAction.PROGRESS_PHOTO -> showAddPhotoSheet = true
                                            QuickAddAction.FERTILIZER -> onOpenFertilizerEntry(null)
                                            QuickAddAction.SPRAY -> onOpenSprayEntry(null)
                                            QuickAddAction.OBSERVATION -> {
                                                editingObservation = null
                                                showObservationSheet = true
                                            }
                                            QuickAddAction.IRRIGATION -> onOpenIrrigationEntry(null)
                                            QuickAddAction.OTHER_EXPENSE -> onOpenExpenseEntry(null)
                                        }
                                    },
                                    onOpenProgressTab = { selectedTab = 1 },
                                    onOpenSeasonsTab = { selectedTab = 4 },
                                    onOpenFertilizerPreview = onOpenFertilizerPreview,
                                    onOpenSprayPreview = onOpenSprayPreview,
                                    onOpenIrrigationPreview = onOpenIrrigationPreview,
                                )
                                1 -> ProgressTabContent(
                                    establishment = est,
                                    photos = uiState.progressPhotos,
                                    language = language,
                                    onEvent = onEvent,
                                    onRequestAddPhoto = { showAddPhotoSheet = true },
                                )
                                2 -> WorkspaceActivitiesTab(
                                    uiState = uiState,
                                    language = language,
                                    onPreviewFertilizer = onOpenFertilizerPreview,
                                    onEditFertilizer = { onOpenFertilizerEntry(it) },
                                    onPreviewSpray = onOpenSprayPreview,
                                    onEditSpray = { onOpenSprayEntry(it) },
                                    onPreviewIrrigation = onOpenIrrigationPreview,
                                    onEditIrrigation = { onOpenIrrigationEntry(it) },
                                    onEditObservation = {
                                        editingObservation = it
                                        showObservationSheet = true
                                    },
                                    onEvent = onEvent,
                                    onQuickAdd = { showQuickAddMenu = true },
                                )
                                3 -> WorkspaceExpensesTab(
                                    records = uiState.records,
                                    fertilizerSessions = uiState.fertilizerSessions,
                                    spraySessions = uiState.spraySessions,
                                    irrigationSessions = uiState.irrigationSessions,
                                    expenseSessions = uiState.expenseSessions,
                                    currencyCode = uiState.currencyCode,
                                    language = language,
                                    onOpenFertilizerPreview = onOpenFertilizerPreview,
                                    onOpenSprayPreview = onOpenSprayPreview,
                                    onOpenIrrigationPreview = onOpenIrrigationPreview,
                                    onOpenExpensePreview = onOpenExpensePreview,
                                    onEditExpense = { onOpenExpenseEntry(it) },
                                    onDeleteExpense = { sessionId -> onEvent(FarmUiEvent.DeleteExpenseSession(sessionId)) },
                                    onQuickAdd = { showQuickAddMenu = true },
                                )
                                4 -> WorkspaceSeasonsTab(
                                    uiState = uiState,
                                    onEvent = onEvent,
                                    onStartNextCycle = { showNextCycleDialog = true },
                                    onOpenComparison = {
                                        onEvent(FarmUiEvent.RunComparison)
                                        onOpenComparison()
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuickAddMenu) {
        QuickAddMenuSheet(
            onDismiss = { showQuickAddMenu = false },
            onSelect = { action ->
                showQuickAddMenu = false
                when (action) {
                    QuickAddAction.PROGRESS_PHOTO -> showAddPhotoSheet = true
                    QuickAddAction.FERTILIZER -> onOpenFertilizerEntry(null)
                    QuickAddAction.SPRAY -> onOpenSprayEntry(null)
                    QuickAddAction.OBSERVATION -> {
                        editingObservation = null
                        showObservationSheet = true
                    }
                    QuickAddAction.IRRIGATION -> onOpenIrrigationEntry(null)
                    QuickAddAction.OTHER_EXPENSE -> onOpenExpenseEntry(null)
                }
            },
        )
    }

    if (showAddPhotoSheet && est != null) {
        AddProgressPhotoSheet(
            cropType = est.cropType,
            language = language,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showAddPhotoSheet = false },
            onSave = { paths, dateMillis, stage, cat, notes ->
                paths.forEach { path ->
                    onEvent(
                        FarmUiEvent.SaveProgressPhoto(
                            localFilePath = path,
                            photoDateEpochMs = dateMillis,
                            cropStage = stage,
                            category = cat,
                            notes = notes,
                        ),
                    )
                }
                showAddPhotoSheet = false
            },
        )
    }

    if (showObservationSheet) {
        ObservationFormSheet(
            initial = editingObservation,
            language = language,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showObservationSheet = false },
            onSave = { event ->
                onEvent(event)
                showObservationSheet = false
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
private fun WorkspaceOverviewTab(
    uiState: FarmUiState,
    language: AppLanguage,
    onQuickAction: (QuickAddAction) -> Unit,
    onOpenProgressTab: () -> Unit,
    onOpenSeasonsTab: () -> Unit,
    onOpenFertilizerPreview: (FertilizerSession) -> Unit,
    onOpenSprayPreview: (SpraySession) -> Unit,
    onOpenIrrigationPreview: (IrrigationSession) -> Unit,
) {
    val est = uiState.selectedEstablishment ?: return
    val activeCycle = uiState.selectedCycle
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val plotName = uiState.plots.firstOrNull { it.id == est.plotId }?.name.orEmpty()

    // Crop Identity Hero Card
    Surface(
        shape = AppTheme.shapes.card,
        color = colors.primaryContainer.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            CropArtwork(
                kind = CropCatalog.visualKindFor(est.cropCatalogId, est.cropType),
                imageRes = CropCatalog.imageResFor(est.cropCatalogId, est.cropType),
                contentDescription = est.resolvedDisplayName(),
                modifier = Modifier.size(64.dp),
                shape = AppTheme.shapes.card,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(text = est.resolvedDisplayName(), style = AppTheme.typography.headline, color = colors.onSurface)
                val areaStr = "${LocaleFormatter.formatDecimal(est.cultivationArea, 2, language)} ${est.areaUnit.localizedLabel()}"
                val line = listOfNotNull(
                    est.variety.takeIf { it.isNotBlank() },
                    plotName.takeIf { it.isNotBlank() },
                    areaStr,
                ).joinToString(" • ")
                Text(text = line, style = AppTheme.typography.body, color = colors.onSurfaceVariant)
                Text(
                    text = stringResource(
                        Res.string.workspace_planted_on,
                        formatEpochMillisDate(est.plantedAtEpochMs, language),
                    ),
                    style = AppTheme.typography.caption,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }

    if (activeCycle != null) {
        Surface(
            shape = AppTheme.shapes.card,
            color = colors.surface,
            border = BorderStroke(1.dp, colors.outlineVariant),
            modifier = Modifier.fillMaxWidth().clip(AppTheme.shapes.card).clickable(onClick = onOpenSeasonsTab),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(spacing.md),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(text = stringResource(Res.string.cycle_active_label), style = AppTheme.typography.caption, color = colors.onSurfaceVariant)
                    Text(text = activeCycle.title, style = AppTheme.typography.title, color = colors.onSurface)
                }
                StatusBadge(
                    text = activeCycle.status.localizedLabel(),
                    tone = if (activeCycle.status == CycleStatus.ACTIVE) StatusTone.SUCCESS else StatusTone.INFO,
                )
            }
        }
    }

    val totalExpense = uiState.records.mapNotNull { it.amount }.takeIf { it.isNotEmpty() }?.sum()
    val missing = stringResource(Res.string.compare_missing_data)
    val activitiesCount = uiState.fertilizerSessions.size +
        uiState.spraySessions.size +
        uiState.irrigationSessions.size +
        uiState.records.count { it.sourceSessionId == null }

    AdaptiveGrid(
        items = listOf(0, 1, 2),
        compactColumns = 3,
        mediumColumns = 3,
        expandedColumns = 3,
    ) { idx ->
        when (idx) {
            0 -> StatisticCard(
                label = stringResource(Res.string.compare_metric_expense),
                value = totalExpense?.let { LocaleFormatter.formatCurrency(it, "INR", language) } ?: missing,
            )
            1 -> StatisticCard(
                label = stringResource(Res.string.workspace_photos_count),
                value = uiState.progressPhotos.size.toString(),
            )
            else -> StatisticCard(
                label = stringResource(Res.string.workspace_activities_count),
                value = activitiesCount.toString(),
            )
        }
    }

    // Contextual Quick Actions
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        OutlinedButton(text = stringResource(Res.string.photo_add_title), onClick = { onQuickAction(QuickAddAction.PROGRESS_PHOTO) })
        OutlinedButton(text = stringResource(Res.string.rec_type_fertilizer), onClick = { onQuickAction(QuickAddAction.FERTILIZER) })
        OutlinedButton(text = stringResource(Res.string.rec_type_spray), onClick = { onQuickAction(QuickAddAction.SPRAY) })
        OutlinedButton(text = stringResource(Res.string.rec_type_irrigation), onClick = { onQuickAction(QuickAddAction.IRRIGATION) })
        OutlinedButton(text = stringResource(Res.string.rec_type_expense), onClick = { onQuickAction(QuickAddAction.OTHER_EXPENSE) })
    }

    // Latest Progress Photo Preview
    val latestPhoto = uiState.progressPhotos.firstOrNull()
    if (latestPhoto != null) {
        SectionContainer(title = stringResource(Res.string.workspace_latest_photo)) {
            Surface(
                shape = AppTheme.shapes.card,
                border = BorderStroke(1.dp, colors.outlineVariant),
                modifier = Modifier.fillMaxWidth().clip(AppTheme.shapes.card).clickable(onClick = onOpenProgressTab),
            ) {
                Column {
                    LocalCropPhoto(
                        localFilePath = latestPhoto.localFilePath,
                        contentDescription = latestPhoto.cropStage.localizedLabel(),
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(spacing.sm),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusBadge(text = latestPhoto.cropStage.localizedLabel(), tone = StatusTone.SUCCESS)
                        Text(
                            text = formatEpochMillisDate(latestPhoto.photoDateEpochMs, language),
                            style = AppTheme.typography.caption,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    // Recent Activities
    val recentEntries = buildList<Triple<String, String, (() -> Unit)?>> {
        uiState.fertilizerSessions.take(2).forEach { fert ->
            add(
                Triple(
                    fert.products.joinToString(", ") { p -> p.productName },
                    formatEpochMillisDate(fert.appliedAtEpochMs, language),
                ) { onOpenFertilizerPreview(fert) },
            )
        }
        uiState.spraySessions.take(2).forEach { spray ->
            add(
                Triple(
                    spray.products.joinToString(", ") { p -> p.productName },
                    formatEpochMillisDate(spray.appliedAtEpochMs, language),
                ) { onOpenSprayPreview(spray) },
            )
        }
        uiState.irrigationSessions.take(2).forEach { irr ->
            add(
                Triple(
                    "${irr.resolvedMethodLabel()} • ${irr.resolvedSourceLabel()}",
                    formatEpochMillisDate(irr.irrigatedAtEpochMs, language),
                ) { onOpenIrrigationPreview(irr) },
            )
        }
    }.take(3)

    if (recentEntries.isNotEmpty()) {
        SectionContainer(title = stringResource(Res.string.workspace_recent_activities)) {
            recentEntries.forEach { (title, dateStr, onTap) ->
                ListItemCard(title = title, subtitle = dateStr, onClick = onTap)
            }
        }
    }
}

@Composable
private fun WorkspaceActivitiesTab(
    uiState: FarmUiState,
    language: AppLanguage,
    onPreviewFertilizer: (FertilizerSession) -> Unit,
    onEditFertilizer: (FertilizerSession) -> Unit,
    onPreviewSpray: (SpraySession) -> Unit,
    onEditSpray: (SpraySession) -> Unit,
    onPreviewIrrigation: (IrrigationSession) -> Unit,
    onEditIrrigation: (IrrigationSession) -> Unit,
    onEditObservation: (CropObservation) -> Unit,
    onEvent: (FarmUiEvent) -> Unit,
    onQuickAdd: () -> Unit,
) {
    val spacing = AppTheme.spacing
    var filter by remember { mutableStateOf("ALL") }
    var deleteTarget by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        FilterChip(label = stringResource(Res.string.photo_filter_all), selected = filter == "ALL", onClick = { filter = "ALL" })
        FilterChip(label = stringResource(Res.string.rec_type_fertilizer), selected = filter == "FERT", onClick = { filter = "FERT" })
        FilterChip(label = stringResource(Res.string.rec_type_spray), selected = filter == "SPRAY", onClick = { filter = "SPRAY" })
        FilterChip(label = stringResource(Res.string.rec_type_irrigation), selected = filter == "IRRIGATION", onClick = { filter = "IRRIGATION" })
    }

    val showFert = filter == "ALL" || filter == "FERT"
    val showSpray = filter == "ALL" || filter == "SPRAY"
    val showIrrigation = filter == "ALL" || filter == "IRRIGATION"

    val hasAny = (showFert && uiState.fertilizerSessions.isNotEmpty()) ||
        (showSpray && uiState.spraySessions.isNotEmpty()) ||
        (showIrrigation && uiState.irrigationSessions.isNotEmpty()) ||
        (filter == "ALL" && uiState.records.any { it.sourceSessionId == null })

    if (!hasAny) {
        EmptyState(
            title = stringResource(Res.string.workspace_empty_records_title),
            description = stringResource(Res.string.workspace_empty_records_desc),
            primaryActionLabel = stringResource(Res.string.workspace_quick_add),
            onPrimaryAction = onQuickAdd,
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm), modifier = Modifier.animateContentSize()) {
            if (showFert) {
            if (showFert) {
                uiState.fertilizerSessions.forEach { session ->
                    FertilizerRecordCard(
                        session = session,
                        language = language,
                        onPreview = { onPreviewFertilizer(session) },
                        onEdit = { onEditFertilizer(session) },
                        onDelete = {
                            deleteTarget = session.id to { onEvent(FarmUiEvent.DeleteFertilizerSession(session.id)) }
                        },
                    )
                }
            }
            }

            if (showSpray) {
                uiState.spraySessions.forEach { session ->
                    SprayRecordCard(
                        session = session,
                        language = language,
                        onPreview = { onPreviewSpray(session) },
                        onEdit = { onEditSpray(session) },
                        onDelete = {
                            deleteTarget = session.id to { onEvent(FarmUiEvent.DeleteSpraySession(session.id)) }
                        },
                    )
                }
            }

            if (showIrrigation) {
                uiState.irrigationSessions.forEach { session ->
                    IrrigationRecordCard(
                        session = session,
                        currencyCode = uiState.currencyCode,
                        language = language,
                        onPreview = { onPreviewIrrigation(session) },
                        onEdit = { onEditIrrigation(session) },
                        onDelete = {
                            deleteTarget = session.id to { onEvent(FarmUiEvent.DeleteIrrigationSession(session.id)) }
                        },
                    )
                }
            }

            if (filter == "ALL") {
                uiState.records.filter { it.sourceSessionId == null }.forEach { rec ->
                    val amountText = rec.amount?.let { LocaleFormatter.formatCurrency(it, "INR", language) }.orEmpty()
                    ListItemCard(
                        title = rec.title,
                        subtitle = listOfNotNull(rec.recordType.localizedLabel(), amountText.takeIf { it.isNotBlank() }).joinToString(" • "),
                    )
                }
            }
        }
    }

    deleteTarget?.let { (_, onDelete) ->
        DestructiveConfirmationDialog(
            title = stringResource(Res.string.delete_session_title),
            description = stringResource(Res.string.delete_session_desc),
            onConfirm = {
                onDelete()
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
        )
    }
}

@Composable
private fun FertilizerRecordCard(
    session: FertilizerSession,
    language: AppLanguage,
    onPreview: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    var menuExpanded by remember { mutableStateOf(false) }

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPreview),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusBadge(text = stringResource(Res.string.rec_type_fertilizer), tone = StatusTone.SUCCESS)
                    Text(
                        text = formatEpochMillisDate(session.appliedAtEpochMs, language),
                        style = typography.caption,
                        color = colors.onSurfaceVariant,
                    )
                }
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(36.dp),
                    ) {
                        AppGlyph(kind = AppGlyphKind.MORE_VERT, size = 18.dp)
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = colors.surface,
                    ) {
                        DropdownMenuItem(
                            text = { Text(text = stringResource(Res.string.fert_view_details), style = typography.body, color = colors.onSurface) },
                            onClick = {
                                menuExpanded = false
                                onPreview()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(text = stringResource(Res.string.wizard_edit), style = typography.body, color = colors.onSurface) },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(text = stringResource(Res.string.action_delete), style = typography.body, color = colors.error) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                session.products.forEach { prod ->
                    val qtyText = when (prod.quantityUnit) {
                        FertilizerQuantityUnit.BAG -> {
                            val bagWeight = prod.bagWeightKg ?: FertilizerQuantityCalculator.DEFAULT_BAG_WEIGHT_KG
                            "${LocaleFormatter.formatDecimal(prod.quantity, 1, language)} ${prod.quantityUnit.localizedLabel()} × ${LocaleFormatter.formatDecimal(bagWeight, 0, language)} kg"
                        }
                        FertilizerQuantityUnit.OTHER -> {
                            "${LocaleFormatter.formatDecimal(prod.quantity, 1, language)} ${prod.customUnitLabel.ifBlank { prod.quantityUnit.localizedLabel() }}"
                        }
                        else -> "${LocaleFormatter.formatDecimal(prod.quantity, 1, language)} ${prod.quantityUnit.localizedLabel()}"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = prod.productName,
                            style = typography.title,
                            color = colors.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = qtyText,
                            style = typography.label,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }

            val allPhotos = (session.photoUris + session.products.mapNotNull { it.photoUri }).distinct()
            if (allPhotos.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    allPhotos.take(3).forEach { path ->
                        LocalCropPhoto(
                            localFilePath = path,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp).clip(AppTheme.shapes.smallControl),
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${session.applicationMethod.localizedLabel()} • ${LocaleFormatter.formatDecimal(session.appliedArea, 2, language)} ${session.areaUnit.localizedLabel()}",
                    style = typography.caption,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                session.totalExpense?.let { expense ->
                    Text(
                        text = LocaleFormatter.formatCurrency(expense, "INR", language),
                        style = typography.title,
                        color = colors.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun SprayRecordCard(
    session: SpraySession,
    language: AppLanguage,
    onPreview: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    var menuExpanded by remember { mutableStateOf(false) }

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPreview),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusBadge(text = stringResource(Res.string.rec_type_spray), tone = StatusTone.WARNING)
                    Text(
                        text = formatEpochMillisDate(session.appliedAtEpochMs, language),
                        style = typography.caption,
                        color = colors.onSurfaceVariant,
                    )
                }
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(36.dp),
                    ) {
                        AppGlyph(kind = AppGlyphKind.MORE_VERT, size = 18.dp)
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = colors.surface,
                    ) {
                        DropdownMenuItem(
                            text = { Text(text = stringResource(Res.string.fert_view_details), style = typography.body, color = colors.onSurface) },
                            onClick = {
                                menuExpanded = false
                                onPreview()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(text = stringResource(Res.string.wizard_edit), style = typography.body, color = colors.onSurface) },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(text = stringResource(Res.string.action_delete), style = typography.body, color = colors.error) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                session.products.forEach { prod ->
                    val qtyText = "${LocaleFormatter.formatDecimal(prod.quantity, 1, language)} ${prod.quantityUnit.localizedLabel()}"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = prod.productName,
                            style = typography.title,
                            color = colors.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = qtyText,
                            style = typography.label,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }

            val allPhotos = session.photoUris
            if (allPhotos.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    allPhotos.take(3).forEach { path ->
                        LocalCropPhoto(
                            localFilePath = path,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp).clip(AppTheme.shapes.smallControl),
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val meta = listOfNotNull(
                    "${LocaleFormatter.formatDecimal(session.appliedArea, 2, language)} ${session.areaUnit.localizedLabel()}",
                    session.waterVolumeLiters?.let { "${LocaleFormatter.formatDecimal(it, 0, language)} L" },
                    session.targetName.takeIf { it.isNotBlank() },
                ).joinToString(" • ")
                Text(
                    text = meta,
                    style = typography.caption,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                session.totalExpense?.let { expense ->
                    Text(
                        text = LocaleFormatter.formatCurrency(expense, "INR", language),
                        style = typography.title,
                        color = colors.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun IrrigationRecordCard(
    session: IrrigationSession,
    currencyCode: String,
    language: AppLanguage,
    onPreview: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    var menuExpanded by remember { mutableStateOf(false) }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onPreview),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    StatusBadge(text = session.resolvedMethodLabel(), tone = StatusTone.INFO)
                    Text(
                        text = formatEpochMillisDate(session.irrigatedAtEpochMs, language),
                        style = typography.caption,
                        color = colors.onSurfaceVariant,
                    )
                }
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(32.dp),
                    ) {
                        AppGlyph(
                            kind = AppGlyphKind.MORE_VERT,
                            size = 18.dp,
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = colors.surface,
                    ) {
                        DropdownMenuItem(
                            text = { Text(text = stringResource(Res.string.fert_view_details), style = typography.body, color = colors.onSurface) },
                            onClick = {
                                menuExpanded = false
                                onPreview()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(text = stringResource(Res.string.wizard_edit), style = typography.body, color = colors.onSurface) },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(text = stringResource(Res.string.action_delete), style = typography.body, color = colors.error) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },
                        )
                    }
                }
            }

            Text(
                text = session.resolvedSourceLabel(),
                style = typography.title,
                color = colors.onSurface,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val durationStr = "${LocaleFormatter.formatDecimal(session.durationValue, 1, language)} ${session.durationUnit.localizedLabel()}"
                val areaStr = "${LocaleFormatter.formatDecimal(session.irrigatedArea, 2, language)} ${session.areaUnit.localizedLabel()}"
                Text(
                    text = "$durationStr • $areaStr",
                    style = typography.caption,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                session.expense?.let { expense ->
                    Text(
                        text = LocaleFormatter.formatCurrency(expense, currencyCode, language),
                        style = typography.title,
                        color = colors.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkspaceExpensesTab(
    records: List<FarmRecord>,
    fertilizerSessions: List<FertilizerSession>,
    spraySessions: List<SpraySession>,
    irrigationSessions: List<IrrigationSession>,
    expenseSessions: List<ExpenseSession>,
    currencyCode: String,
    language: AppLanguage,
    onOpenFertilizerPreview: (FertilizerSession) -> Unit,
    onOpenSprayPreview: (SpraySession) -> Unit,
    onOpenIrrigationPreview: (IrrigationSession) -> Unit,
    onOpenExpensePreview: (ExpenseSession) -> Unit,
    onEditExpense: (ExpenseSession) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onQuickAdd: () -> Unit,
) {
    val expenseRecords = records.filter { it.amount != null }
    val total = expenseRecords.sumOf { it.amount ?: 0.0 }
    var deleteExpenseId by remember { mutableStateOf<String?>(null) }

    StatisticCard(
        label = stringResource(Res.string.expense_total_cycle),
        value = LocaleFormatter.formatCurrency(total, currencyCode, language),
        modifier = Modifier.fillMaxWidth(),
    )

    if (expenseRecords.isEmpty()) {
        EmptyState(
            title = stringResource(Res.string.workspace_empty_records_title),
            description = stringResource(Res.string.workspace_empty_records_desc),
            primaryActionLabel = stringResource(Res.string.workspace_quick_add),
            onPrimaryAction = onQuickAdd,
        )
    } else {
        expenseRecords.forEach { rec ->
            val linkedExpense = if (rec.recordType == FarmRecordType.EXPENSE && rec.sourceSessionId != null) {
                expenseSessions.firstOrNull { it.id == rec.sourceSessionId }
            } else {
                null
            }
            if (linkedExpense != null) {
                ExpenseSessionCard(
                    session = linkedExpense,
                    scopeLabel = linkedExpense.resolvedCategoryLabel(),
                    currencyCode = currencyCode,
                    language = language,
                    onPreview = { onOpenExpensePreview(linkedExpense) },
                    onEdit = { onEditExpense(linkedExpense) },
                    onDelete = { deleteExpenseId = linkedExpense.id },
                )
            } else {
                val onTap: (() -> Unit)? = when {
                    rec.recordType == FarmRecordType.FERTILIZER && rec.sourceSessionId != null -> {
                        fertilizerSessions.firstOrNull { it.id == rec.sourceSessionId }?.let { s -> { onOpenFertilizerPreview(s) } }
                    }
                    rec.recordType == FarmRecordType.SPRAY && rec.sourceSessionId != null -> {
                        spraySessions.firstOrNull { it.id == rec.sourceSessionId }?.let { s -> { onOpenSprayPreview(s) } }
                    }
                    rec.recordType == FarmRecordType.IRRIGATION && rec.sourceSessionId != null -> {
                        irrigationSessions.firstOrNull { it.id == rec.sourceSessionId }?.let { s -> { onOpenIrrigationPreview(s) } }
                    }
                    else -> null
                }
                ListItemCard(
                    title = rec.title,
                    subtitle = "${rec.recordType.localizedLabel()} • ${formatEpochMillisDate(rec.occurredAtEpochMs, language)}",
                    onClick = onTap,
                    trailing = {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = LocaleFormatter.formatCurrency(rec.amount ?: 0.0, currencyCode, language),
                                style = AppTheme.typography.title,
                                color = AppTheme.colors.primary,
                            )
                            if (rec.sourceSessionId != null) {
                                StatusBadge(text = stringResource(Res.string.expense_linked_badge), tone = StatusTone.INFO)
                            }
                        }
                    },
                )
            }
        }
    }

    deleteExpenseId?.let { id ->
        DestructiveConfirmationDialog(
            title = stringResource(Res.string.delete_session_title),
            description = stringResource(Res.string.delete_session_desc),
            onConfirm = {
                onDeleteExpense(id)
                deleteExpenseId = null
            },
            onDismiss = { deleteExpenseId = null },
        )
    }
}

@Composable
private fun WorkspaceSeasonsTab(
    uiState: FarmUiState,
    onEvent: (FarmUiEvent) -> Unit,
    onStartNextCycle: () -> Unit,
    onOpenComparison: () -> Unit,
) {
    val est = uiState.selectedEstablishment ?: return
    val activeCycle = uiState.selectedCycle
    val spacing = AppTheme.spacing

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

    if (activeCycle != null && activeCycle.status == CycleStatus.ACTIVE) {
        OutlinedButton(
            text = stringResource(Res.string.cycle_complete_cta),
            onClick = { onEvent(FarmUiEvent.CompleteCycle(activeCycle.id)) },
            fullWidth = true,
        )
    }

    val nextActionLabel = when (est.lifecycleStrategy) {
        LifecycleStrategy.BAHAR_CONTINUOUS -> stringResource(Res.string.cycle_start_next_bahar)
        LifecycleStrategy.PLANT_AND_RATOON -> stringResource(Res.string.cycle_start_next_ratoon)
        LifecycleStrategy.SINGLE_SEASON -> stringResource(Res.string.cycle_start_next_season)
    }
    if (est.cropType != CropType.OTHER || activeCycle?.status == CycleStatus.COMPLETED) {
        OutlinedButton(
            text = nextActionLabel,
            onClick = onStartNextCycle,
            fullWidth = true,
        )
    }

    if (uiState.cycles.size >= 2) {
        PrimaryButton(
            text = stringResource(Res.string.workspace_compare_seasons),
            onClick = onOpenComparison,
            fullWidth = true,
        )
    }

    uiState.cycles.forEach { cycle ->
        ListItemCard(
            title = cycle.title,
            subtitle = cycle.status.localizedLabel(),
            trailing = {
                StatusBadge(
                    text = cycle.status.localizedLabel(),
                    tone = if (cycle.status == CycleStatus.ACTIVE) StatusTone.SUCCESS else StatusTone.INFO,
                )
            },
            onClick = { onEvent(FarmUiEvent.SelectCycle(cycle.id)) },
        )
    }
}
