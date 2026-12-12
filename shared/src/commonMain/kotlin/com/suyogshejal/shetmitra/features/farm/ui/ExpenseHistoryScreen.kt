package com.suyogshejal.shetmitra.features.farm.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.buttons.AppFloatingActionButton
import com.suyogshejal.shetmitra.core.design.components.cards.OutlinedCard
import com.suyogshejal.shetmitra.core.design.components.cards.StatisticCard
import com.suyogshejal.shetmitra.core.design.components.common.StatusBadge
import com.suyogshejal.shetmitra.core.design.components.common.StatusTone
import com.suyogshejal.shetmitra.core.design.components.dialogs.DestructiveConfirmationDialog
import com.suyogshejal.shetmitra.core.design.components.feedback.EmptyState
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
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
import shetmitra.shared.generated.resources.expense_add_title
import shetmitra.shared.generated.resources.expense_empty_history
import shetmitra.shared.generated.resources.expense_empty_history_desc
import shetmitra.shared.generated.resources.expense_history_title
import shetmitra.shared.generated.resources.expense_scope_general
import shetmitra.shared.generated.resources.expense_total_farm
import shetmitra.shared.generated.resources.fert_view_details
import shetmitra.shared.generated.resources.wizard_edit

@Composable
fun ExpenseHistoryScreen(
    uiState: FarmUiState,
    language: AppLanguage,
    onAddExpense: () -> Unit,
    onPreviewExpense: (ExpenseSession) -> Unit,
    onEditExpense: (ExpenseSession) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onBack: () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val expenses = uiState.farmExpenseSessions
    val total = expenses.sumOf { it.amount }
    var deleteId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize().background(colors.background),
        containerColor = colors.background,
        topBar = {
            AppTopBar(
                title = stringResource(Res.string.expense_history_title),
                onNavigateBack = onBack,
            )
        },
        floatingActionButton = {
            AppFloatingActionButton(
                onClick = onAddExpense,
                contentDescription = stringResource(Res.string.expense_add_title),
            ) {
                AppGlyph(kind = AppGlyphKind.ADD, size = 24.dp)
            }
        },
    ) { innerPadding ->
        CenteredMaxWidthContainer(maxWidth = 640.dp) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(spacing.md)
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                StatisticCard(
                    label = stringResource(Res.string.expense_total_farm),
                    value = LocaleFormatter.formatCurrency(total, uiState.currencyCode, language),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (expenses.isEmpty()) {
                    EmptyState(
                        title = stringResource(Res.string.expense_empty_history),
                        description = stringResource(Res.string.expense_empty_history_desc),
                        primaryActionLabel = stringResource(Res.string.expense_add_title),
                        onPrimaryAction = onAddExpense,
                    )
                } else {
                    expenses.forEach { session ->
                        val cropName = session.establishmentId?.let { eid ->
                            uiState.establishments.firstOrNull { it.id == eid }?.resolvedDisplayName()
                        }
                        ExpenseSessionCard(
                            session = session,
                            scopeLabel = cropName ?: stringResource(Res.string.expense_scope_general),
                            currencyCode = uiState.currencyCode,
                            language = language,
                            onPreview = { onPreviewExpense(session) },
                            onEdit = { onEditExpense(session) },
                            onDelete = { deleteId = session.id },
                        )
                    }
                }
            }
        }
    }

    deleteId?.let { id ->
        DestructiveConfirmationDialog(
            title = stringResource(Res.string.delete_session_title),
            description = stringResource(Res.string.delete_session_desc),
            onConfirm = {
                onDeleteExpense(id)
                deleteId = null
            },
            onDismiss = { deleteId = null },
        )
    }
}

@Composable
fun ExpenseSessionCard(
    session: ExpenseSession,
    scopeLabel: String,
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.primaryContainer,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(LocalContentColor provides colors.onPrimaryContainer) {
                        AppGlyph(kind = session.category.glyphKind(), size = 20.dp)
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    Text(
                        text = session.resolvedCategoryLabel(),
                        style = typography.title,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    StatusBadge(text = scopeLabel, tone = StatusTone.INFO)
                }
                Text(
                    text = formatEpochMillisDate(session.occurredAtEpochMs, language),
                    style = typography.caption,
                    color = colors.onSurfaceVariant,
                )
            }

            Text(
                text = LocaleFormatter.formatCurrency(session.amount, currencyCode, language),
                style = typography.title,
                color = colors.primary,
            )

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(32.dp),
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
    }
}
