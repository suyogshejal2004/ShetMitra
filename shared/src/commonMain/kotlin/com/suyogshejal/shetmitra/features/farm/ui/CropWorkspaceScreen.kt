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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.suyogshejal.shetmitra.core.design.components.inputs.AppDatePickerDialog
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
import shetmitra.shared.generated.resources.overview_all_actions
import shetmitra.shared.generated.resources.overview_crop_account
import shetmitra.shared.generated.resources.overview_cycle_expense_sub
import shetmitra.shared.generated.resources.overview_fert_and_spray
import shetmitra.shared.generated.resources.overview_filter_all_types
import shetmitra.shared.generated.resources.overview_filter_apply
import shetmitra.shared.generated.resources.overview_filter_eyebrow
import shetmitra.shared.generated.resources.overview_filter_from
import shetmitra.shared.generated.resources.overview_filter_only_expense
import shetmitra.shared.generated.resources.overview_filter_reset
import shetmitra.shared.generated.resources.overview_filter_title
import shetmitra.shared.generated.resources.overview_filter_to
import shetmitra.shared.generated.resources.overview_filter_type
import shetmitra.shared.generated.resources.overview_quick_add
import shetmitra.shared.generated.resources.overview_quick_more
import shetmitra.shared.generated.resources.overview_quick_photo
import shetmitra.shared.generated.resources.overview_tab_photos
import shetmitra.shared.generated.resources.overview_tab_records
import shetmitra.shared.generated.resources.overview_what_did_today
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
import shetmitra.shared.generated.resources.workspace_expense_breakdown
import shetmitra.shared.generated.resources.workspace_harvest_history
import shetmitra.shared.generated.resources.workspace_latest_photo
import shetmitra.shared.generated.resources.workspace_no_harvest_yet
import shetmitra.shared.generated.resources.workspace_past_cycle_notice
import shetmitra.shared.generated.resources.workspace_photos_count
import shetmitra.shared.generated.resources.workspace_planted_on
import shetmitra.shared.generated.resources.workspace_quick_add
import shetmitra.shared.generated.resources.workspace_recent_activities
import shetmitra.shared.generated.resources.workspace_stage_label
import shetmitra.shared.generated.resources.workspace_tab_activities
import shetmitra.shared.generated.resources.workspace_tab_expenses
import shetmitra.shared.generated.resources.workspace_tab_overview
import shetmitra.shared.generated.resources.workspace_tab_progress
import shetmitra.shared.generated.resources.workspace_tab_seasons

