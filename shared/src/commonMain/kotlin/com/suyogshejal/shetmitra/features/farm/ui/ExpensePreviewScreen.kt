package com.suyogshejal.shetmitra.features.farm.ui

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.cards.FilledCard
import com.suyogshejal.shetmitra.core.design.components.cards.OutlinedCard
import com.suyogshejal.shetmitra.core.design.components.common.StatusBadge
import com.suyogshejal.shetmitra.core.design.components.common.StatusTone
import com.suyogshejal.shetmitra.core.design.components.dialogs.DestructiveConfirmationDialog
import com.suyogshejal.shetmitra.core.design.components.feedback.EmptyState
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.navigation.AppTopBar
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.features.farm.domain.ExpenseSession
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.LocaleFormatter
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_delete
import shetmitra.shared.generated.resources.delete_session_desc
import shetmitra.shared.generated.resources.delete_session_title
import shetmitra.shared.generated.resources.expense_amount_label
import shetmitra.shared.generated.resources.expense_category_label
import shetmitra.shared.generated.resources.expense_date_label
import shetmitra.shared.generated.resources.expense_notes_label
import shetmitra.shared.generated.resources.expense_photos_label
import shetmitra.shared.generated.resources.expense_preview_title
import shetmitra.shared.generated.resources.expense_scope_general
import shetmitra.shared.generated.resources.expense_scope_label
import shetmitra.shared.generated.resources.photo_preview_title
import shetmitra.shared.generated.resources.wizard_back
import shetmitra.shared.generated.resources.wizard_edit
import shetmitra.shared.generated.resources.workspace_empty_records_title

@Composable
fun ExpensePreviewScreen(
    uiState: FarmUiState,
    sessionId: String?,
    language: AppLanguage,
    onEdit: (ExpenseSession) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    val session = uiState.farmExpenseSessions.firstOrNull { it.id == sessionId }
        ?: uiState.expenseSessions.firstOrNull { it.id == sessionId }

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var previewPhotoPath by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize().background(colors.background),
        containerColor = colors.background,
        topBar = {
            AppTopBar(
                title = stringResource(Res.string.expense_preview_title),
                onNavigateBack = onBack,
            )
        },
        bottomBar = {
            if (session != null) {
                Surface(color = colors.surface, shadowElevation = 8.dp) {
                    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                        HorizontalDivider(color = colors.outlineVariant)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.md, vertical = spacing.sm),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        ) {
                            OutlinedButton(
                                text = stringResource(Res.string.action_delete),
                                onClick = { showDeleteConfirm = true },
                                modifier = Modifier.weight(1f),
                            )
                            PrimaryButton(
                                text = stringResource(Res.string.wizard_edit),
                                onClick = { onEdit(session) },
                                modifier = Modifier.weight(1.4f),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        CenteredMaxWidthContainer(maxWidth = 640.dp) {
            if (session == null) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding).padding(spacing.lg),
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
                val categoryLabel = session.resolvedCategoryLabel()
                val cropName = session.establishmentId?.let { eid ->
                    uiState.establishments.firstOrNull { it.id == eid }?.resolvedDisplayName()
                }
                val scopeLabel = cropName ?: stringResource(Res.string.expense_scope_general)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = spacing.md, vertical = spacing.sm)
                        .animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    FilledCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.md),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.primaryContainer,
                                modifier = Modifier.size(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CompositionLocalProvider(LocalContentColor provides colors.onPrimaryContainer) {
                                        AppGlyph(kind = session.category.glyphKind(), size = 22.dp)
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                StatusBadge(text = scopeLabel, tone = StatusTone.INFO)
                                Text(
                                    text = categoryLabel,
                                    style = typography.title.copy(fontWeight = FontWeight.Bold),
                                    color = colors.onSurface,
                                )
                            }
                            Text(
                                text = LocaleFormatter.formatCurrency(session.amount, uiState.currencyCode, language),
                                style = typography.headline.copy(fontWeight = FontWeight.Bold),
                                color = colors.primary,
                            )
                        }
                    }

                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            ExpenseDetailRow(
                                label = stringResource(Res.string.expense_date_label),
                                value = formatEpochMillisDate(session.occurredAtEpochMs, language),
                            )
                            HorizontalDivider(color = colors.outlineVariant)
                            ExpenseDetailRow(
                                label = stringResource(Res.string.expense_category_label),
                                value = categoryLabel,
                            )
                            HorizontalDivider(color = colors.outlineVariant)
                            ExpenseDetailRow(
                                label = stringResource(Res.string.expense_scope_label),
                                value = scopeLabel,
                            )
                            HorizontalDivider(color = colors.outlineVariant)
                            ExpenseDetailRow(
                                label = stringResource(Res.string.expense_amount_label),
                                value = LocaleFormatter.formatCurrency(session.amount, uiState.currencyCode, language),
                            )
                        }
                    }

                    if (session.notes.isNotBlank()) {
                        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                                Text(
                                    text = stringResource(Res.string.expense_notes_label),
                                    style = typography.label,
                                    color = colors.onSurfaceVariant,
                                )
                                Text(
                                    text = session.notes,
                                    style = typography.body,
                                    color = colors.onSurface,
                                )
                            }
                        }
                    }

                    if (session.photoUris.isNotEmpty()) {
                        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                                Text(
                                    text = stringResource(Res.string.expense_photos_label),
                                    style = typography.label,
                                    color = colors.onSurfaceVariant,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                ) {
                                    session.photoUris.forEach { path ->
                                        LocalCropPhoto(
                                            localFilePath = path,
                                            contentDescription = stringResource(Res.string.photo_preview_title),
                                            modifier = Modifier
                                                .size(104.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { previewPhotoPath = path },
                                        )
                                    }
                                }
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

    previewPhotoPath?.let { path ->
        Dialog(
            onDismissRequest = { previewPhotoPath = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.onSurface.copy(alpha = 0.92f))
                    .clickable { previewPhotoPath = null }
                    .padding(spacing.lg),
                contentAlignment = Alignment.Center,
            ) {
                LocalCropPhoto(
                    localFilePath = path,
                    contentDescription = stringResource(Res.string.photo_preview_title),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun ExpenseDetailRow(
    label: String,
    value: String,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = typography.body, color = colors.onSurfaceVariant)
        Text(
            text = value,
            style = typography.label.copy(fontWeight = FontWeight.SemiBold),
            color = colors.onSurface,
        )
    }
}
