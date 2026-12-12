package com.suyogshejal.shetmitra.features.farm.ui

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.components.cards.FilledCard
import com.suyogshejal.shetmitra.core.design.components.cards.OutlinedCard
import com.suyogshejal.shetmitra.core.design.components.common.StatusBadge
import com.suyogshejal.shetmitra.core.design.components.common.StatusTone
import com.suyogshejal.shetmitra.core.design.components.dialogs.DestructiveConfirmationDialog
import com.suyogshejal.shetmitra.core.design.components.feedback.EmptyState
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.components.navigation.AppTopBar
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerQuantityCalculator
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerQuantityUnit
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerSession
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.LocaleFormatter
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_delete
import shetmitra.shared.generated.resources.applied_area_label
import shetmitra.shared.generated.resources.applied_date_label
import shetmitra.shared.generated.resources.cost_labour_label
import shetmitra.shared.generated.resources.cost_other_label
import shetmitra.shared.generated.resources.cost_product_label
import shetmitra.shared.generated.resources.cost_total_label
import shetmitra.shared.generated.resources.delete_session_desc
import shetmitra.shared.generated.resources.delete_session_title
import shetmitra.shared.generated.resources.farm_notes_label
import shetmitra.shared.generated.resources.fert_app_photos_label
import shetmitra.shared.generated.resources.fert_edit_action
import shetmitra.shared.generated.resources.fert_expense_section
import shetmitra.shared.generated.resources.fert_method_label
import shetmitra.shared.generated.resources.fert_preview_title
import shetmitra.shared.generated.resources.fert_product_summary_bag_fmt
import shetmitra.shared.generated.resources.fert_products_section
import shetmitra.shared.generated.resources.fert_total_mass_fmt
import shetmitra.shared.generated.resources.fert_total_row_label
import shetmitra.shared.generated.resources.fert_total_used_title
import shetmitra.shared.generated.resources.fert_total_volume_fmt
import shetmitra.shared.generated.resources.photo_preview_title
import shetmitra.shared.generated.resources.wizard_back
import shetmitra.shared.generated.resources.workspace_empty_records_title