private sealed interface ActivityTimelineItem {
    val timestamp: Long
    data class Fert(val s: FertilizerSession) : ActivityTimelineItem { override val timestamp = s.appliedAtEpochMs }
    data class Spray(val s: SpraySession) : ActivityTimelineItem { override val timestamp = s.appliedAtEpochMs }
    data class Irr(val s: IrrigationSession) : ActivityTimelineItem { override val timestamp = s.irrigatedAtEpochMs }
    data class Exp(val s: ExpenseSession) : ActivityTimelineItem { override val timestamp = s.occurredAtEpochMs }
    data class PhotoBatch(val b: ProgressPhotoBatch) : ActivityTimelineItem { override val timestamp = b.cover.photoDateEpochMs }
    data class OtherRec(val r: FarmRecord) : ActivityTimelineItem { override val timestamp = r.occurredAtEpochMs }
}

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

                    if (uiState.cycles.size > 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = spacing.lg, vertical = spacing.xs),
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            uiState.cycles.forEach { cycle ->
                                FilterChip(
                                    label = cycle.title,
                                    selected = cycle.id == uiState.selectedCycleId,
                                    onClick = { onEvent(FarmUiEvent.SelectCycle(cycle.id)) },
                                )
                            }
                        }
                    }

                    if (activeCycle != null && activeCycle.status == CycleStatus.COMPLETED) {
                        Surface(
                            color = colors.surfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = spacing.lg, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                            ) {
                                AppGlyph(kind = AppGlyphKind.INFO, size = 15.dp)
                                Text(
                                    text = stringResource(Res.string.workspace_past_cycle_notice),
                                    style = AppTheme.typography.caption,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                    }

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
                                    onEvent = onEvent,
                                    onOpenProgressTab = { selectedTab = 1 },
                                    onOpenActivitiesTab = { selectedTab = 2 },
                                    onOpenExpensesTab = { selectedTab = 3 },
                                    onOpenSeasonsTab = { selectedTab = 4 },
                                    onOpenQuickAddMenu = { showQuickAddMenu = true },
                                    onOpenFertilizerPreview = onOpenFertilizerPreview,
                                    onEditFertilizer = onOpenFertilizerEntry,
                                    onOpenSprayPreview = onOpenSprayPreview,
                                    onEditSpray = onOpenSprayEntry,
                                    onOpenIrrigationPreview = onOpenIrrigationPreview,
                                    onEditIrrigation = onOpenIrrigationEntry,
                                    onOpenExpensePreview = onOpenExpensePreview,
                                    onEditExpense = onOpenExpenseEntry,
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
                                    onPreviewExpense = onOpenExpensePreview,
                                    onEditExpense = { onOpenExpenseEntry(it) },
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
                                    language = language,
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

private data class OverviewFeedRow(
    val id: String,
    val type: String,
    val timestamp: Long,
    val title: String,
    val subtitle: String,
    val metaLine: String?,
    val amount: Double?,
    val action3dKind: Action3dKind,
    val iconBg: androidx.compose.ui.graphics.Color,
    val photoPath: String?,
    val onTap: () -> Unit,
    val onEdit: (() -> Unit)? = null,
    val onDelete: (() -> Unit)? = null,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkspaceOverviewTab(
    uiState: FarmUiState,
    language: AppLanguage,
    onQuickAction: (QuickAddAction) -> Unit,
    onEvent: (FarmUiEvent) -> Unit,
    onOpenProgressTab: () -> Unit,
    onOpenActivitiesTab: () -> Unit,
    onOpenExpensesTab: () -> Unit,
    onOpenSeasonsTab: () -> Unit,
    onOpenQuickAddMenu: () -> Unit,
    onOpenFertilizerPreview: (FertilizerSession) -> Unit,
    onEditFertilizer: (FertilizerSession) -> Unit,
    onOpenSprayPreview: (SpraySession) -> Unit,
    onEditSpray: (SpraySession) -> Unit,
    onOpenIrrigationPreview: (IrrigationSession) -> Unit,
    onEditIrrigation: (IrrigationSession) -> Unit,
    onOpenExpensePreview: (ExpenseSession) -> Unit,
    onEditExpense: (ExpenseSession) -> Unit,
) {
    val est = uiState.selectedEstablishment ?: return
    val activeCycle = uiState.selectedCycle
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    val plotName = uiState.plots.firstOrNull { it.id == est.plotId }?.name.orEmpty()
    val farmName = uiState.selectedFarm?.name.orEmpty()

    var overviewSegment by remember { mutableIntStateOf(0) } // 0 = Records, 1 = Photos
    var showFilterSheet by remember { mutableStateOf(false) }
    var filterType by remember { mutableStateOf("ALL") }
    var filterFromMs by remember { mutableStateOf<Long?>(null) }
    var filterToMs by remember { mutableStateOf<Long?>(null) }
    var filterOnlyExpense by remember { mutableStateOf(false) }
    var viewingPhotoBatch by remember { mutableStateOf<ProgressPhotoBatch?>(null) }
    var deleteTarget by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    val photoBatches = remember(uiState.progressPhotos) { groupProgressPhotoBatches(uiState.progressPhotos) }

    // 1. Compact Crop Identity & Active Cycle Header Card
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(onClick = onOpenSeasonsTab),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            CropArtwork(
                kind = CropCatalog.visualKindFor(est.cropCatalogId, est.cropType),
                imageRes = CropCatalog.imageResFor(est.cropCatalogId, est.cropType),
                contentDescription = est.resolvedDisplayName(),
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(12.dp),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = est.resolvedDisplayName(),
                    style = typography.title.copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val areaStr = "${LocaleFormatter.formatDecimal(est.cultivationArea, 1, language)} ${est.areaUnit.localizedLabel()}"
                val metaLine = listOfNotNull(
                    est.variety.takeIf { it.isNotBlank() },
                    plotName.takeIf { it.isNotBlank() } ?: farmName.takeIf { it.isNotBlank() },
                    areaStr,
                ).joinToString(" • ")
                Text(
                    text = metaLine,
                    style = typography.caption,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (activeCycle != null) {
                StatusBadge(
                    text = activeCycle.title,
                    tone = if (activeCycle.status == CycleStatus.ACTIVE) StatusTone.SUCCESS else StatusTone.INFO,
                )
            }
        }
    }

    // 2. Quick Record Section Header ("आज काय केले? / त्वरित नोंद" + "सर्व क्रिया >")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(Res.string.overview_what_did_today),
                style = typography.caption,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = stringResource(Res.string.overview_quick_add),
                style = typography.headline.copy(fontWeight = FontWeight.Bold),
                color = colors.onSurface,
            )
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onOpenActivitiesTab)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(Res.string.overview_all_actions),
                style = typography.label.copy(fontWeight = FontWeight.SemiBold),
                color = colors.primary,
            )
            CompositionLocalProvider(LocalContentColor provides colors.primary) {
                AppGlyph(kind = AppGlyphKind.CHEVRON_RIGHT, size = 14.dp)
            }
        }
    }

    // 3. 4-Tile Quick Record Row (Fertilizer, Spray, Photo, More)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        OverviewQuickTile(
            label = stringResource(Res.string.rec_type_fertilizer),
            action3dKind = Action3dKind.FERTILIZER,
            glyph = null,
            containerColor = colors.successContainer,
            iconColor = colors.success,
            onClick = { onQuickAction(QuickAddAction.FERTILIZER) },
            modifier = Modifier.weight(1f),
        )
        OverviewQuickTile(
            label = stringResource(Res.string.rec_type_spray),
            action3dKind = Action3dKind.SPRAY,
            glyph = null,
            containerColor = colors.warningContainer,
            iconColor = colors.warning,
            onClick = { onQuickAction(QuickAddAction.SPRAY) },
            modifier = Modifier.weight(1f),
        )
        OverviewQuickTile(
            label = stringResource(Res.string.overview_quick_photo),
            action3dKind = Action3dKind.PHOTO,
            glyph = null,
            containerColor = colors.infoContainer,
            iconColor = colors.info,
            onClick = { onQuickAction(QuickAddAction.PROGRESS_PHOTO) },
            modifier = Modifier.weight(1f),
        )
        OverviewQuickTile(
            label = stringResource(Res.string.overview_quick_more),
            action3dKind = null,
            glyph = AppGlyphKind.ADD,
            containerColor = colors.surfaceVariant,
            iconColor = colors.onSurfaceVariant,
            onClick = onOpenQuickAddMenu,
            modifier = Modifier.weight(1f),
        )
    }

    // 4. Crop Account Card ("या पिकाचा हिशोब")
    val expenseRecords = uiState.records.filter { it.amount != null }
    val totalExpense = expenseRecords.sumOf { it.amount ?: 0.0 }
    val fertSprayTotal = expenseRecords
        .filter { it.recordType == FarmRecordType.FERTILIZER || it.recordType == FarmRecordType.SPRAY }
        .sumOf { it.amount ?: 0.0 }
    val irrTotal = expenseRecords
        .filter { it.recordType == FarmRecordType.IRRIGATION }
        .sumOf { it.amount ?: 0.0 }
    val otherTotal = expenseRecords
        .filter {
            it.recordType != FarmRecordType.FERTILIZER &&
                it.recordType != FarmRecordType.SPRAY &&
                it.recordType != FarmRecordType.IRRIGATION
        }
        .sumOf { it.amount ?: 0.0 }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(onClick = onOpenExpensesTab),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(Res.string.overview_crop_account),
                        style = typography.label,
                        color = colors.onSurfaceVariant,
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        Text(
                            text = LocaleFormatter.formatCurrency(totalExpense, uiState.currencyCode, language),
                            style = typography.display.copy(fontWeight = FontWeight.Bold),
                            color = colors.onSurface,
                        )
                        Text(
                            text = stringResource(Res.string.overview_cycle_expense_sub),
                            style = typography.caption,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.successContainer,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CompositionLocalProvider(LocalContentColor provides colors.success) {
                            AppGlyph(kind = AppGlyphKind.TREND_UP, size = 20.dp)
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AccountMiniCol(
                    amount = LocaleFormatter.formatCurrency(fertSprayTotal, uiState.currencyCode, language),
                    label = stringResource(Res.string.overview_fert_and_spray),
                    modifier = Modifier.weight(1f),
                )
                VerticalDivider(modifier = Modifier.height(32.dp), color = colors.outlineVariant)
                AccountMiniCol(
                    amount = LocaleFormatter.formatCurrency(irrTotal, uiState.currencyCode, language),
                    label = stringResource(Res.string.rec_type_irrigation),
                    modifier = Modifier.weight(1f).padding(start = spacing.sm),
                )
                VerticalDivider(modifier = Modifier.height(32.dp), color = colors.outlineVariant)
                AccountMiniCol(
                    amount = LocaleFormatter.formatCurrency(otherTotal, uiState.currencyCode, language),
                    label = stringResource(Res.string.rec_type_expense),
                    modifier = Modifier.weight(1f).padding(start = spacing.sm),
                )
            }
        }
    }

    // 5. Build timeline feed before Segmented Switcher so both tabs show live counts
    val fertLabel = stringResource(Res.string.rec_type_fertilizer)
    val sprayLabel = stringResource(Res.string.rec_type_spray)
    val photoLabel = stringResource(Res.string.overview_tab_photos)

    val feedItems = buildList<OverviewFeedRow> {
        uiState.fertilizerSessions.forEach { fert ->
            val prodNames = fert.products.joinToString(", ") { it.productName }.ifBlank { fertLabel }
            val firstProd = fert.products.firstOrNull()
            val qtyStr = firstProd?.let {
                "${LocaleFormatter.formatDecimal(it.quantity, 0, language)} ${it.quantityUnit.localizedLabel()}"
            }
            val expStr = fert.totalExpense?.takeIf { it > 0 }?.let {
                LocaleFormatter.formatCurrency(it, uiState.currencyCode, language)
            }
            add(
                OverviewFeedRow(
                    id = "fert_${fert.id}",
                    type = "FERT",
                    timestamp = fert.appliedAtEpochMs,
                    title = fertLabel,
                    subtitle = fert.notes.takeIf { it.isNotBlank() } ?: prodNames,
                    metaLine = listOfNotNull(qtyStr, expStr).joinToString(" • ").ifBlank { null },
                    amount = fert.totalExpense,
                    action3dKind = Action3dKind.FERTILIZER,
                    iconBg = colors.successContainer,
                    photoPath = fert.photoUris.firstOrNull(),
                    onTap = { onOpenFertilizerPreview(fert) },
                    onEdit = { onEditFertilizer(fert) },
                    onDelete = {
                        deleteTarget = fert.id to { onEvent(FarmUiEvent.DeleteFertilizerSession(fert.id)) }
                    },
                ),
            )
        }
        uiState.spraySessions.forEach { spray ->
            val prodNames = spray.products.joinToString(", ") { it.productName }.ifBlank { sprayLabel }
            val firstProd = spray.products.firstOrNull()
            val qtyStr = firstProd?.let {
                "${LocaleFormatter.formatDecimal(it.quantity, 0, language)} ${it.quantityUnit.localizedLabel()}"
            }
            val expStr = spray.totalExpense?.takeIf { it > 0 }?.let {
                LocaleFormatter.formatCurrency(it, uiState.currencyCode, language)
            }
            add(
                OverviewFeedRow(
                    id = "spray_${spray.id}",
                    type = "SPRAY",
                    timestamp = spray.appliedAtEpochMs,
                    title = sprayLabel,
                    subtitle = spray.safetyNotes.takeIf { it.isNotBlank() }
                        ?: spray.targetName.takeIf { it.isNotBlank() }
                        ?: prodNames,
                    metaLine = listOfNotNull(qtyStr, expStr).joinToString(" • ").ifBlank { null },
                    amount = spray.totalExpense,
                    action3dKind = Action3dKind.SPRAY,
                    iconBg = colors.warningContainer,
                    photoPath = spray.photoUris.firstOrNull(),
                    onTap = { onOpenSprayPreview(spray) },
                    onEdit = { onEditSpray(spray) },
                    onDelete = {
                        deleteTarget = spray.id to { onEvent(FarmUiEvent.DeleteSpraySession(spray.id)) }
                    },
                ),
            )
        }
        uiState.irrigationSessions.forEach { irr ->
            val areaStr = "${LocaleFormatter.formatDecimal(irr.irrigatedArea, 1, language)} ${irr.areaUnit.localizedLabel()}"
            val durStr = "${LocaleFormatter.formatDecimal(irr.durationValue, 0, language)} ${irr.durationUnit.localizedLabel()}"
            val expStr = irr.expense?.takeIf { it > 0 }?.let {
                LocaleFormatter.formatCurrency(it, uiState.currencyCode, language)
            }
            add(
                OverviewFeedRow(
                    id = "irr_${irr.id}",
                    type = "IRRIGATION",
                    timestamp = irr.irrigatedAtEpochMs,
                    title = irr.resolvedMethodLabel(),
                    subtitle = irr.notes.takeIf { it.isNotBlank() } ?: "${irr.resolvedSourceLabel()} • $areaStr",
                    metaLine = listOfNotNull(durStr, expStr).joinToString(" • ").ifBlank { null },
                    amount = irr.expense,
                    action3dKind = Action3dKind.IRRIGATION,
                    iconBg = colors.infoContainer,
                    photoPath = irr.photoUris.firstOrNull(),
                    onTap = { onOpenIrrigationPreview(irr) },
                    onEdit = { onEditIrrigation(irr) },
                    onDelete = {
                        deleteTarget = irr.id to { onEvent(FarmUiEvent.DeleteIrrigationSession(irr.id)) }
                    },
                ),
            )
        }
        uiState.expenseSessions.forEach { exp ->
            val expStr = LocaleFormatter.formatCurrency(exp.amount, uiState.currencyCode, language)
            add(
                OverviewFeedRow(
                    id = "exp_${exp.id}",
                    type = "EXPENSE",
                    timestamp = exp.occurredAtEpochMs,
                    title = exp.resolvedCategoryLabel(),
                    subtitle = exp.notes.ifBlank { formatEpochMillisDate(exp.occurredAtEpochMs, language) },
                    metaLine = expStr,
                    amount = exp.amount,
                    action3dKind = Action3dKind.EXPENSE,
                    iconBg = colors.primaryContainer,
                    photoPath = exp.photoUris.firstOrNull(),
                    onTap = { onOpenExpensePreview(exp) },
                    onEdit = { onEditExpense(exp) },
                    onDelete = {
                        deleteTarget = exp.id to { onEvent(FarmUiEvent.DeleteExpenseSession(exp.id)) }
                    },
                ),
            )
        }
        photoBatches.forEach { batch ->
            add(
                OverviewFeedRow(
                    id = "photo_${batch.cover.id}",
                    type = "PHOTO",
                    timestamp = batch.cover.photoDateEpochMs,
                    title = photoLabel,
                    subtitle = batch.cover.notes?.takeIf { it.isNotBlank() } ?: batch.cover.cropStage.localizedLabel(),
                    metaLine = if (batch.photos.size > 1) "${batch.photos.size} $photoLabel" else batch.cover.category.localizedLabel(),
                    amount = null,
                    action3dKind = Action3dKind.PHOTO,
                    iconBg = colors.warningContainer,
                    photoPath = batch.cover.localFilePath,
                    onTap = { viewingPhotoBatch = batch },
                    onEdit = null,
                    onDelete = {
                        deleteTarget = batch.cover.id to {
                            batch.photos.forEach { onEvent(FarmUiEvent.DeleteProgressPhoto(it.id)) }
                        }
                    },
                ),
            )
        }
        uiState.records.filter { it.sourceSessionId == null }.forEach { rec ->
            val kgStr = rec.harvestKg?.let { "${LocaleFormatter.formatDecimal(it, 1, language)} kg" }
            val expStr = rec.amount?.takeIf { it > 0 }?.let {
                LocaleFormatter.formatCurrency(it, uiState.currencyCode, language)
            }
            add(
                OverviewFeedRow(
                    id = "rec_${rec.id}",
                    type = if (rec.recordType == FarmRecordType.HARVEST) "HARVEST" else "OTHER",
                    timestamp = rec.occurredAtEpochMs,
                    title = rec.title,
                    subtitle = rec.notes?.takeIf { it.isNotBlank() } ?: rec.recordType.localizedLabel(),
                    metaLine = listOfNotNull(kgStr, expStr).joinToString(" • ").ifBlank { null },
                    amount = rec.amount,
                    action3dKind = if (rec.recordType == FarmRecordType.HARVEST) Action3dKind.HARVEST else Action3dKind.EXPENSE,
                    iconBg = if (rec.recordType == FarmRecordType.HARVEST) colors.successContainer else colors.surfaceVariant,
                    photoPath = null,
                    onTap = onOpenActivitiesTab,
                    onEdit = null,
                    onDelete = null,
                ),
            )
        }
    }.filter { row ->
        (filterType == "ALL" || row.type == filterType) &&
            (filterFromMs == null || row.timestamp >= filterFromMs!!) &&
            (filterToMs == null || row.timestamp <= filterToMs!! + 86_399_999L) &&
            (!filterOnlyExpense || (row.amount != null && row.amount > 0.0))
    }.sortedByDescending { it.timestamp }

    // 5b. Segmented Switcher ("नोंदी (N)" | "फोटो (N)") + Filter Button
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.outlineVariant),
            modifier = Modifier.weight(1f).height(46.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val recSelected = overviewSegment == 0
                Surface(
                    onClick = { overviewSegment = 0 },
                    shape = RoundedCornerShape(10.dp),
                    color = if (recSelected) colors.primary else colors.surface,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Text(
                            text = stringResource(Res.string.overview_tab_records),
                            style = typography.label.copy(
                                fontWeight = if (recSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (recSelected) colors.onPrimary else colors.onSurfaceVariant,
                        )
                        if (feedItems.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = CircleShape,
                                color = if (recSelected) colors.onPrimary.copy(alpha = 0.22f) else colors.surfaceVariant,
                            ) {
                                Text(
                                    text = feedItems.size.toString(),
                                    style = typography.caption.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (recSelected) colors.onPrimary else colors.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }
                }
                val photoSelected = overviewSegment == 1
                Surface(
                    onClick = { overviewSegment = 1 },
                    shape = RoundedCornerShape(10.dp),
                    color = if (photoSelected) colors.primary else colors.surface,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Text(
                            text = photoLabel,
                            style = typography.label.copy(
                                fontWeight = if (photoSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (photoSelected) colors.onPrimary else colors.onSurfaceVariant,
                        )
                        if (photoBatches.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = CircleShape,
                                color = if (photoSelected) colors.onPrimary.copy(alpha = 0.22f) else colors.surfaceVariant,
                            ) {
                                Text(
                                    text = photoBatches.size.toString(),
                                    style = typography.caption.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (photoSelected) colors.onPrimary else colors.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (overviewSegment == 0) {
            val hasFilter = filterType != "ALL" || filterFromMs != null || filterToMs != null || filterOnlyExpense
            Surface(
                onClick = { showFilterSheet = true },
                shape = RoundedCornerShape(12.dp),
                color = if (hasFilter) colors.primaryContainer else colors.surface,
                border = BorderStroke(1.dp, if (hasFilter) colors.primary else colors.outlineVariant),
                modifier = Modifier.size(46.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(
                        LocalContentColor provides if (hasFilter) colors.onPrimaryContainer else colors.onSurface,
                    ) {
                        AppGlyph(kind = AppGlyphKind.FILTER, size = 18.dp)
                    }
                }
            }
        }
    }

    // 6. Connected Vertical Timeline Feed or Photo Feed
    if (overviewSegment == 0) {
        if (feedItems.isEmpty()) {
            EmptyState(
                title = stringResource(Res.string.workspace_empty_records_title),
                description = stringResource(Res.string.workspace_empty_records_desc),
                primaryActionLabel = stringResource(Res.string.workspace_quick_add),
                onPrimaryAction = onOpenQuickAddMenu,
            )
        } else {
            Column(modifier = Modifier.fillMaxWidth().animateContentSize()) {
                feedItems.forEachIndexed { idx, row ->
                    val isLast = idx == feedItems.lastIndex
                    OverviewTimelineEntry(
                        row = row,
                        language = language,
                        isLast = isLast,
                    )
                }
            }
        }
    } else {
        if (uiState.progressPhotos.isEmpty()) {
            EmptyState(
                title = stringResource(Res.string.workspace_empty_records_title),
                description = stringResource(Res.string.workspace_empty_records_desc),
                primaryActionLabel = stringResource(Res.string.photo_add_title),
                onPrimaryAction = { onQuickAction(QuickAddAction.PROGRESS_PHOTO) },
            )
        } else {
            ProgressPhotosShowcaseLayout(
                photos = uiState.progressPhotos,
                language = language,
                onBatchClick = { batch -> viewingPhotoBatch = batch },
            )
        }
    }

    viewingPhotoBatch?.let { selectedBatch ->
        PhotoViewerDialog(
            photos = selectedBatch.photos,
            cropType = est.cropType,
            language = language,
            onDismiss = { viewingPhotoBatch = null },
            onSaveMetadata = { targetPhoto, updatedStage, updatedCat, updatedDate, updatedNotes ->
                onEvent(
                    FarmUiEvent.SaveProgressPhoto(
                        existingId = targetPhoto.id,
                        localFilePath = targetPhoto.localFilePath,
                        photoDateEpochMs = updatedDate,
                        cropStage = updatedStage,
                        category = updatedCat,
                        notes = updatedNotes,
                        observationId = targetPhoto.observationId,
                    ),
                )
                viewingPhotoBatch = null
            },
            onDelete = { targetPhoto ->
                onEvent(FarmUiEvent.DeleteProgressPhoto(targetPhoto.id))
                val remaining = selectedBatch.photos.filterNot { it.id == targetPhoto.id }
                viewingPhotoBatch = if (remaining.isEmpty()) null else selectedBatch.copy(cover = remaining.first(), photos = remaining)
            },
        )
    }

    deleteTarget?.let { (_, performDelete) ->
        DestructiveConfirmationDialog(
            title = stringResource(Res.string.delete_session_title),
            description = stringResource(Res.string.delete_session_desc),
            onConfirm = {
                performDelete()
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
        )
    }

    if (showFilterSheet) {
        OverviewFilterSheet(
            initialType = filterType,
            initialFromMs = filterFromMs,
            initialToMs = filterToMs,
            initialOnlyExpense = filterOnlyExpense,
            language = language,
            onDismiss = { showFilterSheet = false },
            onApply = { t, from, to, onlyExp ->
                filterType = t
                filterFromMs = from
                filterToMs = to
                filterOnlyExpense = onlyExp
                showFilterSheet = false
            },
            onReset = {
                filterType = "ALL"
                filterFromMs = null
                filterToMs = null
                filterOnlyExpense = false
                showFilterSheet = false
            },
        )
    }
}

@Composable
private fun OverviewTimelineEntry(
    row: OverviewFeedRow,
    language: AppLanguage,
    isLast: Boolean,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    var menuExpanded by remember(row.id) { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = formatEpochMillisDate(row.timestamp, language),
            style = typography.label.copy(fontWeight = FontWeight.SemiBold),
            color = colors.onSurface,
            modifier = Modifier.padding(start = 26.dp, bottom = 6.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier.width(22.dp).fillMaxHeight(),
                contentAlignment = Alignment.TopCenter,
            ) {
                if (!isLast) {
                    Box(
                        modifier = Modifier
                            .padding(top = 22.dp)
                            .width(1.5.dp)
                            .fillMaxHeight()
                            .background(colors.outlineVariant),
                    )
                }
                Box(
                    modifier = Modifier
                        .padding(top = 18.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(colors.primary),
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Surface(
                onClick = row.onTap,
                shape = RoundedCornerShape(16.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.outlineVariant),
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = spacing.md),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.sm, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = row.iconBg,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Action3dIcon(kind = row.action3dKind, size = 30.dp)
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = row.title,
                            style = typography.title.copy(fontWeight = FontWeight.Bold),
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = row.subtitle,
                            style = typography.caption,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        row.metaLine?.let { meta ->
                            Text(
                                text = meta,
                                style = typography.caption,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (row.photoPath != null) {
                        LocalCropPhoto(
                            localFilePath = row.photoPath,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)),
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.surfaceVariant,
                            modifier = Modifier.size(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Action3dIcon(kind = row.action3dKind, size = 26.dp)
                            }
                        }
                    }
                    Box {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable { menuExpanded = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) {
                                AppGlyph(kind = AppGlyphKind.MORE_VERT, size = 18.dp)
                            }
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = colors.surface,
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(Res.string.fert_view_details),
                                        style = typography.body,
                                        color = colors.onSurface,
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    row.onTap()
                                },
                            )
                            row.onEdit?.let { onEdit ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(Res.string.wizard_edit),
                                            style = typography.body,
                                            color = colors.onSurface,
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onEdit()
                                    },
                                )
                            }
                            row.onDelete?.let { onDelete ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(Res.string.action_delete),
                                            style = typography.body,
                                            color = colors.error,
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onDelete()
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewQuickTile(
    label: String,
    action3dKind: Action3dKind?,
    glyph: AppGlyphKind?,
    containerColor: androidx.compose.ui.graphics.Color,
    iconColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = containerColor,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (action3dKind != null) {
                        Action3dIcon(kind = action3dKind, size = 28.dp)
                    } else if (glyph != null) {
                        CompositionLocalProvider(LocalContentColor provides iconColor) {
                            AppGlyph(kind = glyph, size = 22.dp)
                        }
                    }
                }
            }
            Text(
                text = label,
                style = typography.label.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AccountMiniCol(
    amount: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = amount,
            style = typography.label.copy(fontWeight = FontWeight.Bold),
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = typography.caption,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OverviewFilterSheet(
    initialType: String,
    initialFromMs: Long?,
    initialToMs: Long?,
    initialOnlyExpense: Boolean,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onApply: (type: String, fromMs: Long?, toMs: Long?, onlyExpense: Boolean) -> Unit,
    onReset: () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography

    var selectedType by remember { mutableStateOf(initialType) }
    var fromMs by remember { mutableStateOf(initialFromMs) }
    var toMs by remember { mutableStateOf(initialToMs) }
    var onlyExpense by remember { mutableStateOf(initialOnlyExpense) }
    var typeExpanded by remember { mutableStateOf(false) }
    var pickingFrom by remember { mutableStateOf(false) }
    var pickingTo by remember { mutableStateOf(false) }

    val typeOptions = listOf(
        "ALL" to stringResource(Res.string.overview_filter_all_types),
        "FERT" to stringResource(Res.string.rec_type_fertilizer),
        "SPRAY" to stringResource(Res.string.rec_type_spray),
        "IRRIGATION" to stringResource(Res.string.rec_type_irrigation),
        "EXPENSE" to stringResource(Res.string.rec_type_expense),
    )

    AppModalBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.overview_filter_title),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
            Text(
                text = stringResource(Res.string.overview_filter_eyebrow),
                style = typography.caption,
                color = colors.onSurfaceVariant,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.overview_filter_type),
                    style = typography.label,
                    color = colors.onSurface,
                )
                ExposedDropdownMenuBox(
                    expanded = typeExpanded,
                    onExpandedChange = { typeExpanded = !typeExpanded },
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceVariant,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = typeOptions.firstOrNull { it.first == selectedType }?.second.orEmpty(),
                                style = typography.body,
                                color = colors.onSurface,
                            )
                            AppGlyph(kind = AppGlyphKind.CHEVRON_DOWN, size = 18.dp)
                        }
                    }
                    DropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false },
                        modifier = Modifier.exposedDropdownSize(matchAnchorWidth = true),
                        containerColor = colors.surface,
                    ) {
                        typeOptions.forEach { (key, label) ->
                            DropdownMenuItem(
                                text = { Text(text = label, style = typography.body, color = colors.onSurface) },
                                onClick = {
                                    selectedType = key
                                    typeExpanded = false
                                },
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = stringResource(Res.string.overview_filter_from), style = typography.label, color = colors.onSurface)
                    Surface(
                        onClick = { pickingFrom = true },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceVariant,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = fromMs?.let { formatEpochMillisDate(it, language) } ?: "—",
                                style = typography.body,
                                color = colors.onSurface,
                            )
                            AppGlyph(kind = AppGlyphKind.CALENDAR, size = 16.dp)
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = stringResource(Res.string.overview_filter_to), style = typography.label, color = colors.onSurface)
                    Surface(
                        onClick = { pickingTo = true },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceVariant,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = toMs?.let { formatEpochMillisDate(it, language) } ?: "—",
                                style = typography.body,
                                color = colors.onSurface,
                            )
                            AppGlyph(kind = AppGlyphKind.CALENDAR, size = 16.dp)
                        }
                    }
                }
            }

            Surface(
                onClick = { onlyExpense = !onlyExpense },
                shape = RoundedCornerShape(14.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.sm, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    Checkbox(checked = onlyExpense, onCheckedChange = { onlyExpense = it })
                    Text(
                        text = stringResource(Res.string.overview_filter_only_expense),
                        style = typography.body,
                        color = colors.onSurface,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                OutlinedButton(
                    text = stringResource(Res.string.overview_filter_reset),
                    onClick = onReset,
                    modifier = Modifier.weight(1f),
                )
                PrimaryButton(
                    text = stringResource(Res.string.overview_filter_apply),
                    onClick = { onApply(selectedType, fromMs, toMs, onlyExpense) },
                    modifier = Modifier.weight(1.3f),
                )
            }
        }
    }

    if (pickingFrom) {
        AppDatePickerDialog(
            initialSelectedMillis = fromMs,
            onDateSelected = {
                fromMs = it
                pickingFrom = false
            },
            onDismiss = { pickingFrom = false },
        )
    }

    if (pickingTo) {
        AppDatePickerDialog(
            initialSelectedMillis = toMs,
            onDateSelected = {
                toMs = it
                pickingTo = false
            },
            onDismiss = { pickingTo = false },
        )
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
    onPreviewExpense: (ExpenseSession) -> Unit,
    onEditExpense: (ExpenseSession) -> Unit,
    onEditObservation: (CropObservation) -> Unit,
    onEvent: (FarmUiEvent) -> Unit,
    onQuickAdd: () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val est = uiState.selectedEstablishment
    var filter by remember { mutableStateOf("ALL") }
    var deleteTarget by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var viewingPhotoBatch by remember { mutableStateOf<ProgressPhotoBatch?>(null) }
    val photoBatches = remember(uiState.progressPhotos) { groupProgressPhotoBatches(uiState.progressPhotos) }

    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        FilterChip(label = stringResource(Res.string.photo_filter_all), selected = filter == "ALL", onClick = { filter = "ALL" })
        FilterChip(label = stringResource(Res.string.rec_type_fertilizer), selected = filter == "FERT", onClick = { filter = "FERT" })
        FilterChip(label = stringResource(Res.string.rec_type_spray), selected = filter == "SPRAY", onClick = { filter = "SPRAY" })
        FilterChip(label = stringResource(Res.string.rec_type_irrigation), selected = filter == "IRRIGATION", onClick = { filter = "IRRIGATION" })
        FilterChip(label = stringResource(Res.string.rec_type_expense), selected = filter == "EXPENSE", onClick = { filter = "EXPENSE" })
        FilterChip(label = stringResource(Res.string.overview_tab_photos), selected = filter == "PHOTOS", onClick = { filter = "PHOTOS" })
    }

    val showFert = filter == "ALL" || filter == "FERT"
    val showSpray = filter == "ALL" || filter == "SPRAY"
    val showIrrigation = filter == "ALL" || filter == "IRRIGATION"
    val showExpense = filter == "ALL" || filter == "EXPENSE"
    val showPhotos = filter == "ALL" || filter == "PHOTOS"

    val items = buildList {
        if (showFert) uiState.fertilizerSessions.forEach { add(ActivityTimelineItem.Fert(it)) }
        if (showSpray) uiState.spraySessions.forEach { add(ActivityTimelineItem.Spray(it)) }
        if (showIrrigation) uiState.irrigationSessions.forEach { add(ActivityTimelineItem.Irr(it)) }
        if (showExpense) uiState.expenseSessions.forEach { add(ActivityTimelineItem.Exp(it)) }
        if (showPhotos) photoBatches.forEach { add(ActivityTimelineItem.PhotoBatch(it)) }
        if (filter == "ALL") {
            uiState.records.filter { it.sourceSessionId == null }.forEach { add(ActivityTimelineItem.OtherRec(it)) }
        }
    }.sortedByDescending { it.timestamp }

    if (items.isEmpty()) {
        EmptyState(
            title = stringResource(Res.string.workspace_empty_records_title),
            description = stringResource(Res.string.workspace_empty_records_desc),
            primaryActionLabel = stringResource(Res.string.workspace_quick_add),
            onPrimaryAction = onQuickAdd,
        )
    } else {
        Column(modifier = Modifier.fillMaxWidth().animateContentSize()) {
            items.forEachIndexed { idx, item ->
                val nodeKind: Action3dKind
                val nodeBg: androidx.compose.ui.graphics.Color
                when (item) {
                    is ActivityTimelineItem.Fert -> {
                        nodeKind = Action3dKind.FERTILIZER
                        nodeBg = colors.successContainer
                    }
                    is ActivityTimelineItem.Spray -> {
                        nodeKind = Action3dKind.SPRAY
                        nodeBg = colors.warningContainer
                    }
                    is ActivityTimelineItem.Irr -> {
                        nodeKind = Action3dKind.IRRIGATION
                        nodeBg = colors.infoContainer
                    }
                    is ActivityTimelineItem.Exp -> {
                        nodeKind = Action3dKind.EXPENSE
                        nodeBg = colors.primaryContainer
                    }
                    is ActivityTimelineItem.PhotoBatch -> {
                        nodeKind = Action3dKind.PHOTO
                        nodeBg = colors.warningContainer
                    }
                    is ActivityTimelineItem.OtherRec -> {
                        nodeKind = if (item.r.recordType == FarmRecordType.HARVEST) Action3dKind.HARVEST else Action3dKind.EXPENSE
                        nodeBg = if (item.r.recordType == FarmRecordType.HARVEST) colors.successContainer else colors.surfaceVariant
                    }
                }

                TimelineItemShell(
                    action3dKind = nodeKind,
                    nodeBackground = nodeBg,
                    isFirst = idx == 0,
                    isLast = idx == items.lastIndex,
                ) {
                    when (item) {
                        is ActivityTimelineItem.Fert -> FertilizerRecordCard(
                            session = item.s,
                            currencyCode = uiState.currencyCode,
                            language = language,
                            onPreview = { onPreviewFertilizer(item.s) },
                            onEdit = { onEditFertilizer(item.s) },
                            onDelete = {
                                deleteTarget = item.s.id to { onEvent(FarmUiEvent.DeleteFertilizerSession(item.s.id)) }
                            },
                        )
                        is ActivityTimelineItem.Spray -> SprayRecordCard(
                            session = item.s,
                            currencyCode = uiState.currencyCode,
                            language = language,
                            onPreview = { onPreviewSpray(item.s) },
                            onEdit = { onEditSpray(item.s) },
                            onDelete = {
                                deleteTarget = item.s.id to { onEvent(FarmUiEvent.DeleteSpraySession(item.s.id)) }
                            },
                        )
                        is ActivityTimelineItem.Irr -> IrrigationRecordCard(
                            session = item.s,
                            currencyCode = uiState.currencyCode,
                            language = language,
                            onPreview = { onPreviewIrrigation(item.s) },
                            onEdit = { onEditIrrigation(item.s) },
                            onDelete = {
                                deleteTarget = item.s.id to { onEvent(FarmUiEvent.DeleteIrrigationSession(item.s.id)) }
                            },
                        )
                        is ActivityTimelineItem.Exp -> ExpenseSessionCard(
                            session = item.s,
                            scopeLabel = item.s.resolvedCategoryLabel(),
                            currencyCode = uiState.currencyCode,
                            language = language,
                            onPreview = { onPreviewExpense(item.s) },
                            onEdit = { onEditExpense(item.s) },
                            onDelete = {
                                deleteTarget = item.s.id to { onEvent(FarmUiEvent.DeleteExpenseSession(item.s.id)) }
                            },
                        )
                        is ActivityTimelineItem.PhotoBatch -> PhotoBatchTimelineCard(
                            batch = item.b,
                            language = language,
                            onClick = { viewingPhotoBatch = item.b },
                        )
                        is ActivityTimelineItem.OtherRec -> {
                            val rec = item.r
                            val kgStr = rec.harvestKg?.let { "${LocaleFormatter.formatDecimal(it, 1, language)} kg" }
                            val amountText = rec.amount?.let { LocaleFormatter.formatCurrency(it, uiState.currencyCode, language) }.orEmpty()
                            ListItemCard(
                                title = rec.title,
                                subtitle = listOfNotNull(
                                    rec.recordType.localizedLabel(),
                                    formatEpochMillisDate(rec.occurredAtEpochMs, language),
                                    kgStr,
                                    amountText.takeIf { it.isNotBlank() },
                                ).joinToString(" • "),
                            )
                        }
                    }
                }
            }
        }
    }

    if (est != null) {
        viewingPhotoBatch?.let { selectedBatch ->
            PhotoViewerDialog(
                photos = selectedBatch.photos,
                cropType = est.cropType,
                language = language,
                onDismiss = { viewingPhotoBatch = null },
                onSaveMetadata = { targetPhoto, updatedStage, updatedCat, updatedDate, updatedNotes ->
                    onEvent(
                        FarmUiEvent.SaveProgressPhoto(
                            existingId = targetPhoto.id,
                            localFilePath = targetPhoto.localFilePath,
                            photoDateEpochMs = updatedDate,
                            cropStage = updatedStage,
                            category = updatedCat,
                            notes = updatedNotes,
                            observationId = targetPhoto.observationId,
                        ),
                    )
                    viewingPhotoBatch = null
                },
                onDelete = { targetPhoto ->
                    onEvent(FarmUiEvent.DeleteProgressPhoto(targetPhoto.id))
                    val remaining = selectedBatch.photos.filterNot { it.id == targetPhoto.id }
                    viewingPhotoBatch = if (remaining.isEmpty()) null else selectedBatch.copy(cover = remaining.first(), photos = remaining)
                },
            )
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
private fun TimelineItemShell(
    action3dKind: Action3dKind,
    nodeBackground: androidx.compose.ui.graphics.Color,
    isFirst: Boolean,
    isLast: Boolean,
    content: @Composable () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val lineColor = colors.outlineVariant

    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        Column(
            modifier = Modifier.width(42.dp).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(10.dp)
                    .background(if (isFirst) colors.background.copy(alpha = 0f) else lineColor),
            )
            Surface(
                shape = CircleShape,
                color = nodeBackground,
                border = BorderStroke(1.dp, colors.outlineVariant),
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Action3dIcon(kind = action3dKind, size = 24.dp)
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(lineColor),
                )
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else spacing.md),
        ) {
            content()
        }
    }
}

@Composable
private fun PhotoBatchTimelineCard(
    batch: ProgressPhotoBatch,
    language: AppLanguage,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    val cover = batch.cover

    OutlinedCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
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
                ) {
                    StatusBadge(text = cover.cropStage.localizedLabel(), tone = StatusTone.INFO)
                    if (batch.photos.size > 1) {
                        StatusBadge(
                            text = "${batch.photos.size} ${stringResource(Res.string.overview_tab_photos)}",
                            tone = StatusTone.SUCCESS,
                        )
                    }
                }
                Text(
                    text = formatEpochMillisDate(cover.photoDateEpochMs, language),
                    style = typography.caption,
                    color = colors.onSurfaceVariant,
                )
            }
            Text(
                text = cover.category.localizedLabel(),
                style = typography.title,
                color = colors.onSurface,
            )
            if (cover.notes.isNotBlank()) {
                Text(
                    text = cover.notes,
                    style = typography.body,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                batch.photos.take(5).forEach { p ->
                    LocalCropPhoto(
                        localFilePath = p.localFilePath,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)),
                    )
                }
            }
        }
    }
}

