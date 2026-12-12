package com.suyogshejal.shetmitra.features.farm.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.components.cards.OutlinedCard
import com.suyogshejal.shetmitra.core.design.components.common.StatusBadge
import com.suyogshejal.shetmitra.core.design.components.common.StatusTone
import com.suyogshejal.shetmitra.core.design.components.feedback.ErrorMessage
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.components.inputs.AppNumberField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextField
import com.suyogshejal.shetmitra.core.design.components.selection.FilterChip
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.features.farm.domain.AreaUnit
import com.suyogshejal.shetmitra.features.farm.domain.CropCatalog
import com.suyogshejal.shetmitra.features.farm.domain.CropEstablishment
import com.suyogshejal.shetmitra.features.farm.domain.CropVisualKind
import com.suyogshejal.shetmitra.features.farm.domain.EstablishmentStatus
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.LocaleFormatter
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.expense_history_title
import shetmitra.shared.generated.resources.farm_area_label
import shetmitra.shared.generated.resources.farm_location_label
import shetmitra.shared.generated.resources.farm_name_label
import shetmitra.shared.generated.resources.farm_save_cta
import shetmitra.shared.generated.resources.home_active_crops
import shetmitra.shared.generated.resources.home_active_cycles
import shetmitra.shared.generated.resources.home_add_first_crop
import shetmitra.shared.generated.resources.home_default_farm_name
import shetmitra.shared.generated.resources.home_empty_crops_desc
import shetmitra.shared.generated.resources.home_empty_crops_title
import shetmitra.shared.generated.resources.home_farm_setup_cta
import shetmitra.shared.generated.resources.home_planted_area
import shetmitra.shared.generated.resources.home_setup_desc
import shetmitra.shared.generated.resources.home_setup_skip
import shetmitra.shared.generated.resources.home_setup_title
import shetmitra.shared.generated.resources.home_your_crops

@Composable
fun CropEstablishment.resolvedDisplayName(): String {
    if (cropName.isNotBlank()) return cropName
    val item = CropCatalog.findById(cropCatalogId)
    if (item?.nameRes != null) return stringResource(item.nameRes)
    return cropType.localizedLabel()
}

