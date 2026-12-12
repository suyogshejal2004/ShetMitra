package com.suyogshejal.shetmitra.features.farm.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.suyogshejal.shetmitra.core.design.components.buttons.DestructiveButton
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.components.cards.OutlinedCard
import com.suyogshejal.shetmitra.core.design.components.common.StatusBadge
import com.suyogshejal.shetmitra.core.design.components.common.StatusTone
import com.suyogshejal.shetmitra.core.design.components.dialogs.DestructiveConfirmationDialog
import com.suyogshejal.shetmitra.core.design.components.feedback.EmptyState
import com.suyogshejal.shetmitra.core.design.components.feedback.WarningMessage
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.components.inputs.AppDatePickerField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppDropdown
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextArea
import com.suyogshejal.shetmitra.core.design.components.selection.FilterChip
import com.suyogshejal.shetmitra.core.design.components.sheets.AppModalBottomSheet
import com.suyogshejal.shetmitra.core.design.layout.AdaptiveGrid
import com.suyogshejal.shetmitra.core.design.layout.TwoPaneLayout
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.core.media.MediaPickResult
import com.suyogshejal.shetmitra.core.media.loadImageBitmap
import com.suyogshejal.shetmitra.core.media.rememberMediaLauncher
import com.suyogshejal.shetmitra.features.farm.domain.CropEstablishment
import com.suyogshejal.shetmitra.features.farm.domain.CropProgressPhoto
import com.suyogshejal.shetmitra.features.farm.domain.CropStage
import com.suyogshejal.shetmitra.features.farm.domain.CropStagePolicy
import com.suyogshejal.shetmitra.features.farm.domain.CropType
import com.suyogshejal.shetmitra.features.farm.domain.PhotoCategory
import com.suyogshejal.shetmitra.localization.AppLanguage
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_delete
import shetmitra.shared.generated.resources.action_save
import shetmitra.shared.generated.resources.farm_notes_label
import shetmitra.shared.generated.resources.fert_add_more_photo
import shetmitra.shared.generated.resources.fert_remove_photo
import shetmitra.shared.generated.resources.overview_tab_photos
import shetmitra.shared.generated.resources.photo_add_title
import shetmitra.shared.generated.resources.photo_after_label
import shetmitra.shared.generated.resources.photo_before_label
import shetmitra.shared.generated.resources.photo_category_label
import shetmitra.shared.generated.resources.photo_compare_cta
import shetmitra.shared.generated.resources.photo_compare_hint
import shetmitra.shared.generated.resources.photo_compare_title
import shetmitra.shared.generated.resources.photo_date_label
import shetmitra.shared.generated.resources.photo_delete_confirm_desc
import shetmitra.shared.generated.resources.photo_delete_confirm_title
import shetmitra.shared.generated.resources.photo_edit_meta
import shetmitra.shared.generated.resources.photo_empty_desc
import shetmitra.shared.generated.resources.photo_empty_title
import shetmitra.shared.generated.resources.photo_filter_all
import shetmitra.shared.generated.resources.photo_gallery_tab
import shetmitra.shared.generated.resources.photo_missing_file
import shetmitra.shared.generated.resources.photo_permission_denied
import shetmitra.shared.generated.resources.photo_pick_gallery
import shetmitra.shared.generated.resources.photo_preview_title
import shetmitra.shared.generated.resources.photo_stage_label
import shetmitra.shared.generated.resources.photo_take_camera
import shetmitra.shared.generated.resources.photo_timeline_tab
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class ProgressPhotoBatch(
    val cover: CropProgressPhoto,
    val photos: List<CropProgressPhoto>,
)