@Composable
private fun FertilizerRecordCard(
    session: FertilizerSession,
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
private fun SprayRecordCard(
    session: SpraySession,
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

            if (session.photoUris.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    session.photoUris.take(2).forEach { path ->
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

    if (expenseRecords.isNotEmpty()) {
        val fertTotal = expenseRecords.filter { it.recordType == FarmRecordType.FERTILIZER }.sumOf { it.amount ?: 0.0 }
        val sprayTotal = expenseRecords.filter { it.recordType == FarmRecordType.SPRAY }.sumOf { it.amount ?: 0.0 }
        val irrTotal = expenseRecords.filter { it.recordType == FarmRecordType.IRRIGATION }.sumOf { it.amount ?: 0.0 }
        val otherTotal = expenseRecords.filter {
            it.recordType != FarmRecordType.FERTILIZER &&
                it.recordType != FarmRecordType.SPRAY &&
                it.recordType != FarmRecordType.IRRIGATION
        }.sumOf { it.amount ?: 0.0 }

        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)) {
                Text(
                    text = stringResource(Res.string.workspace_expense_breakdown),
                    style = AppTheme.typography.label,
                    color = AppTheme.colors.onSurfaceVariant,
                )
                if (fertTotal > 0.0) {
                    ExpenseBreakdownRow(stringResource(Res.string.rec_type_fertilizer), LocaleFormatter.formatCurrency(fertTotal, currencyCode, language))
                }
                if (sprayTotal > 0.0) {
                    ExpenseBreakdownRow(stringResource(Res.string.rec_type_spray), LocaleFormatter.formatCurrency(sprayTotal, currencyCode, language))
                }
                if (irrTotal > 0.0) {
                    ExpenseBreakdownRow(stringResource(Res.string.rec_type_irrigation), LocaleFormatter.formatCurrency(irrTotal, currencyCode, language))
                }
                if (otherTotal > 0.0) {
                    ExpenseBreakdownRow(stringResource(Res.string.rec_type_expense), LocaleFormatter.formatCurrency(otherTotal, currencyCode, language))
                }
            }
        }
    }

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
private fun ExpenseBreakdownRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = AppTheme.typography.body, color = AppTheme.colors.onSurfaceVariant)
        Text(
            text = value,
            style = AppTheme.typography.label.copy(fontWeight = FontWeight.SemiBold),
            color = AppTheme.colors.onSurface,
        )
    }
}