@Composable
fun FarmHomeBody(
    uiState: FarmUiState,
    ownerUid: String?,
    language: AppLanguage,
    onEvent: (FarmUiEvent) -> Unit,
    onStartAddCrop: () -> Unit,
    onOpenFarmDetail: (String) -> Unit,
    onOpenWorkspace: (String) -> Unit,
    onOpenExpenses: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography

    val selectedFarm = uiState.selectedFarm
    val activeCrops = uiState.establishments.filter { it.status == EstablishmentStatus.ACTIVE }
    val totalPlantedAcres = activeCrops.sumOf { it.areaUnit.toAcres(it.cultivationArea) }

    CenteredMaxWidthContainer(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.lg),
        ) {
            uiState.error?.let { ErrorMessage(message = it.localizedText()) }

            // Progressive Post-Login Farm Setup when no farms exist yet
            if (uiState.farms.isEmpty() && !uiState.farmSetupSkipped) {
                ProgressiveFarmSetupCard(
                    ownerUid = ownerUid,
                    isSubmitting = uiState.isSubmitting,
                    onSave = { name, location, area, unit ->
                        onEvent(
                            FarmUiEvent.SaveFarm(
                                ownerUid = ownerUid,
                                name = name,
                                location = location,
                                totalArea = area,
                                areaUnit = unit,
                            ),
                        )
                    },
                    onSkip = { onEvent(FarmUiEvent.SkipFarmSetup) },
                )
            } else if (selectedFarm != null) {
                // Compact Farm Selector / Header
                if (uiState.farms.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        uiState.farms.forEach { farm ->
                            FilterChip(
                                label = farm.name,
                                selected = farm.id == selectedFarm.id,
                                onClick = { onEvent(FarmUiEvent.SelectFarm(farm.id)) },
                            )
                        }
                    }
                }

                Surface(
                    shape = AppTheme.shapes.card,
                    color = colors.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(AppTheme.shapes.card)
                        .clickable { onOpenFarmDetail(selectedFarm.id) },
                ) {
                    Row(
                        modifier = Modifier.padding(spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                            Text(text = selectedFarm.name, style = typography.title, color = colors.onSurface)
                            val areaLabel = "${LocaleFormatter.formatDecimal(selectedFarm.totalArea, 1, language)} ${selectedFarm.areaUnit.localizedLabel()}"
                            val subtitle = if (selectedFarm.location.isBlank()) areaLabel else "${selectedFarm.location} • $areaLabel"
                            Text(text = subtitle, style = typography.body, color = colors.onSurfaceVariant)
                        }
                        AppGlyph(kind = AppGlyphKind.CHEVRON_RIGHT)
                    }
                }
            }

            // At-a-glance Farm Metrics Strip
            Surface(
                shape = AppTheme.shapes.card,
                color = colors.surface,
                border = BorderStroke(1.dp, colors.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(spacing.md),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    HomeStatCell(
                        label = stringResource(Res.string.home_active_crops),
                        value = activeCrops.size.toString(),
                        modifier = Modifier.weight(1f),
                    )
                    HomeStatCell(
                        label = stringResource(Res.string.home_active_cycles),
                        value = activeCrops.size.toString(),
                        modifier = Modifier.weight(1f),
                    )
                    HomeStatCell(
                        label = stringResource(Res.string.home_planted_area),
                        value = "${LocaleFormatter.formatDecimal(totalPlantedAcres, 1, language)} ${AreaUnit.ACRE.localizedLabel()}",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            if (selectedFarm != null) {
                val farmExpTotal = uiState.farmExpenseSessions.sumOf { it.amount }
                Surface(
                    shape = AppTheme.shapes.card,
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(AppTheme.shapes.card)
                        .clickable { onOpenExpenses() },
                ) {
                    Row(
                        modifier = Modifier.padding(spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            modifier = Modifier.weight(1f),
                        ) {
                            AppGlyph(kind = AppGlyphKind.RECORDS, size = 20.dp)
                            Text(
                                text = stringResource(Res.string.expense_history_title),
                                style = typography.title,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        ) {
                            Text(
                                text = LocaleFormatter.formatCurrency(farmExpTotal, uiState.currencyCode, language),
                                style = typography.label,
                                color = colors.primary,
                            )
                            AppGlyph(kind = AppGlyphKind.CHEVRON_RIGHT)
                        }
                    }
                }
            }

            // Crops List or Farmer-Friendly Empty State
            if (uiState.establishments.isEmpty()) {
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(spacing.md),
                    ) {
                        CropArtwork(
                            kind = CropVisualKind.CUSTOM,
                            modifier = Modifier.size(88.dp),
                            shape = AppTheme.shapes.card,
                        )
                        Text(
                            text = stringResource(Res.string.home_empty_crops_title),
                            style = typography.headline,
                            color = colors.onSurface,
                        )
                        Text(
                            text = stringResource(Res.string.home_empty_crops_desc),
                            style = typography.body,
                            color = colors.onSurfaceVariant,
                        )
                        PrimaryButton(
                            text = stringResource(Res.string.home_add_first_crop),
                            onClick = onStartAddCrop,
                            fullWidth = true,
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.home_your_crops),
                        style = typography.title,
                        color = colors.onBackground,
                    )
                    TextButton(
                        text = stringResource(Res.string.home_add_first_crop),
                        onClick = onStartAddCrop,
                    )
                }

                uiState.establishments.forEach { est ->
                    val cropTitle = est.resolvedDisplayName()
                    val visualKind = CropCatalog.visualKindFor(est.cropCatalogId, est.cropType)
                    val areaText = "${LocaleFormatter.formatDecimal(est.cultivationArea, 2, language)} ${est.areaUnit.localizedLabel()}"
                    val subtitle = if (est.variety.isBlank()) areaText else "${est.variety} • $areaText"

                    Surface(
                        shape = AppTheme.shapes.card,
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(AppTheme.shapes.card)
                            .clickable {
                                onEvent(FarmUiEvent.SelectEstablishment(est.id))
                                onOpenWorkspace(est.id)
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.md),
                        ) {
                            CropArtwork(
                                kind = visualKind,
                                imageRes = CropCatalog.imageResFor(est.cropCatalogId, est.cropType),
                                contentDescription = cropTitle,
                                modifier = Modifier.size(56.dp),
                                shape = AppTheme.shapes.smallControl,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(spacing.xxs),
                            ) {
                                Text(
                                    text = cropTitle,
                                    style = typography.title,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = subtitle,
                                    style = typography.body,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            StatusBadge(
                                text = est.status.name,
                                tone = if (est.status == EstablishmentStatus.ACTIVE) StatusTone.SUCCESS else StatusTone.INFO,
                            )
                            AppGlyph(kind = AppGlyphKind.CHEVRON_RIGHT)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xxs),
    ) {
        Text(
            text = value,
            style = AppTheme.typography.title,
            color = AppTheme.colors.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = AppTheme.typography.caption,
            color = AppTheme.colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ProgressiveFarmSetupCard(
    ownerUid: String?,
    isSubmitting: Boolean,
    onSave: (name: String, location: String, area: Double, unit: AreaUnit) -> Unit,
    onSkip: () -> Unit,
) {
    val defaultName = stringResource(Res.string.home_default_farm_name)
    var name by remember(defaultName) { mutableStateOf(defaultName) }
    var areaText by remember { mutableStateOf("5") }
    var unit by remember { mutableStateOf(AreaUnit.ACRE) }
    var location by remember { mutableStateOf("") }
    val spacing = AppTheme.spacing
    val colors = AppTheme.colors
    val typography = AppTheme.typography

    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            Text(text = stringResource(Res.string.home_setup_title), style = typography.title, color = colors.onSurface)
            Text(text = stringResource(Res.string.home_setup_desc), style = typography.body, color = colors.onSurfaceVariant)

            AppTextField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(Res.string.farm_name_label),
            )
            AppNumberField(
                value = areaText,
                onValueChange = { areaText = it },
                label = stringResource(Res.string.farm_area_label),
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                AreaUnit.entries.forEach { u ->
                    FilterChip(label = u.localizedLabel(), selected = unit == u, onClick = { unit = u })
                }
            }
            AppTextField(
                value = location,
                onValueChange = { location = it },
                label = stringResource(Res.string.farm_location_label),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                OutlinedButton(
                    text = stringResource(Res.string.home_setup_skip),
                    onClick = onSkip,
                    modifier = Modifier.weight(1f),
                )
                PrimaryButton(
                    text = stringResource(Res.string.farm_save_cta),
                    onClick = {
                        val area = (areaText.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.1)
                        onSave(name.ifBlank { defaultName }, location, area, unit)
                    },
                    loading = isSubmitting,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