@Composable
fun FertilizerPreviewScreen(
    uiState: FarmUiState,
    sessionId: String?,
    language: AppLanguage,
    onEdit: (FertilizerSession) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    val est = uiState.selectedEstablishment
    val cycle = uiState.selectedCycle
    val session = uiState.fertilizerSessions.firstOrNull { it.id == sessionId }

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var viewerPhotos by remember { mutableStateOf<List<String>>(emptyList()) }
    var viewerIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize().background(colors.background),
        containerColor = colors.background,
        topBar = {
            AppTopBar(
                title = stringResource(Res.string.fert_preview_title),
                onNavigateBack = onBack,
                actions = {
                    if (session != null) {
                        TextButton(
                            text = stringResource(Res.string.action_delete),
                            onClick = { showDeleteConfirm = true },
                        )
                    }
                },
            )
        },
        bottomBar = {
            if (session != null) {
                Surface(color = colors.surface, shadowElevation = 6.dp) {
                    CenteredMaxWidthContainer(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.lg, vertical = spacing.md),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                text = stringResource(Res.string.wizard_back),
                                onClick = onBack,
                                modifier = Modifier.weight(0.9f),
                            )
                            PrimaryButton(
                                text = stringResource(Res.string.fert_edit_action),
                                onClick = { onEdit(session) },
                                modifier = Modifier.weight(1.4f),
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        CenteredMaxWidthContainer(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (session == null) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(spacing.lg),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyState(
                        title = stringResource(Res.string.workspace_empty_records_title),
                        description = "",
                        primaryActionLabel = stringResource(Res.string.wizard_back),
                        onPrimaryAction = onBack,
                    )
                }
            } else {
                val unitLabels = FertilizerQuantityUnit.entries.associateWith { it.localizedLabel() }
                val totalSummary = FertilizerQuantityCalculator.summarize(session.products)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = spacing.md, vertical = spacing.sm)
                        .animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    // 1. Hero Summary Card
                    FilledCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            if (est != null && cycle != null) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    StatusBadge(text = est.resolvedDisplayName(), tone = StatusTone.SUCCESS)
                                    StatusBadge(text = cycle.title, tone = StatusTone.INFO)
                                }
                            }
                            Text(
                                text = formatEpochMillisDate(session.appliedAtEpochMs, language),
                                style = typography.headline,
                                color = colors.onSurface,
                            )
                            Text(
                                text = stringResource(Res.string.applied_date_label),
                                style = typography.caption,
                                color = colors.onSurfaceVariant,
                            )
                            HorizontalDivider(color = colors.outlineVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            ) {
                                PreviewStatItem(
                                    label = stringResource(Res.string.applied_area_label),
                                    value = "${LocaleFormatter.formatDecimal(session.appliedArea, 2, language)} ${session.areaUnit.localizedLabel()}",
                                    modifier = Modifier.weight(1f),
                                )
                                PreviewStatItem(
                                    label = stringResource(Res.string.fert_method_label),
                                    value = session.applicationMethod.localizedLabel(),
                                    modifier = Modifier.weight(1f),
                                )
                                PreviewStatItem(
                                    label = stringResource(Res.string.cost_total_label),
                                    value = session.totalExpense?.let { LocaleFormatter.formatCurrency(it, "INR", language) } ?: "—",
                                    highlight = session.totalExpense != null,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    // 2. Products Breakdown
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            Text(
                                text = stringResource(Res.string.fert_products_section),
                                style = typography.title,
                                color = colors.onSurface,
                            )
                            session.products.forEachIndexed { idx, prod ->
                                if (idx > 0) {
                                    HorizontalDivider(color = colors.outlineVariant)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (prod.photoUri != null) {
                                        LocalCropPhoto(
                                            localFilePath = prod.photoUri,
                                            contentDescription = prod.productName,
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(AppTheme.shapes.smallControl)
                                                .clickable {
                                                    viewerPhotos = listOf(prod.photoUri)
                                                    viewerIndex = 0
                                                },
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        @OptIn(ExperimentalLayoutApi::class)
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Text(
                                                text = prod.productName,
                                                style = typography.title,
                                                color = colors.onSurface,
                                            )
                                            StatusBadge(
                                                text = prod.fertilizerType.localizedLabel(),
                                                tone = StatusTone.INFO,
                                            )
                                        }
                                        val qtyLabel = when (prod.quantityUnit) {
                                            FertilizerQuantityUnit.BAG -> {
                                                val bagWeight = prod.bagWeightKg ?: FertilizerQuantityCalculator.DEFAULT_BAG_WEIGHT_KG
                                                val base = stringResource(
                                                    Res.string.fert_product_summary_bag_fmt,
                                                    LocaleFormatter.formatDecimal(prod.quantity, 1, language),
                                                    LocaleFormatter.formatDecimal(bagWeight, 0, language),
                                                )
                                                val totalKg = prod.quantity * bagWeight
                                                "$base • ${LocaleFormatter.formatDecimal(totalKg, 1, language)} ${unitLabels[FertilizerQuantityUnit.KG].orEmpty()}"
                                            }
                                            FertilizerQuantityUnit.QUINTAL -> {
                                                "${LocaleFormatter.formatDecimal(prod.quantity, 1, language)} ${unitLabels[prod.quantityUnit].orEmpty()} • ${LocaleFormatter.formatDecimal(prod.quantity * 100.0, 1, language)} ${unitLabels[FertilizerQuantityUnit.KG].orEmpty()}"
                                            }
                                            FertilizerQuantityUnit.OTHER -> {
                                                "${LocaleFormatter.formatDecimal(prod.quantity, 1, language)} ${prod.customUnitLabel.ifBlank { unitLabels[prod.quantityUnit].orEmpty() }}"
                                            }
                                            else -> {
                                                "${LocaleFormatter.formatDecimal(prod.quantity, 1, language)} ${unitLabels[prod.quantityUnit].orEmpty()}"
                                            }
                                        }
                                        Text(
                                            text = qtyLabel,
                                            style = typography.body,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                    prod.productCost?.let { cost ->
                                        Text(
                                            text = LocaleFormatter.formatCurrency(cost, "INR", language),
                                            style = typography.title,
                                            color = colors.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Total Fertilizer Used (Unit-wise)
                    if (totalSummary.totalMassKg != null || totalSummary.totalVolumeLiters != null || totalSummary.otherTotalsByUnit.isNotEmpty()) {
                        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                                Text(
                                    text = stringResource(Res.string.fert_total_used_title),
                                    style = typography.title,
                                    color = colors.onSurface,
                                )
                                if (totalSummary.totalMassKg != null && totalSummary.totalMassQuintals != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.fert_total_row_label),
                                            style = typography.body,
                                            color = colors.onSurfaceVariant,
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
                                            style = typography.body,
                                            color = colors.onSurfaceVariant,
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
                                        Text(
                                            text = stringResource(Res.string.fert_total_row_label),
                                            style = typography.body,
                                            color = colors.onSurfaceVariant,
                                        )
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

                    // 4. Expense Breakdown
                    if (session.productCostTotal != null || session.labourCost != null || session.otherCost != null || session.totalExpense != null) {
                        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                                Text(
                                    text = stringResource(Res.string.fert_expense_section),
                                    style = typography.title,
                                    color = colors.onSurface,
                                )
                                session.productCostTotal?.let {
                                    ExpenseRow(
                                        label = stringResource(Res.string.cost_product_label),
                                        amount = LocaleFormatter.formatCurrency(it, "INR", language),
                                    )
                                }
                                session.labourCost?.let {
                                    ExpenseRow(
                                        label = stringResource(Res.string.cost_labour_label),
                                        amount = LocaleFormatter.formatCurrency(it, "INR", language),
                                    )
                                }
                                session.otherCost?.let {
                                    ExpenseRow(
                                        label = stringResource(Res.string.cost_other_label),
                                        amount = LocaleFormatter.formatCurrency(it, "INR", language),
                                    )
                                }
                                session.totalExpense?.let {
                                    HorizontalDivider(color = colors.outlineVariant)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.cost_total_label),
                                            style = typography.title,
                                            color = colors.onSurface,
                                        )
                                        Text(
                                            text = LocaleFormatter.formatCurrency(it, "INR", language),
                                            style = typography.title,
                                            color = colors.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Attached Photos
                    val appPhotos = session.photoUris
                    if (appPhotos.isNotEmpty()) {
                        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                                Text(
                                    text = stringResource(Res.string.fert_app_photos_label),
                                    style = typography.title,
                                    color = colors.onSurface,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                ) {
                                    appPhotos.forEachIndexed { idx, path ->
                                        LocalCropPhoto(
                                            localFilePath = path,
                                            contentDescription = stringResource(Res.string.photo_preview_title),
                                            modifier = Modifier
                                                .size(104.dp)
                                                .clip(AppTheme.shapes.smallControl)
                                                .clickable {
                                                    viewerPhotos = appPhotos
                                                    viewerIndex = idx
                                                },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 6. Notes
                    if (session.notes.isNotBlank()) {
                        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                                Text(
                                    text = stringResource(Res.string.farm_notes_label),
                                    style = typography.title,
                                    color = colors.onSurface,
                                )
                                Text(
                                    text = session.notes,
                                    style = typography.body,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.md))
                }
            }
        }
    }

    if (showDeleteConfirm && session != null) {
        DestructiveConfirmationDialog(
            title = stringResource(Res.string.delete_session_title),
            description = stringResource(Res.string.delete_session_desc),
            onConfirm = {
                showDeleteConfirm = false
                onDelete(session.id)
                onBack()
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }

    if (viewerPhotos.isNotEmpty()) {
        val safeIdx = viewerIndex.coerceIn(0, viewerPhotos.lastIndex)
        Dialog(
            onDismissRequest = { viewerPhotos = emptyList() },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.onSurface.copy(alpha = 0.94f))
                    .padding(spacing.lg),
            ) {
                LocalCropPhoto(
                    localFilePath = viewerPhotos[safeIdx],
                    contentDescription = stringResource(Res.string.photo_preview_title),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 56.dp),
                )
                Surface(
                    onClick = { viewerPhotos = emptyList() },
                    shape = CircleShape,
                    color = colors.surface,
                    modifier = Modifier.align(Alignment.TopEnd).size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppGlyph(
                            kind = AppGlyphKind.CLOSE,
                            size = 20.dp,
                            contentDescription = stringResource(Res.string.wizard_back),
                        )
                    }
                }
                if (viewerPhotos.size > 1) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = spacing.md),
                        horizontalArrangement = Arrangement.spacedBy(spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = { if (safeIdx > 0) viewerIndex = safeIdx - 1 },
                            shape = CircleShape,
                            color = colors.surface.copy(alpha = if (safeIdx > 0) 1f else 0.4f),
                            modifier = Modifier.size(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                AppGlyph(kind = AppGlyphKind.ARROW_BACK, size = 20.dp)
                            }
                        }
                        Surface(
                            shape = AppTheme.shapes.smallControl,
                            color = colors.surface,
                        ) {
                            Text(
                                text = "${safeIdx + 1} / ${viewerPhotos.size}",
                                style = typography.label,
                                color = colors.onSurface,
                                modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.xs),
                            )
                        }
                        Surface(
                            onClick = { if (safeIdx < viewerPhotos.lastIndex) viewerIndex = safeIdx + 1 },
                            shape = CircleShape,
                            color = colors.surface.copy(alpha = if (safeIdx < viewerPhotos.lastIndex) 1f else 0.4f),
                            modifier = Modifier.size(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                AppGlyph(kind = AppGlyphKind.CHEVRON_RIGHT, size = 20.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewStatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = label, style = typography.caption, color = colors.onSurfaceVariant)
        Text(
            text = value,
            style = typography.label,
            color = if (highlight) colors.primary else colors.onSurface,
        )
    }
}

@Composable
private fun ExpenseRow(
    label: String,
    amount: String,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = typography.body, color = colors.onSurfaceVariant)
        Text(text = amount, style = typography.label, color = colors.onSurface)
    }
}