fun groupProgressPhotoBatches(photos: List<CropProgressPhoto>): List<ProgressPhotoBatch> {
    if (photos.isEmpty()) return emptyList()
    val sorted = photos.sortedByDescending { it.photoDateEpochMs }
    val batches = mutableListOf<MutableList<CropProgressPhoto>>()
    for (photo in sorted) {
        val matching = batches.firstOrNull { group ->
            val head = group.first()
            head.photoDateEpochMs == photo.photoDateEpochMs &&
                head.cropStage == photo.cropStage &&
                head.category == photo.category &&
                head.notes == photo.notes &&
                kotlin.math.abs(head.createdAtEpochMs - photo.createdAtEpochMs) <= 2_500L
        }
        if (matching != null) {
            matching += photo
        } else {
            batches += mutableListOf(photo)
        }
    }
    return batches.map { ProgressPhotoBatch(cover = it.first(), photos = it) }
}

@Composable
fun ProgressPhotosShowcaseLayout(
    photos: List<CropProgressPhoto>,
    language: AppLanguage,
    compareSelection: List<String> = emptyList(),
    onBatchClick: (ProgressPhotoBatch) -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    val batches = remember(photos) { groupProgressPhotoBatches(photos) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.overview_tab_photos),
                style = typography.title,
                color = colors.onSurface,
            )
            Text(
                text = "${photos.size} ${stringResource(Res.string.overview_tab_photos)}",
                style = typography.caption,
                color = colors.onSurfaceVariant,
            )
        }

        val heroBatches = batches.take(2)
        val gridBatches = batches.drop(2)

        heroBatches.forEach { batch ->
            val photo = batch.cover
            val isPicked = photo.id in compareSelection
            Surface(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    width = if (isPicked) 2.dp else 1.dp,
                    color = if (isPicked) colors.primary else colors.outlineVariant,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onBatchClick(batch) },
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    LocalCropPhoto(
                        localFilePath = photo.localFilePath,
                        contentDescription = photo.cropStage.localizedLabel(),
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (isPicked) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(spacing.sm)
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(colors.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            CompositionLocalProvider(LocalContentColor provides colors.onPrimary) {
                                AppGlyph(kind = AppGlyphKind.CHECK, size = 14.dp)
                            }
                        }
                    } else if (batch.photos.size > 1) {
                        Surface(
                            shape = CircleShape,
                            color = colors.inverseSurface.copy(alpha = 0.78f),
                            modifier = Modifier.align(Alignment.TopEnd).padding(spacing.sm),
                        ) {
                            Text(
                                text = "1/${batch.photos.size}",
                                style = typography.caption,
                                color = colors.inverseOnSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = colors.inverseSurface.copy(alpha = 0.72f),
                        modifier = Modifier.align(Alignment.BottomStart).padding(spacing.sm),
                    ) {
                        Text(
                            text = "${formatEpochMillisDate(photo.photoDateEpochMs, language)} • ${photo.cropStage.localizedLabel()}",
                            style = typography.caption,
                            color = colors.inverseOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }

        if (gridBatches.isNotEmpty()) {
            AdaptiveGrid(
                items = gridBatches,
                compactColumns = 2,
                mediumColumns = 3,
                expandedColumns = 4,
            ) { batch ->
                val photo = batch.cover
                val isPicked = photo.id in compareSelection
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (isPicked) 2.dp else 1.dp,
                        color = if (isPicked) colors.primary else colors.outlineVariant,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.25f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onBatchClick(batch) },
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        LocalCropPhoto(
                            localFilePath = photo.localFilePath,
                            contentDescription = photo.cropStage.localizedLabel(),
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (isPicked) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(spacing.xs)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(colors.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                CompositionLocalProvider(LocalContentColor provides colors.onPrimary) {
                                    AppGlyph(kind = AppGlyphKind.CHECK, size = 14.dp)
                                }
                            }
                        } else if (batch.photos.size > 1) {
                            Surface(
                                shape = CircleShape,
                                color = colors.inverseSurface.copy(alpha = 0.78f),
                                modifier = Modifier.align(Alignment.TopEnd).padding(spacing.xs),
                            ) {
                                Text(
                                    text = "1/${batch.photos.size}",
                                    style = typography.caption,
                                    color = colors.inverseOnSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = colors.inverseSurface.copy(alpha = 0.72f),
                            modifier = Modifier.align(Alignment.BottomStart).padding(spacing.xs),
                        ) {
                            Text(
                                text = formatEpochMillisDate(photo.photoDateEpochMs, language),
                                style = typography.caption,
                                color = colors.inverseOnSurface,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LocalCropPhoto(
    localFilePath: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    var bitmap by remember(localFilePath) { mutableStateOf<ImageBitmap?>(null) }
    var loaded by remember(localFilePath) { mutableStateOf(false) }

    LaunchedEffect(localFilePath) {
        loaded = false
        bitmap = loadImageBitmap(localFilePath)
        loaded = true
    }

    Box(
        modifier = modifier.background(AppTheme.colors.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Crossfade(targetState = bitmap to loaded, label = "cropPhotoFade") { (bmp, isDone) ->
            when {
                bmp != null -> Image(
                    bitmap = bmp,
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize(),
                )
                isDone -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xxs),
                    modifier = Modifier.padding(AppTheme.spacing.sm),
                ) {
                    AppGlyph(kind = AppGlyphKind.WARNING, size = 20.dp)
                    Text(
                        text = stringResource(Res.string.photo_missing_file),
                        style = AppTheme.typography.caption,
                        color = AppTheme.colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun ProgressTabContent(
    establishment: CropEstablishment,
    photos: List<CropProgressPhoto>,
    language: AppLanguage,
    onEvent: (FarmUiEvent) -> Unit,
    onRequestAddPhoto: () -> Unit,
) {
    val spacing = AppTheme.spacing
    val colors = AppTheme.colors
    var isGalleryMode by remember { mutableStateOf(false) }
    var selectedStageFilter by remember { mutableStateOf<CropStage?>(null) }
    var compareMode by remember { mutableStateOf(false) }
    var compareSelection by remember { mutableStateOf<List<String>>(emptyList()) }
    var showCompareDialog by remember { mutableStateOf(false) }
    var viewingBatch by remember { mutableStateOf<ProgressPhotoBatch?>(null) }

    val availableStages = CropStagePolicy.stagesFor(establishment.cropType)
    val filteredPhotos = photos.filter { selectedStageFilter == null || it.cropStage == selectedStageFilter }
    val filteredBatches = remember(filteredPhotos) { groupProgressPhotoBatches(filteredPhotos) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        FilterChip(
            label = stringResource(Res.string.photo_timeline_tab),
            selected = !isGalleryMode,
            onClick = { isGalleryMode = false },
        )
        FilterChip(
            label = stringResource(Res.string.photo_gallery_tab),
            selected = isGalleryMode,
            onClick = { isGalleryMode = true },
        )
        if (photos.size >= 2) {
            FilterChip(
                label = stringResource(Res.string.photo_compare_cta),
                selected = compareMode,
                onClick = {
                    compareMode = !compareMode
                    compareSelection = emptyList()
                },
            )
        }
    }

    AnimatedVisibility(visible = compareMode) {
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.photo_compare_hint),
                    style = AppTheme.typography.body,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
                PrimaryButton(
                    text = stringResource(Res.string.photo_compare_cta),
                    onClick = { showCompareDialog = true },
                    enabled = compareSelection.size == 2,
                )
            }
        }
    }

    if (photos.isNotEmpty()) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            FilterChip(
                label = stringResource(Res.string.photo_filter_all),
                selected = selectedStageFilter == null,
                onClick = { selectedStageFilter = null },
            )
            availableStages.forEach { stage ->
                FilterChip(
                    label = stage.localizedLabel(),
                    selected = selectedStageFilter == stage,
                    onClick = { selectedStageFilter = stage },
                )
            }
        }
    }

    if (filteredPhotos.isEmpty()) {
        EmptyState(
            title = stringResource(Res.string.photo_empty_title),
            description = stringResource(Res.string.photo_empty_desc),
            primaryActionLabel = stringResource(Res.string.photo_add_title),
            onPrimaryAction = onRequestAddPhoto,
        )
    } else if (isGalleryMode) {
        ProgressPhotosShowcaseLayout(
            photos = filteredPhotos,
            language = language,
            compareSelection = compareSelection,
            onBatchClick = { batch ->
                val photo = batch.cover
                if (compareMode) {
                    val isPicked = photo.id in compareSelection
                    compareSelection = when {
                        isPicked -> compareSelection - photo.id
                        compareSelection.size < 2 -> compareSelection + photo.id
                        else -> listOf(compareSelection.last(), photo.id)
                    }
                } else {
                    viewingBatch = batch
                }
            },
        )
    } else {
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing.md),
            modifier = Modifier.animateContentSize(),
        ) {
            filteredBatches.forEach { batch ->
                val photo = batch.cover
                val isPicked = photo.id in compareSelection
                Surface(
                    shape = AppTheme.shapes.card,
                    color = colors.surface,
                    border = BorderStroke(
                        width = if (isPicked) 2.dp else 1.dp,
                        color = if (isPicked) colors.primary else colors.outlineVariant,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(AppTheme.shapes.card)
                        .clickable {
                            if (compareMode) {
                                compareSelection = when {
                                    isPicked -> compareSelection - photo.id
                                    compareSelection.size < 2 -> compareSelection + photo.id
                                    else -> listOf(compareSelection.last(), photo.id)
                                }
                            } else {
                                viewingBatch = batch
                            }
                        },
                ) {
                    Column {
                        LocalCropPhoto(
                            localFilePath = photo.localFilePath,
                            contentDescription = photo.cropStage.localizedLabel(),
                            modifier = Modifier.fillMaxWidth().height(180.dp),
                        )
                        Column(
                            modifier = Modifier.padding(spacing.md),
                            verticalArrangement = Arrangement.spacedBy(spacing.xs),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusBadge(text = photo.cropStage.localizedLabel(), tone = StatusTone.SUCCESS)
                                Text(
                                    text = formatEpochMillisDate(photo.photoDateEpochMs, language),
                                    style = AppTheme.typography.caption,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = photo.category.localizedLabel(),
                                style = AppTheme.typography.label,
                                color = colors.onSurface,
                            )
                            if (photo.notes.isNotBlank()) {
                                Text(
                                    text = photo.notes,
                                    style = AppTheme.typography.body,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCompareDialog && compareSelection.size == 2) {
        val pair = photos.filter { it.id in compareSelection }.sortedBy { it.photoDateEpochMs }
        if (pair.size == 2) {
            ComparePhotosDialog(
                before = pair[0],
                after = pair[1],
                language = language,
                onDismiss = { showCompareDialog = false },
            )
        }
    }

    viewingBatch?.let { selectedBatch ->
        PhotoViewerDialog(
            photos = selectedBatch.photos,
            cropType = establishment.cropType,
            language = language,
            onDismiss = { viewingBatch = null },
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
                viewingBatch = null
            },
            onDelete = { targetPhoto ->
                onEvent(FarmUiEvent.DeleteProgressPhoto(targetPhoto.id))
                val remaining = selectedBatch.photos.filterNot { it.id == targetPhoto.id }
                viewingBatch = if (remaining.isEmpty()) null else selectedBatch.copy(cover = remaining.first(), photos = remaining)
            },
        )
    }
}

private const val MAX_PROGRESS_PHOTOS = 5

@OptIn(ExperimentalTime::class)
@Composable
fun AddProgressPhotoSheet(
    cropType: CropType,
    language: AppLanguage,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (localPaths: List<String>, dateMillis: Long, stage: CropStage, category: PhotoCategory, notes: String) -> Unit,
) {
    val spacing = AppTheme.spacing
    val stages = CropStagePolicy.stagesFor(cropType)
    var selectedPaths by remember { mutableStateOf<List<String>>(emptyList()) }
    var previewPath by remember { mutableStateOf<String?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }
    var mediaError by remember { mutableStateOf<String?>(null) }
    var stage by remember { mutableStateOf(stages.first()) }
    var category by remember { mutableStateOf(PhotoCategory.GENERAL_GROWTH) }
    var dateMillis by remember { mutableLongStateOf(Clock.System.now().toEpochMilliseconds()) }
    var notes by remember { mutableStateOf("") }

    val launcher = rememberMediaLauncher { result ->
        when (result) {
            is MediaPickResult.Success -> {
                val remaining = (MAX_PROGRESS_PHOTOS - selectedPaths.size).coerceAtLeast(0)
                if (remaining > 0) {
                    selectedPaths = (selectedPaths + result.media.map { it.localPath }.take(remaining))
                        .distinct()
                        .take(MAX_PROGRESS_PHOTOS)
                }
                permissionDenied = false
                mediaError = null
            }
            MediaPickResult.Cancelled -> Unit
            is MediaPickResult.PermissionDenied -> permissionDenied = true
            is MediaPickResult.Error -> mediaError = result.reason
        }
    }

    val remainingPhotos = (MAX_PROGRESS_PHOTOS - selectedPaths.size).coerceAtLeast(0)
    val stageLabels = stages.associateWith { it.localizedLabel() }
    val catLabels = PhotoCategory.entries.associateWith { it.localizedLabel() }

    AppModalBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.photo_add_title),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            if (remainingPhotos > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = { launcher.launchCamera() },
                        shape = AppTheme.shapes.button,
                        color = AppTheme.colors.primaryContainer,
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            CompositionLocalProvider(LocalContentColor provides AppTheme.colors.onPrimaryContainer) {
                                AppGlyph(kind = AppGlyphKind.CAMERA, size = 20.dp)
                                Spacer(modifier = Modifier.width(spacing.xs))
                                Text(
                                    text = if (selectedPaths.isEmpty()) {
                                        stringResource(Res.string.photo_take_camera)
                                    } else {
                                        "${stringResource(Res.string.fert_add_more_photo)} (${selectedPaths.size}/$MAX_PROGRESS_PHOTOS)"
                                    },
                                    style = AppTheme.typography.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = {
                            launcher.launchGallery(
                                allowMultiple = remainingPhotos > 1,
                                maxItems = remainingPhotos,
                            )
                        },
                        shape = AppTheme.shapes.button,
                        color = AppTheme.colors.surfaceVariant,
                        border = BorderStroke(1.dp, AppTheme.colors.outlineVariant),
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

            AnimatedVisibility(visible = permissionDenied) {
                WarningMessage(message = stringResource(Res.string.photo_permission_denied))
            }
            mediaError?.let {
                WarningMessage(message = it)
            }

            if (selectedPaths.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${selectedPaths.size}/$MAX_PROGRESS_PHOTOS",
                        style = AppTheme.typography.caption,
                        color = AppTheme.colors.onSurfaceVariant,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    selectedPaths.forEach { path ->
                        Box(modifier = Modifier.size(96.dp)) {
                            LocalCropPhoto(
                                localFilePath = path,
                                contentDescription = stringResource(Res.string.photo_preview_title),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(AppTheme.shapes.card)
                                    .clickable { previewPath = path },
                            )
                            Surface(
                                onClick = { selectedPaths = selectedPaths - path },
                                shape = CircleShape,
                                color = AppTheme.colors.surface.copy(alpha = 0.9f),
                                contentColor = AppTheme.colors.onSurface,
                                border = BorderStroke(1.dp, AppTheme.colors.outlineVariant),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(24.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    AppGlyph(
                                        kind = AppGlyphKind.CLOSE,
                                        size = 14.dp,
                                        contentDescription = stringResource(Res.string.fert_remove_photo),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            previewPath?.let { path ->
                Dialog(
                    onDismissRequest = { previewPath = null },
                    properties = DialogProperties(usePlatformDefaultWidth = false),
                ) {
                    Surface(
                        color = AppTheme.colors.background,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            LocalCropPhoto(
                                localFilePath = path,
                                contentDescription = stringResource(Res.string.photo_preview_title),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize(),
                            )
                            IconButton(
                                onClick = { previewPath = null },
                                modifier = Modifier.align(Alignment.TopEnd).padding(spacing.md),
                            ) {
                                CompositionLocalProvider(LocalContentColor provides AppTheme.colors.onSurface) {
                                    AppGlyph(
                                        kind = AppGlyphKind.CLOSE,
                                        size = 24.dp,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AppDatePickerField(
                label = stringResource(Res.string.photo_date_label),
                formattedDate = formatEpochMillisDate(dateMillis, language),
                initialSelectedMillis = dateMillis,
                onDateSelected = { dateMillis = it },
                modifier = Modifier.fillMaxWidth(),
            )
            AppDropdown(
                label = stringResource(Res.string.photo_stage_label),
                options = stages,
                selectedOption = stage,
                optionLabel = { stageLabels[it].orEmpty() },
                onSelect = { stage = it },
            )
            AppDropdown(
                label = stringResource(Res.string.photo_category_label),
                options = PhotoCategory.entries,
                selectedOption = category,
                optionLabel = { catLabels[it].orEmpty() },
                onSelect = { category = it },
            )
            AppTextArea(
                value = notes,
                onValueChange = { notes = it },
                label = stringResource(Res.string.farm_notes_label),
            )

            PrimaryButton(
                text = stringResource(Res.string.action_save),
                onClick = { onSave(selectedPaths, dateMillis, stage, category, notes) },
                enabled = !isSubmitting && selectedPaths.isNotEmpty(),
                loading = isSubmitting,
                fullWidth = true,
            )
        }
    }
}

@Composable
private fun ComparePhotosDialog(
    before: CropProgressPhoto,
    after: CropProgressPhoto,
    language: AppLanguage,
    onDismiss: () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().background(colors.background),
            color = colors.background,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(spacing.lg),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.photo_compare_title),
                        style = AppTheme.typography.headline,
                        color = colors.onBackground,
                    )
                    IconButton(onClick = onDismiss) {
                        AppGlyph(kind = AppGlyphKind.CLOSE)
                    }
                }
                TwoPaneLayout(
                    firstPane = {
                        ComparePhotoCard(
                            badge = stringResource(Res.string.photo_before_label),
                            photo = before,
                            language = language,
                        )
                    },
                    secondPane = {
                        ComparePhotoCard(
                            badge = stringResource(Res.string.photo_after_label),
                            photo = after,
                            language = language,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun ComparePhotoCard(
    badge: String,
    photo: CropProgressPhoto,
    language: AppLanguage,
) {
    val spacing = AppTheme.spacing
    val colors = AppTheme.colors
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusBadge(text = badge, tone = StatusTone.INFO)
                Text(
                    text = formatEpochMillisDate(photo.photoDateEpochMs, language),
                    style = AppTheme.typography.label,
                    color = colors.primary,
                )
            }
            LocalCropPhoto(
                localFilePath = photo.localFilePath,
                contentDescription = badge,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().height(240.dp),
            )
            Text(text = photo.cropStage.localizedLabel(), style = AppTheme.typography.title, color = colors.onSurface)
            if (photo.notes.isNotBlank()) {
                Text(text = photo.notes, style = AppTheme.typography.body, color = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun PhotoViewerDialog(
    photos: List<CropProgressPhoto>,
    cropType: CropType,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSaveMetadata: (CropProgressPhoto, CropStage, PhotoCategory, Long, String) -> Unit,
    onDelete: (CropProgressPhoto) -> Unit,
) {
    if (photos.isEmpty()) return
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val stages = CropStagePolicy.stagesFor(cropType)
    var currentIndex by remember(photos) { mutableIntStateOf(0) }
    val safeIndex = currentIndex.coerceIn(0, photos.lastIndex)
    val photo = photos[safeIndex]

    var editing by remember(photo.id) { mutableStateOf(false) }
    var stage by remember(photo.id) { mutableStateOf(photo.cropStage) }
    var category by remember(photo.id) { mutableStateOf(photo.category) }
    var dateMillis by remember(photo.id) { mutableLongStateOf(photo.photoDateEpochMs) }
    var notes by remember(photo.id) { mutableStateOf(photo.notes) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val stageLabels = stages.associateWith { it.localizedLabel() }
    val catLabels = PhotoCategory.entries.associateWith { it.localizedLabel() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(spacing.lg),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        Text(
                            text = formatEpochMillisDate(photo.photoDateEpochMs, language),
                            style = AppTheme.typography.title,
                            color = colors.onBackground,
                        )
                        if (photos.size > 1) {
                            StatusBadge(text = "${safeIndex + 1}/${photos.size}", tone = StatusTone.INFO)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        AppGlyph(kind = AppGlyphKind.CLOSE)
                    }
                }

                LocalCropPhoto(
                    localFilePath = photo.localFilePath,
                    contentDescription = photo.cropStage.localizedLabel(),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(320.dp).clip(AppTheme.shapes.card),
                )

                if (photos.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        photos.forEachIndexed { idx, item ->
                            val selected = idx == safeIndex
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) colors.primary else colors.outlineVariant,
                                ),
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { currentIndex = idx },
                            ) {
                                LocalCropPhoto(
                                    localFilePath = item.localFilePath,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }

                if (!editing) {
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        StatusBadge(text = photo.cropStage.localizedLabel(), tone = StatusTone.SUCCESS)
                        StatusBadge(text = photo.category.localizedLabel(), tone = StatusTone.INFO)
                    }
                    if (photo.notes.isNotBlank()) {
                        Text(text = photo.notes, style = AppTheme.typography.body, color = colors.onSurface)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        OutlinedButton(
                            text = stringResource(Res.string.photo_edit_meta),
                            onClick = { editing = true },
                            modifier = Modifier.weight(1f),
                        )
                        DestructiveButton(
                            text = stringResource(Res.string.action_delete),
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    AppDatePickerField(
                        label = stringResource(Res.string.photo_date_label),
                        formattedDate = formatEpochMillisDate(dateMillis, language),
                        initialSelectedMillis = dateMillis,
                        onDateSelected = { dateMillis = it },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    AppDropdown(
                        label = stringResource(Res.string.photo_stage_label),
                        options = stages,
                        selectedOption = stage,
                        optionLabel = { stageLabels[it].orEmpty() },
                        onSelect = { stage = it },
                    )
                    AppDropdown(
                        label = stringResource(Res.string.photo_category_label),
                        options = PhotoCategory.entries,
                        selectedOption = category,
                        optionLabel = { catLabels[it].orEmpty() },
                        onSelect = { category = it },
                    )
                    AppTextArea(
                        value = notes,
                        onValueChange = { notes = it },
                        label = stringResource(Res.string.farm_notes_label),
                    )
                    PrimaryButton(
                        text = stringResource(Res.string.action_save),
                        onClick = { onSaveMetadata(photo, stage, category, dateMillis, notes) },
                        fullWidth = true,
                    )
                }
            }
        }
    }

    if (showDeleteConfirm) {
        DestructiveConfirmationDialog(
            title = stringResource(Res.string.photo_delete_confirm_title),
            description = stringResource(Res.string.photo_delete_confirm_desc),
            onConfirm = {
                showDeleteConfirm = false
                onDelete(photo)
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }
}
