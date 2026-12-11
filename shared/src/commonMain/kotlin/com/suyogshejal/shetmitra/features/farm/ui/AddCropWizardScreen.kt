package com.suyogshejal.shetmitra.features.farm.ui

import androidx.compose.animation.AnimatedContent
import com.suyogshejal.shetmitra.core.navigation.PlatformBackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.components.cards.OutlinedCard
import com.suyogshejal.shetmitra.core.design.components.common.StatusBadge
import com.suyogshejal.shetmitra.core.design.components.common.StatusTone
import com.suyogshejal.shetmitra.core.design.components.dialogs.ConfirmationDialog
import com.suyogshejal.shetmitra.core.design.components.feedback.ErrorMessage
import com.suyogshejal.shetmitra.core.design.components.feedback.SuccessMessage
import com.suyogshejal.shetmitra.core.design.components.feedback.WarningMessage
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.components.inputs.AppDatePickerField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppNumberField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextField
import com.suyogshejal.shetmitra.core.design.components.selection.FilterChip
import com.suyogshejal.shetmitra.core.design.layout.AdaptiveGrid
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.features.farm.domain.AreaUnit
import com.suyogshejal.shetmitra.features.farm.domain.CropCatalog
import com.suyogshejal.shetmitra.features.farm.domain.CropCatalogItem
import com.suyogshejal.shetmitra.features.farm.domain.CropType
import com.suyogshejal.shetmitra.features.farm.domain.CropVisualKind
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.LocaleFormatter
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_cancel
import shetmitra.shared.generated.resources.crop_area_label
import shetmitra.shared.generated.resources.crop_initial_cycle_bahar
import shetmitra.shared.generated.resources.crop_initial_cycle_plant
import shetmitra.shared.generated.resources.crop_initial_cycle_season
import shetmitra.shared.generated.resources.crop_type_label
import shetmitra.shared.generated.resources.crop_variety_label
import shetmitra.shared.generated.resources.date_day
import shetmitra.shared.generated.resources.date_month
import shetmitra.shared.generated.resources.date_year
import shetmitra.shared.generated.resources.home_default_farm_name
import shetmitra.shared.generated.resources.home_default_plot_name
import shetmitra.shared.generated.resources.wizard_all_crops
import shetmitra.shared.generated.resources.wizard_all_varieties
import shetmitra.shared.generated.resources.wizard_approx_days
import shetmitra.shared.generated.resources.wizard_area_exceeds_farm_warning
import shetmitra.shared.generated.resources.wizard_area_positive_error
import shetmitra.shared.generated.resources.wizard_back
import shetmitra.shared.generated.resources.wizard_back_home
import shetmitra.shared.generated.resources.wizard_change
import shetmitra.shared.generated.resources.wizard_confirm_save
import shetmitra.shared.generated.resources.wizard_crops_count
import shetmitra.shared.generated.resources.wizard_custom_crop_hint
import shetmitra.shared.generated.resources.wizard_custom_variety_hint
import shetmitra.shared.generated.resources.wizard_discard_confirm
import shetmitra.shared.generated.resources.wizard_discard_desc
import shetmitra.shared.generated.resources.wizard_discard_title
import shetmitra.shared.generated.resources.wizard_edit
import shetmitra.shared.generated.resources.wizard_initial_cycle_label
import shetmitra.shared.generated.resources.wizard_keep_editing
import shetmitra.shared.generated.resources.wizard_new_crop_step
import shetmitra.shared.generated.resources.wizard_next
import shetmitra.shared.generated.resources.wizard_not_specified
import shetmitra.shared.generated.resources.wizard_open_workspace
import shetmitra.shared.generated.resources.wizard_other_crop
import shetmitra.shared.generated.resources.wizard_other_variety
import shetmitra.shared.generated.resources.wizard_planting_date
import shetmitra.shared.generated.resources.wizard_popular_crops
import shetmitra.shared.generated.resources.wizard_popular_subtitle
import shetmitra.shared.generated.resources.wizard_popular_varieties
import shetmitra.shared.generated.resources.wizard_review_hint
import shetmitra.shared.generated.resources.wizard_search_crop
import shetmitra.shared.generated.resources.wizard_search_variety
import shetmitra.shared.generated.resources.wizard_selected_crop
import shetmitra.shared.generated.resources.wizard_step1_title
import shetmitra.shared.generated.resources.wizard_step2_title
import shetmitra.shared.generated.resources.wizard_step3_title
import shetmitra.shared.generated.resources.wizard_step4_title
import shetmitra.shared.generated.resources.wizard_step5_title
import shetmitra.shared.generated.resources.wizard_success_desc
import shetmitra.shared.generated.resources.wizard_success_title
import shetmitra.shared.generated.resources.wizard_varieties_count
import shetmitra.shared.generated.resources.wizard_variety_optional_note

