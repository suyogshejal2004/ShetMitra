package com.suyogshejal.shetmitra.features.farm.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.cards.InformationCard
import com.suyogshejal.shetmitra.core.design.components.cards.ListItemCard
import com.suyogshejal.shetmitra.core.design.components.cards.OutlinedCard
import com.suyogshejal.shetmitra.core.design.components.cards.SectionContainer
import com.suyogshejal.shetmitra.core.design.components.feedback.WarningMessage
import com.suyogshejal.shetmitra.core.design.components.navigation.AppTopBar
import com.suyogshejal.shetmitra.core.design.components.selection.FilterChip
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.features.farm.domain.ComparisonIncompatibilityReason
import com.suyogshejal.shetmitra.features.farm.domain.ComparisonResult
import com.suyogshejal.shetmitra.features.farm.domain.SeasonMetrics
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.LocaleFormatter
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.compare_incompatible_area
import shetmitra.shared.generated.resources.compare_incompatible_count
import shetmitra.shared.generated.resources.compare_incompatible_crops
import shetmitra.shared.generated.resources.compare_incompatible_sugarcane
import shetmitra.shared.generated.resources.compare_metric_avg_price
import shetmitra.shared.generated.resources.compare_metric_cost_acre
import shetmitra.shared.generated.resources.compare_metric_expense
import shetmitra.shared.generated.resources.compare_metric_fertilizer
import shetmitra.shared.generated.resources.compare_metric_labour
import shetmitra.shared.generated.resources.compare_metric_profit
import shetmitra.shared.generated.resources.compare_metric_revenue
import shetmitra.shared.generated.resources.compare_metric_spray
import shetmitra.shared.generated.resources.compare_metric_yield
import shetmitra.shared.generated.resources.compare_metric_yield_acre
import shetmitra.shared.generated.resources.compare_missing_data
import shetmitra.shared.generated.resources.compare_missing_notice
import shetmitra.shared.generated.resources.compare_select_hint
import shetmitra.shared.generated.resources.compare_title
import shetmitra.shared.generated.resources.workspace_compare_seasons

@Composable
fun SeasonComparisonScreen(
    uiState: FarmUiState,
    language: AppLanguage,
    onEvent: (FarmUiEvent) -> Unit,
    onOpenCycleRecords: (String) -> Unit,
    onBack: () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography

    Scaffold(
        modifier = Modifier.fillMaxSize().background(colors.background).safeContentPadding(),
        containerColor = colors.background,
        topBar = {
            AppTopBar(
                title = stringResource(Res.string.compare_title),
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
                Text(
                    text = stringResource(Res.string.compare_select_hint),
                    style = typography.body,
                    color = colors.onSurfaceVariant,
                )

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    uiState.cycles.forEach { cycle ->
                        FilterChip(
                            label = cycle.title,
                            selected = cycle.id in uiState.comparisonSelectedCycleIds,
                            onClick = { onEvent(FarmUiEvent.ToggleComparisonCycle(cycle.id)) },
                        )
                    }
                }

                PrimaryButton(
                    text = stringResource(Res.string.workspace_compare_seasons),
                    onClick = { onEvent(FarmUiEvent.RunComparison) },
                    fullWidth = true,
                )

                when (val result = uiState.comparisonResult) {
                    is ComparisonResult.Incompatible -> {
                        val msg = when (result.reason) {
                            ComparisonIncompatibilityReason.FEWER_THAN_TWO_CYCLES ->
                                stringResource(Res.string.compare_incompatible_count)
                            ComparisonIncompatibilityReason.MIXED_CROP_TYPES ->
                                stringResource(Res.string.compare_incompatible_crops)
                            ComparisonIncompatibilityReason.MIXED_SUGARCANE_PLANT_AND_RATOON ->
                                stringResource(Res.string.compare_incompatible_sugarcane)
                            ComparisonIncompatibilityReason.MISSING_CULTIVATION_AREA ->
                                stringResource(Res.string.compare_incompatible_area)
                        }
                        WarningMessage(message = msg)
                    }
                    is ComparisonResult.Ready -> {
                        ComparisonBarChart(seasons = result.seasons, language = language)
                        result.seasons.forEach { season ->
                            SeasonMetricsCard(
                                season = season,
                                language = language,
                                onClick = { onOpenCycleRecords(season.cycle.id) },
                            )
                        }
                    }
                    null -> Unit
                }
            }
        }
    }
}