@Composable
private fun WorkspaceSeasonsTab(
    uiState: FarmUiState,
    language: AppLanguage,
    onEvent: (FarmUiEvent) -> Unit,
    onStartNextCycle: () -> Unit,
    onOpenComparison: () -> Unit,
) {
    val est = uiState.selectedEstablishment ?: return
    val activeCycle = uiState.selectedCycle
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography

    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            AppGlyph(kind = AppGlyphKind.INFO, size = 18.dp)
            Text(
                text = est.lifecycleStrategy.localizedLabel(),
                style = typography.body,
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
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
        val isSelected = cycle.id == uiState.selectedCycleId
        OutlinedCard(
            modifier = Modifier.fillMaxWidth().clickable { onEvent(FarmUiEvent.SelectCycle(cycle.id)) },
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
                        Text(
                            text = cycle.title,
                            style = typography.title.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            ),
                            color = if (isSelected) colors.primary else colors.onSurface,
                        )
                        StatusBadge(text = cycle.cycleKind.localizedLabel(), tone = StatusTone.INFO)
                    }
                    StatusBadge(
                        text = cycle.status.localizedLabel(),
                        tone = if (cycle.status == CycleStatus.ACTIVE) StatusTone.SUCCESS else StatusTone.INFO,
                    )
                }
                val startStr = formatEpochMillisDate(cycle.startedAtEpochMs, language)
                val dateRange = cycle.endedAtEpochMs?.let { endMs ->
                    "$startStr — ${formatEpochMillisDate(endMs, language)}"
                } ?: startStr
                Text(
                    text = dateRange,
                    style = typography.caption,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }

    val harvests = uiState.records.filter { it.recordType == FarmRecordType.HARVEST }
    SectionContainer(title = stringResource(Res.string.workspace_harvest_history)) {
        if (harvests.isEmpty()) {
            Text(
                text = stringResource(Res.string.workspace_no_harvest_yet),
                style = typography.body,
                color = colors.onSurfaceVariant,
            )
        } else {
            harvests.forEach { rec ->
                val kgStr = rec.harvestKg?.let { "${LocaleFormatter.formatDecimal(it, 1, language)} kg" }
                val revStr = rec.amount?.let { LocaleFormatter.formatCurrency(it, uiState.currencyCode, language) }
                ListItemCard(
                    title = rec.title,
                    subtitle = listOfNotNull(
                        formatEpochMillisDate(rec.occurredAtEpochMs, language),
                        kgStr,
                    ).joinToString(" • "),
                    leading = { Action3dIcon(kind = Action3dKind.HARVEST, size = 28.dp) },
                    trailing = revStr?.let { rev ->
                        {
                            Text(
                                text = rev,
                                style = typography.title,
                                color = colors.success,
                            )
                        }
                    },
                )
            }
        }
    }
}