@Composable
fun AddCropWizardScreen(
    uiState: FarmUiState,
    ownerUid: String?,
    language: AppLanguage,
    onEvent: (FarmUiEvent) -> Unit,
    onOpenWorkspace: (String) -> Unit,
    onClose: () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography

    var step by remember { mutableIntStateOf(1) }
    var cropSearch by remember { mutableStateOf("") }
    var selectedCatalogItem by remember { mutableStateOf<CropCatalogItem?>(CropCatalog.items.firstOrNull()) }
    var isOtherCropSelected by remember { mutableStateOf(false) }
    var customCropName by remember { mutableStateOf("") }

    var varietySearch by remember { mutableStateOf("") }
    var selectedVariety by remember { mutableStateOf<String?>(null) }
    var isOtherVarietySelected by remember { mutableStateOf(false) }
    var customVarietyName by remember { mutableStateOf("") }

    var areaText by remember { mutableStateOf("") }
    var areaUnit by remember { mutableStateOf(uiState.selectedFarm?.areaUnit ?: AreaUnit.ACRE) }
    var plantedDateMillis by remember {
        mutableLongStateOf(
            @OptIn(kotlin.time.ExperimentalTime::class)
            kotlin.time.Clock.System.now().toEpochMilliseconds(),
        )
    }
    var areaValidationError by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val defaultFarmName = stringResource(Res.string.home_default_farm_name)
    val defaultPlotName = stringResource(Res.string.home_default_plot_name)
    val defaultBahar = stringResource(Res.string.crop_initial_cycle_bahar)
    val defaultPlant = stringResource(Res.string.crop_initial_cycle_plant)
    val defaultSeason = stringResource(Res.string.crop_initial_cycle_season)

    LaunchedEffect(uiState.wizardSavedEstablishmentId) {
        if (uiState.wizardSavedEstablishmentId != null) {
            step = 5
        }
    }

    LaunchedEffect(selectedCatalogItem?.id, isOtherCropSelected) {
        val key = if (isOtherCropSelected) "custom" else selectedCatalogItem?.id.orEmpty()
        if (key.isNotEmpty()) {
            onEvent(FarmUiEvent.LoadCustomVarieties(key))
        }
    }

    val localizedNames = CropCatalog.items.associate { item ->
        item.id to (item.nameRes?.let { stringResource(it) } ?: item.englishName)
    }

    val resolvedCropName = when {
        isOtherCropSelected -> customCropName.trim()
        selectedCatalogItem != null -> localizedNames[selectedCatalogItem!!.id] ?: selectedCatalogItem!!.englishName
        else -> ""
    }
    val resolvedCropType = if (isOtherCropSelected) CropType.OTHER else (selectedCatalogItem?.cropType ?: CropType.OTHER)
    val resolvedCatalogId = if (isOtherCropSelected) "custom_${customCropName.trim().lowercase()}" else (selectedCatalogItem?.id ?: "other")
    val resolvedVisualKind = if (isOtherCropSelected) CropVisualKind.CUSTOM else (selectedCatalogItem?.visualKind ?: CropVisualKind.CUSTOM)
    val resolvedImageRes = if (isOtherCropSelected) null else selectedCatalogItem?.imageRes
    val resolvedVariety = if (isOtherVarietySelected) customVarietyName.trim() else selectedVariety.orEmpty()

    val hasUnsavedInput = areaText.isNotBlank() || isOtherCropSelected && customCropName.isNotBlank() || step > 1

    PlatformBackHandler(enabled = !showDiscardDialog) {
        when (step) {
            in 2..4 -> step -= 1
            5 -> {
                onEvent(FarmUiEvent.ResetWizardState)
                onClose()
            }
            else -> if (hasUnsavedInput) showDiscardDialog = true else onClose()
        }
    }

    val stepTitle = when (step) {
        1 -> stringResource(Res.string.wizard_step1_title)
        2 -> stringResource(Res.string.wizard_step2_title)
        3 -> stringResource(Res.string.wizard_step3_title)
        4 -> stringResource(Res.string.wizard_step4_title)
        else -> stringResource(Res.string.wizard_step5_title)
    }

    val canProceedStep1 = if (isOtherCropSelected) customCropName.trim().isNotEmpty() else selectedCatalogItem != null
    val canProceedStep2 = !isOtherVarietySelected || customVarietyName.trim().isNotEmpty()
    val parsedArea = areaText.toDoubleOrNull() ?: 0.0

    Scaffold(
        modifier = Modifier.fillMaxSize().background(colors.background).safeContentPadding(),
        containerColor = colors.background,
        bottomBar = {
            if (step in 1..4) {
                Surface(
                    color = colors.surface,
                    shadowElevation = 4.dp,
                ) {
                    CenteredMaxWidthContainer(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.lg, vertical = spacing.md),
                            horizontalArrangement = Arrangement.spacedBy(spacing.md),
                        ) {
                            OutlinedButton(
                                text = stringResource(if (step == 1) Res.string.action_cancel else Res.string.wizard_back),
                                onClick = {
                                    if (step == 1) {
                                        if (hasUnsavedInput) showDiscardDialog = true else onClose()
                                    } else {
                                        step -= 1
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                            PrimaryButton(
                                text = stringResource(if (step == 4) Res.string.wizard_confirm_save else Res.string.wizard_next),
                                onClick = {
                                    when (step) {
                                        1 -> if (canProceedStep1) step = 2
                                        2 -> if (canProceedStep2) step = 3
                                        3 -> {
                                            if (parsedArea > 0.0) {
                                                areaValidationError = false
                                                step = 4
                                            } else {
                                                areaValidationError = true
                                            }
                                        }
                                        4 -> {
                                            val initialCycleTitle = when (resolvedCropType) {
                                                CropType.POMEGRANATE -> defaultBahar
                                                CropType.SUGARCANE -> defaultPlant
                                                CropType.OTHER -> defaultSeason
                                            }
                                            onEvent(
                                                FarmUiEvent.SubmitCropWizard(
                                                    ownerUid = ownerUid,
                                                    defaultFarmName = defaultFarmName,
                                                    defaultPlotName = defaultPlotName,
                                                    cropType = resolvedCropType,
                                                    cropCatalogId = resolvedCatalogId,
                                                    cropName = resolvedCropName,
                                                    isCustomCrop = isOtherCropSelected,
                                                    variety = resolvedVariety,
                                                    isCustomVariety = isOtherVarietySelected,
                                                    cultivationArea = parsedArea,
                                                    areaUnit = areaUnit,
                                                    plantedAtEpochMs = plantedDateMillis,
                                                    initialCycleTitle = initialCycleTitle,
                                                ),
                                            )
                                        }
                                    }
                                },
                                enabled = when (step) {
                                    1 -> canProceedStep1
                                    2 -> canProceedStep2
                                    3 -> parsedArea > 0.0
                                    4 -> !uiState.isSubmitting
                                    else -> true
                                },
                                loading = step == 4 && uiState.isSubmitting,
                                modifier = Modifier.weight(1.3f),
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        CenteredMaxWidthContainer(
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
            ) {
                // Header + Step indicator + 5-segment progress bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.lg, vertical = spacing.md),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(Res.string.wizard_new_crop_step, step),
                                style = typography.caption,
                                color = colors.onSurfaceVariant,
                            )
                            Text(
                                text = stepTitle,
                                style = typography.headline,
                                color = colors.onBackground,
                            )
                        }
                        if (step < 5) {
                            IconButton(
                                onClick = {
                                    if (hasUnsavedInput) showDiscardDialog = true else onClose()
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceVariant),
                            ) {
                                AppGlyph(kind = AppGlyphKind.CLOSE)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        for (i in 1..5) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(if (i <= step) colors.primary else colors.surfaceVariant),
                            )
                        }
                    }
                }

                // Step content
                AnimatedContent(
                    targetState = step,
                    label = "cropWizardStep",
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                ) { currentStep ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = spacing.lg, vertical = spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(spacing.md),
                    ) {
                        when (currentStep) {
                            1 -> WizardStep1SelectCrop(
                                search = cropSearch,
                                onSearchChange = { cropSearch = it },
                                localizedNames = localizedNames,
                                customCrops = uiState.customCrops,
                                selectedCatalogItem = selectedCatalogItem,
                                isOtherCropSelected = isOtherCropSelected,
                                customCropName = customCropName,
                                onSelectCatalogItem = { item ->
                                    selectedCatalogItem = item
                                    isOtherCropSelected = false
                                    selectedVariety = null
                                    isOtherVarietySelected = false
                                    customVarietyName = ""
                                },
                                onSelectCustomCrop = { customName ->
                                    selectedCatalogItem = null
                                    isOtherCropSelected = true
                                    customCropName = customName
                                },
                                onToggleOtherCrop = {
                                    selectedCatalogItem = null
                                    isOtherCropSelected = true
                                },
                                onCustomCropNameChange = { customCropName = it },
                            )
                            2 -> WizardStep2SelectVariety(
                                cropName = resolvedCropName,
                                cropEnglishName = if (isOtherCropSelected) "" else selectedCatalogItem?.englishName.orEmpty(),
                                visualKind = resolvedVisualKind,
                                imageRes = resolvedImageRes,
                                varieties = selectedCatalogItem?.varieties.orEmpty(),
                                customVarieties = uiState.customVarietiesByCrop[resolvedCatalogId].orEmpty(),
                                search = varietySearch,
                                onSearchChange = { varietySearch = it },
                                selectedVariety = selectedVariety,
                                isOtherVarietySelected = isOtherVarietySelected,
                                customVarietyName = customVarietyName,
                                onChangeCrop = { step = 1 },
                                onSelectVariety = {
                                    selectedVariety = it
                                    isOtherVarietySelected = false
                                },
                                onToggleOtherVariety = {
                                    selectedVariety = null
                                    isOtherVarietySelected = true
                                },
                                onCustomVarietyNameChange = { customVarietyName = it },
                            )
                            3 -> WizardStep3PlantingDetails(
                                areaText = areaText,
                                onAreaChange = {
                                    areaText = it
                                    areaValidationError = false
                                },
                                areaUnit = areaUnit,
                                onAreaUnitChange = { areaUnit = it },
                                areaValidationError = areaValidationError,
                                farmAreaAcres = uiState.selectedFarm?.let { it.areaUnit.toAcres(it.totalArea) },
                                plantedDateMillis = plantedDateMillis,
                                language = language,
                                onDateSelected = { plantedDateMillis = it },
                            )
                            4 -> {
                                val (pYear, pMonth, pDay) = epochMillisToCivilDate(plantedDateMillis)
                                WizardStep4Review(
                                    cropName = resolvedCropName,
                                    visualKind = resolvedVisualKind,
                                    imageRes = resolvedImageRes,
                                    variety = resolvedVariety,
                                    area = parsedArea,
                                    areaUnit = areaUnit,
                                    plantedDateText = LocaleFormatter.formatDate(pYear, pMonth, pDay, language),
                                    cycleLabel = when (resolvedCropType) {
                                        CropType.POMEGRANATE -> defaultBahar
                                        CropType.SUGARCANE -> defaultPlant
                                        CropType.OTHER -> defaultSeason
                                    },
                                    language = language,
                                    error = uiState.error,
                                    onEditStep = { target -> step = target },
                                )
                            }
                            5 -> WizardStep5Success(
                                cropName = resolvedCropName,
                                variety = resolvedVariety,
                                visualKind = resolvedVisualKind,
                                imageRes = resolvedImageRes,
                                area = parsedArea,
                                areaUnit = areaUnit,
                                language = language,
                                onOpenWorkspace = {
                                    val estId = uiState.wizardSavedEstablishmentId
                                    onEvent(FarmUiEvent.ResetWizardState)
                                    if (estId != null) {
                                        onOpenWorkspace(estId)
                                    } else {
                                        onClose()
                                    }
                                },
                                onBackHome = {
                                    onEvent(FarmUiEvent.ResetWizardState)
                                    onClose()
                                },
                            )
                        }
                        Spacer(modifier = Modifier.height(spacing.lg))
                    }
                }
            }
        }
    }

    if (showDiscardDialog) {
        ConfirmationDialog(
            title = stringResource(Res.string.wizard_discard_title),
            description = stringResource(Res.string.wizard_discard_desc),
            confirmText = stringResource(Res.string.wizard_discard_confirm),
            dismissText = stringResource(Res.string.wizard_keep_editing),
            onConfirm = {
                showDiscardDialog = false
                onEvent(FarmUiEvent.ResetWizardState)
                onClose()
            },
            onDismiss = { showDiscardDialog = false },
        )
    }
}

@Composable
private fun WizardStep1SelectCrop(
    search: String,
    onSearchChange: (String) -> Unit,
    localizedNames: Map<String, String>,
    customCrops: List<String>,
    selectedCatalogItem: CropCatalogItem?,
    isOtherCropSelected: Boolean,
    customCropName: String,
    onSelectCatalogItem: (CropCatalogItem) -> Unit,
    onSelectCustomCrop: (String) -> Unit,
    onToggleOtherCrop: () -> Unit,
    onCustomCropNameChange: (String) -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    val q = search.trim()

    val popular = CropCatalog.items.filter { it.isPopular }
    val filtered = CropCatalog.items.filter { item ->
        val local = localizedNames[item.id].orEmpty()
        CropCatalog.matchesQuery(item, local, q)
    }

    AppTextField(
        value = search,
        onValueChange = onSearchChange,
        label = stringResource(Res.string.wizard_search_crop),
        leadingIcon = { AppGlyph(kind = AppGlyphKind.SEARCH) },
    )

    if (q.isEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Text(
                text = stringResource(Res.string.wizard_popular_crops),
                style = typography.label,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = stringResource(Res.string.wizard_popular_subtitle),
                style = typography.caption,
                color = colors.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                popular.forEach { item ->
                    val isSelected = !isOtherCropSelected && selectedCatalogItem?.id == item.id
                    val primaryName = localizedNames[item.id] ?: item.englishName
                    Surface(
                        shape = AppTheme.shapes.card,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) colors.primary else colors.outlineVariant,
                        ),
                        modifier = Modifier
                            .size(width = 148.dp, height = 136.dp)
                            .clip(AppTheme.shapes.card)
                            .clickable { onSelectCatalogItem(item) },
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            CropArtwork(kind = item.visualKind, imageRes = item.imageRes, contentDescription = primaryName, modifier = Modifier.fillMaxSize())
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                colors.inverseSurface.copy(alpha = 0.05f),
                                                colors.inverseSurface.copy(alpha = 0.78f),
                                            ),
                                        ),
                                    ),
                            )
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(spacing.xs)
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(colors.surface),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CompositionLocalProvider(LocalContentColor provides colors.primary) {
                                        AppGlyph(kind = AppGlyphKind.CHECK, size = 16.dp)
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(spacing.sm),
                            ) {
                                Text(
                                    text = primaryName,
                                    style = typography.title,
                                    color = colors.inverseOnSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (!primaryName.equals(item.englishName, ignoreCase = true)) {
                                    Text(
                                        text = item.englishName,
                                        style = typography.caption,
                                        color = colors.inverseOnSurface.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.wizard_all_crops),
            style = typography.label,
            color = colors.onSurfaceVariant,
        )
        Text(
            text = stringResource(Res.string.wizard_crops_count, filtered.size + customCrops.size),
            style = typography.caption,
            color = colors.onSurfaceVariant,
        )
    }

    val allEntries: List<Pair<String, CropCatalogItem?>> =
        filtered.map { (localizedNames[it.id] ?: it.englishName) to it } +
            customCrops.filter { q.isEmpty() || it.contains(q, ignoreCase = true) }.map { it to null }

    AdaptiveGrid(
        items = allEntries,
        compactColumns = 2,
        mediumColumns = 3,
        expandedColumns = 4,
    ) { (name, catalogItem) ->
        val isSelected = if (catalogItem != null) {
            !isOtherCropSelected && selectedCatalogItem?.id == catalogItem.id
        } else {
            isOtherCropSelected && customCropName.equals(name, ignoreCase = true)
        }
        Surface(
            shape = AppTheme.shapes.card,
            color = if (isSelected) colors.primaryContainer.copy(alpha = 0.45f) else colors.surface,
            border = BorderStroke(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) colors.primary else colors.outlineVariant,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppTheme.shapes.card)
                .clickable {
                    if (catalogItem != null) onSelectCatalogItem(catalogItem) else onSelectCustomCrop(name)
                },
        ) {
            Row(
                modifier = Modifier.padding(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                CropArtwork(
                    kind = catalogItem?.visualKind ?: CropVisualKind.CUSTOM,
                    imageRes = catalogItem?.imageRes,
                    contentDescription = name,
                    modifier = Modifier.size(44.dp),
                    shape = AppTheme.shapes.smallControl,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = typography.label,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (catalogItem != null && !name.equals(catalogItem.englishName, ignoreCase = true)) {
                        Text(
                            text = catalogItem.englishName,
                            style = typography.caption,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                SelectionCircle(selected = isSelected)
            }
        }
    }

    // "+ Other Crop" option
    Surface(
        shape = AppTheme.shapes.card,
        color = if (isOtherCropSelected) colors.primaryContainer.copy(alpha = 0.35f) else colors.surface,
        border = BorderStroke(
            width = if (isOtherCropSelected) 1.5.dp else 1.dp,
            color = if (isOtherCropSelected) colors.primary else colors.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.card)
            .clickable(onClick = onToggleOtherCrop),
    ) {
        Row(
            modifier = Modifier.padding(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.primary) {
                AppGlyph(kind = AppGlyphKind.ADD)
            }
            Text(
                text = stringResource(Res.string.wizard_other_crop),
                style = typography.title,
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            AppGlyph(kind = AppGlyphKind.CHEVRON_RIGHT)
        }
    }

    AnimatedVisibility(visible = isOtherCropSelected) {
        AppTextField(
            value = customCropName,
            onValueChange = onCustomCropNameChange,
            label = stringResource(Res.string.wizard_custom_crop_hint),
            required = true,
        )
    }
}

@Composable
private fun WizardStep2SelectVariety(
    cropName: String,
    cropEnglishName: String,
    visualKind: CropVisualKind,
    imageRes: DrawableResource?,
    varieties: List<com.suyogshejal.shetmitra.features.farm.domain.CropVarietyOption>,
    customVarieties: List<String>,
    search: String,
    onSearchChange: (String) -> Unit,
    selectedVariety: String?,
    isOtherVarietySelected: Boolean,
    customVarietyName: String,
    onChangeCrop: () -> Unit,
    onSelectVariety: (String) -> Unit,
    onToggleOtherVariety: () -> Unit,
    onCustomVarietyNameChange: (String) -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    val q = search.trim()

    // Selected Crop Summary Card
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            CropArtwork(
                kind = visualKind,
                imageRes = imageRes,
                contentDescription = cropName,
                modifier = Modifier.size(52.dp),
                shape = AppTheme.shapes.smallControl,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.wizard_selected_crop),
                    style = typography.caption,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = cropName,
                    style = typography.title,
                    color = colors.onSurface,
                )
                if (cropEnglishName.isNotBlank() && !cropName.equals(cropEnglishName, ignoreCase = true)) {
                    Text(
                        text = cropEnglishName,
                        style = typography.caption,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            TextButton(
                text = stringResource(Res.string.wizard_change),
                onClick = onChangeCrop,
            )
        }
    }

    AppTextField(
        value = search,
        onValueChange = onSearchChange,
        label = stringResource(Res.string.wizard_search_variety),
        leadingIcon = { AppGlyph(kind = AppGlyphKind.SEARCH) },
    )

    val localizedVarieties = varieties.associate { it.id to stringResource(it.nameRes) }

    val popularVarieties = varieties.filter { it.isPopular }
    if (popularVarieties.isNotEmpty() && q.isEmpty()) {
        Text(
            text = stringResource(Res.string.wizard_popular_varieties),
            style = typography.label,
            color = colors.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            popularVarieties.forEach { v ->
                val vLabel = localizedVarieties[v.id] ?: v.englishName
                FilterChip(
                    label = vLabel,
                    selected = !isOtherVarietySelected && selectedVariety == vLabel,
                    onClick = { onSelectVariety(vLabel) },
                )
            }
        }
    }

    val filteredCatalog = varieties.filter { v ->
        val vLabel = localizedVarieties[v.id] ?: v.englishName
        CropCatalog.matchesVarietyOption(vLabel, v, q)
    }
    val filteredCustom = customVarieties.filter { CropCatalog.matchesVarietyQuery(it, q) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(Res.string.wizard_all_varieties),
            style = typography.label,
            color = colors.onSurfaceVariant,
        )
        Text(
            text = stringResource(Res.string.wizard_varieties_count, filteredCatalog.size + filteredCustom.size),
            style = typography.caption,
            color = colors.onSurfaceVariant,
        )
    }

    filteredCatalog.forEach { v ->
        val vLabel = localizedVarieties[v.id] ?: v.englishName
        val secondary = if (!vLabel.equals(v.englishName, ignoreCase = true)) v.englishName else null
        val isSelected = !isOtherVarietySelected && selectedVariety == vLabel
        VarietyRowCard(
            name = vLabel,
            secondaryName = secondary,
            durationDays = v.durationDays,
            selected = isSelected,
            onClick = { onSelectVariety(vLabel) },
        )
    }

    filteredCustom.forEach { customName ->
        val isSelected = !isOtherVarietySelected && selectedVariety == customName
        VarietyRowCard(
            name = customName,
            secondaryName = null,
            durationDays = null,
            selected = isSelected,
            onClick = { onSelectVariety(customName) },
        )
    }

    Surface(
        shape = AppTheme.shapes.card,
        color = if (isOtherVarietySelected) colors.primaryContainer.copy(alpha = 0.35f) else colors.surface,
        border = BorderStroke(
            width = if (isOtherVarietySelected) 1.5.dp else 1.dp,
            color = if (isOtherVarietySelected) colors.primary else colors.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.card)
            .clickable(onClick = onToggleOtherVariety),
    ) {
        Row(
            modifier = Modifier.padding(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.primary) {
                AppGlyph(kind = AppGlyphKind.ADD)
            }
            Text(
                text = stringResource(Res.string.wizard_other_variety),
                style = typography.title,
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            SelectionCircle(selected = isOtherVarietySelected)
        }
    }

    AnimatedVisibility(visible = isOtherVarietySelected) {
        AppTextField(
            value = customVarietyName,
            onValueChange = onCustomVarietyNameChange,
            label = stringResource(Res.string.wizard_custom_variety_hint),
            required = true,
        )
    }

    Text(
        text = stringResource(Res.string.wizard_variety_optional_note),
        style = typography.caption,
        color = colors.onSurfaceVariant,
    )
}

@Composable
private fun VarietyRowCard(
    name: String,
    secondaryName: String?,
    durationDays: Int?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    Surface(
        shape = AppTheme.shapes.card,
        color = if (selected) colors.primaryContainer.copy(alpha = 0.45f) else colors.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) colors.primary else colors.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.card)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(text = name, style = typography.title, color = colors.onSurface)
                val subtitle = listOfNotNull(
                    secondaryName,
                    durationDays?.let { stringResource(Res.string.wizard_approx_days, it) },
                ).joinToString(" • ")
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = typography.caption,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            SelectionCircle(selected = selected)
        }
    }
}