@Composable
private fun ComparisonBarChart(
    seasons: List<SeasonMetrics>,
    language: AppLanguage,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    val maxVal = seasons.flatMap { listOfNotNull(it.totalExpense, it.totalRevenue) }
        .maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
    val missingText = stringResource(Res.string.compare_missing_data)

    SectionContainer(title = stringResource(Res.string.compare_metric_revenue) + " / " + stringResource(Res.string.compare_metric_expense)) {
        seasons.forEach { season ->
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(text = season.cycle.title, style = typography.label, color = colors.onSurface)
                val expenseFraction = ((season.totalExpense ?: 0.0) / maxVal).toFloat().coerceIn(0f, 1f)
                val revenueFraction = ((season.totalRevenue ?: 0.0) / maxVal).toFloat().coerceIn(0f, 1f)

                Text(
                    text = "${stringResource(Res.string.compare_metric_expense)}: " +
                        (season.totalExpense?.let { LocaleFormatter.formatCurrency(it, "INR", language) } ?: missingText),
                    style = typography.caption,
                    color = colors.onSurfaceVariant,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(AppTheme.shapes.smallControl)
                        .background(colors.surfaceVariant),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(expenseFraction)
                            .height(10.dp)
                            .background(colors.secondary),
                    )
                }

                Text(
                    text = "${stringResource(Res.string.compare_metric_revenue)}: " +
                        (season.totalRevenue?.let { LocaleFormatter.formatCurrency(it, "INR", language) } ?: missingText),
                    style = typography.caption,
                    color = colors.onSurfaceVariant,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(AppTheme.shapes.smallControl)
                        .background(colors.surfaceVariant),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(revenueFraction)
                            .height(10.dp)
                            .background(colors.primary),
                    )
                }
            }
        }
    }
}

@Composable
private fun SeasonMetricsCard(
    season: SeasonMetrics,
    language: AppLanguage,
    onClick: () -> Unit,
) {
    val spacing = AppTheme.spacing
    val missing = stringResource(Res.string.compare_missing_data)

    fun fmtCurrency(v: Double?): String = v?.let { LocaleFormatter.formatCurrency(it, "INR", language) } ?: missing
    fun fmtDecimal(v: Double?): String = v?.let { LocaleFormatter.formatDecimal(it, 1, language) } ?: missing

    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            ListItemCard(
                title = season.cycle.title,
                subtitle = "${season.cycle.status.localizedLabel()} • ${LocaleFormatter.formatDecimal(season.cultivationAcres, 2, language)} ac",
                onClick = onClick,
            )
            if (season.missingMetricsCount > 0) {
                InformationCard(
                    title = season.cycle.title,
                    description = stringResource(Res.string.compare_missing_notice, season.missingMetricsCount),
                )
            }
            MetricRow(stringResource(Res.string.compare_metric_expense), fmtCurrency(season.totalExpense))
            MetricRow(stringResource(Res.string.compare_metric_cost_acre), fmtCurrency(season.costPerAcre))
            MetricRow(stringResource(Res.string.compare_metric_yield), fmtDecimal(season.totalHarvestKg))
            MetricRow(stringResource(Res.string.compare_metric_yield_acre), fmtDecimal(season.yieldPerAcreKg))
            MetricRow(stringResource(Res.string.compare_metric_revenue), fmtCurrency(season.totalRevenue))
            MetricRow(stringResource(Res.string.compare_metric_avg_price), fmtCurrency(season.avgSellingPricePerKg))
            MetricRow(stringResource(Res.string.compare_metric_profit), fmtCurrency(season.netProfitOrLoss))
            MetricRow(stringResource(Res.string.compare_metric_labour), fmtCurrency(season.labourCost))
            MetricRow(stringResource(Res.string.compare_metric_fertilizer), fmtCurrency(season.fertilizerCost))
            MetricRow(stringResource(Res.string.compare_metric_spray), fmtCurrency(season.sprayCost))
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = AppTheme.typography.body, color = AppTheme.colors.onSurfaceVariant)
        Text(text = value, style = AppTheme.typography.label, color = AppTheme.colors.onSurface)
    }
}
