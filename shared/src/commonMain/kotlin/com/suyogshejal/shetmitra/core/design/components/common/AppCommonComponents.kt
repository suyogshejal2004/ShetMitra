package com.suyogshejal.shetmitra.core.design.components.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.feedback.EmptySearchState
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.components.inputs.AppSearchField
import com.suyogshejal.shetmitra.core.design.components.loading.DeterminateProgressBar
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.cd_collapse_section
import shetmitra.shared.generated.resources.cd_expand_section

enum class StatusTone {
    SUCCESS,
    WARNING,
    INFO,
    ERROR,
}

@Composable
fun AppBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Text(
        text = text,
        style = AppTheme.typography.caption,
        color = colors.onPrimaryContainer,
        modifier = modifier
            .clip(AppTheme.shapes.smallControl)
            .background(colors.primaryContainer)
            .padding(horizontal = AppTheme.spacing.sm, vertical = AppTheme.spacing.xxs),
    )
}

@Composable
fun StatusBadge(
    text: String,
    tone: StatusTone,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val (container, content) = when (tone) {
        StatusTone.SUCCESS -> colors.successContainer to colors.onSuccessContainer
        StatusTone.WARNING -> colors.warningContainer to colors.onWarningContainer
        StatusTone.INFO -> colors.infoContainer to colors.onInfoContainer
        StatusTone.ERROR -> colors.errorContainer to colors.onErrorContainer
    }
    Text(
        text = text,
        style = AppTheme.typography.label,
        color = content,
        modifier = modifier
            .clip(AppTheme.shapes.smallControl)
            .background(container)
            .padding(horizontal = AppTheme.spacing.md, vertical = AppTheme.spacing.xs),
    )
}

@Composable
fun AppChip(
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val chipModifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Text(
        text = label,
        style = AppTheme.typography.label,
        color = colors.onSecondaryContainer,
        modifier = chipModifier
            .clip(AppTheme.shapes.smallControl)
            .background(colors.secondaryContainer)
            .padding(horizontal = AppTheme.spacing.md, vertical = AppTheme.spacing.xs),
    )
}

@Composable
fun AppDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.fillMaxWidth(),
        thickness = 1.dp,
        color = AppTheme.colors.outlineVariant,
    )
}

@Composable
fun Avatar(
    initials: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    val colors = AppTheme.colors
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(colors.primaryContainer)
            .border(1.dp, colors.outlineVariant, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials.take(2).uppercase(),
            style = AppTheme.typography.label,
            color = colors.onPrimaryContainer,
        )
    }
}

@Composable
fun AvatarGroup(
    initialsList: List<String>,
    modifier: Modifier = Modifier,
    maxVisible: Int = 3,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy((-8).dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        initialsList.take(maxVisible).forEach { initials ->
            Avatar(initials = initials, size = 36.dp)
        }
        val extra = initialsList.size - maxVisible
        if (extra > 0) {
            Avatar(initials = "+$extra", size = 36.dp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTooltip(
    text: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val state = rememberTooltipState()
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = {
            PlainTooltip(
                containerColor = AppTheme.colors.inverseSurface,
                contentColor = AppTheme.colors.inverseOnSurface,
            ) {
                Text(text = text, style = AppTheme.typography.caption)
            }
        },
        state = state,
        modifier = modifier,
        content = content,
    )
}

@Composable
fun ProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    DeterminateProgressBar(progress = progress, modifier = modifier)
}

@Composable
fun StepIndicator(
    steps: List<String>,
    currentStep: Int,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm),
    ) {
        steps.forEachIndexed { index, title ->
            val active = index <= currentStep
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .size(height = 4.dp, width = Dp.Unspecified)
                        .clip(AppTheme.shapes.smallControl)
                        .background(if (active) colors.primary else colors.surfaceVariant),
                )
                Text(
                    text = title,
                    style = AppTheme.typography.caption,
                    color = if (active) colors.primary else colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun ExpandableSection(
    title: String,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    content: @Composable () -> Unit,
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    val colors = AppTheme.colors
    val toggleCd = stringResource(
        if (expanded) Res.string.cd_collapse_section else Res.string.cd_expand_section
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(vertical = AppTheme.spacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = title, style = AppTheme.typography.title, color = colors.onSurface)
            AppGlyph(
                kind = if (expanded) AppGlyphKind.CHEVRON_DOWN else AppGlyphKind.CHEVRON_RIGHT,
                contentDescription = toggleCd,
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = AppTheme.spacing.xs)) {
                content()
            }
        }
    }
}

@Composable
fun <T> SearchableList(
    items: List<T>,
    searchPlaceholder: String,
    itemText: (T) -> String,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(items, query) {
        if (query.isBlank()) items else items.filter { itemText(it).contains(query, ignoreCase = true) }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
    ) {
        AppSearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = searchPlaceholder,
        )
        if (filtered.isEmpty()) {
            EmptySearchState()
        } else {
            filtered.forEach { item ->
                itemContent(item)
            }
        }
    }
}

@Composable
fun <T> ResponsiveGrid(
    items: List<T>,
    columns: Int = 2,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit,
) {
    val safeColumns = columns.coerceAtLeast(1)
    val spacing = AppTheme.spacing
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        items.chunked(safeColumns).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                rowItems.forEach { item ->
                    Box(modifier = Modifier.weight(1f)) {
                        itemContent(item)
                    }
                }
                repeat(safeColumns - rowItems.size) {
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