@Composable
private fun WizardStep3PlantingDetails(
    areaText: String,
    onAreaChange: (String) -> Unit,
    areaUnit: AreaUnit,
    onAreaUnitChange: (AreaUnit) -> Unit,
    areaValidationError: Boolean,
    farmAreaAcres: Double?,
    plantedDateMillis: Long,
    language: AppLanguage,
    onDateSelected: (Long) -> Unit,
) {
    val spacing = AppTheme.spacing

    AppNumberField(
        value = areaText,
        onValueChange = onAreaChange,
        label = stringResource(Res.string.crop_area_label),
        errorText = if (areaValidationError) stringResource(Res.string.wizard_area_positive_error) else null,
        required = true,
    )

    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        AreaUnit.entries.forEach { unit ->
            FilterChip(
                label = unit.localizedLabel(),
                selected = areaUnit == unit,
                onClick = { onAreaUnitChange(unit) },
            )
        }
    }

    val plantedAcres = (areaText.toDoubleOrNull() ?: 0.0).let { areaUnit.toAcres(it) }
    if (farmAreaAcres != null && farmAreaAcres > 0.0 && plantedAcres > farmAreaAcres) {
        WarningMessage(
            message = stringResource(
                Res.string.wizard_area_exceeds_farm_warning,
                LocaleFormatter.formatDecimal(plantedAcres, 2, language),
                LocaleFormatter.formatDecimal(farmAreaAcres, 2, language),
            ),
        )
    }

    val (year, month, day) = epochMillisToCivilDate(plantedDateMillis)
    AppDatePickerField(
        label = stringResource(Res.string.wizard_planting_date),
        formattedDate = LocaleFormatter.formatDate(year, month, day, language),
        initialSelectedMillis = plantedDateMillis,
        onDateSelected = onDateSelected,
        required = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun WizardStep4Review(
    cropName: String,
    visualKind: CropVisualKind,
    imageRes: DrawableResource?,
    variety: String,
    area: Double,
    areaUnit: AreaUnit,
    plantedDateText: String,
    cycleLabel: String,
    language: AppLanguage,
    error: com.suyogshejal.shetmitra.core.common.AppError?,
    onEditStep: (Int) -> Unit,
) {
    val spacing = AppTheme.spacing
    val colors = AppTheme.colors
    val typography = AppTheme.typography

    error?.let { ErrorMessage(message = it.localizedText()) }

    Text(
        text = stringResource(Res.string.wizard_review_hint),
        style = typography.body,
        color = colors.onSurfaceVariant,
    )

    // Hero Crop Preview Card
    Surface(
        shape = AppTheme.shapes.card,
        color = colors.primaryContainer.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            CropArtwork(
                kind = visualKind,
                imageRes = imageRes,
                contentDescription = cropName,
                modifier = Modifier.size(76.dp),
                shape = AppTheme.shapes.card,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Text(
                    text = stringResource(Res.string.crop_type_label),
                    style = typography.caption,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = cropName,
                    style = typography.headline,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                StatusBadge(text = cycleLabel, tone = StatusTone.SUCCESS)
            }
            TextButton(text = stringResource(Res.string.wizard_edit), onClick = { onEditStep(1) })
        }
    }

    // Unified Structured Summary Card
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
            ReviewDetailRow(
                icon = AppGlyphKind.RECORDS,
                label = stringResource(Res.string.crop_variety_label),
                value = variety.ifBlank { stringResource(Res.string.wizard_not_specified) },
                onEdit = { onEditStep(2) },
            )
            HorizontalDivider(color = colors.outlineVariant)
            ReviewDetailRow(
                icon = AppGlyphKind.HOME,
                label = stringResource(Res.string.crop_area_label),
                value = "${LocaleFormatter.formatDecimal(area, 2, language)} ${areaUnit.localizedLabel()}",
                onEdit = { onEditStep(3) },
            )
            HorizontalDivider(color = colors.outlineVariant)
            ReviewDetailRow(
                icon = AppGlyphKind.CALENDAR,
                label = stringResource(Res.string.wizard_planting_date),
                value = plantedDateText,
                onEdit = { onEditStep(3) },
            )
            HorizontalDivider(color = colors.outlineVariant)
            ReviewDetailRow(
                icon = AppGlyphKind.CHECK,
                label = stringResource(Res.string.wizard_initial_cycle_label),
                value = cycleLabel,
                onEdit = null,
            )
        }
    }
}

@Composable
private fun ReviewDetailRow(
    icon: AppGlyphKind,
    label: String,
    value: String,
    onEdit: (() -> Unit)?,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(colors.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.primary) {
                AppGlyph(kind = icon, size = 18.dp)
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
            Text(text = label, style = typography.caption, color = colors.onSurfaceVariant)
            Text(text = value, style = typography.title, color = colors.onSurface)
        }
        if (onEdit != null) {
            TextButton(text = stringResource(Res.string.wizard_edit), onClick = onEdit)
        }
    }
}

@Composable
private fun WizardStep5Success(
    cropName: String,
    variety: String,
    visualKind: CropVisualKind,
    imageRes: DrawableResource?,
    area: Double,
    areaUnit: AreaUnit,
    language: AppLanguage,
    onOpenWorkspace: () -> Unit,
    onBackHome: () -> Unit,
) {
    val spacing = AppTheme.spacing
    val colors = AppTheme.colors
    val typography = AppTheme.typography

    SuccessMessage(message = stringResource(Res.string.wizard_success_title))

    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            CropArtwork(
                kind = visualKind,
                imageRes = imageRes,
                contentDescription = cropName,
                modifier = Modifier.size(96.dp),
                shape = AppTheme.shapes.card,
            )
            Text(
                text = if (variety.isBlank()) cropName else "$cropName • $variety",
                style = typography.headline,
                color = colors.onSurface,
            )
            Text(
                text = "${LocaleFormatter.formatDecimal(area, 2, language)} ${areaUnit.localizedLabel()}",
                style = typography.title,
                color = colors.primary,
            )
            Text(
                text = stringResource(Res.string.wizard_success_desc),
                style = typography.body,
                color = colors.onSurfaceVariant,
            )
            PrimaryButton(
                text = stringResource(Res.string.wizard_open_workspace),
                onClick = onOpenWorkspace,
                fullWidth = true,
            )
            OutlinedButton(
                text = stringResource(Res.string.wizard_back_home),
                onClick = onBackHome,
                fullWidth = true,
            )
        }
    }
}

@Composable
private fun SelectionCircle(selected: Boolean) {
    val colors = AppTheme.colors
    Surface(
        shape = CircleShape,
        color = if (selected) colors.primary else colors.surface,
        border = BorderStroke(1.5.dp, if (selected) colors.primary else colors.outlineVariant),
        modifier = Modifier.size(24.dp),
    ) {
        if (selected) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                CompositionLocalProvider(LocalContentColor provides colors.onPrimary) {
                    AppGlyph(kind = AppGlyphKind.CHECK, size = 14.dp)
                }
            }
        }
    }
}

private fun epochMillisToCivilDate(epochMillis: Long): Triple<Int, Int, Int> {
    val z = kotlin.math.floor(epochMillis.toDouble() / 86_400_000.0).toLong() + 719468L
    val era = (if (z >= 0) z else z - 146096L) / 146097L
    val doe = z - era * 146097L
    val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
    val y = yoe + era * 400L
    val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
    val mp = (5L * doy + 2L) / 153L
    val d = (doy - (153L * mp + 2L) / 5L + 1L).toInt()
    val m = (mp + if (mp < 10L) 3L else -9L).toInt()
    val year = (y + if (m <= 2) 1L else 0L).toInt()
    return Triple(year, m, d)
}
