package com.suyogshejal.shetmitra.core.design.components.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.theme.AppTheme

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    OutlinedCard(modifier = modifier, content = content)
}

@Composable
fun ElevatedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AppTheme.colors
    Card(
        modifier = modifier,
        shape = AppTheme.shapes.card,
        colors = CardDefaults.cardColors(
            containerColor = colors.surface,
            contentColor = colors.onSurface,
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = AppTheme.elevation.raised,
        ),
    ) {
        Column(
            modifier = Modifier.padding(AppTheme.spacing.lg),
            content = content,
        )
    }
}

@Composable
fun OutlinedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AppTheme.colors
    Card(
        modifier = modifier,
        shape = AppTheme.shapes.card,
        colors = CardDefaults.cardColors(
            containerColor = colors.surface,
            contentColor = colors.onSurface,
        ),
        border = BorderStroke(1.dp, colors.outlineVariant),
        elevation = CardDefaults.cardElevation(
            defaultElevation = AppTheme.elevation.card,
        ),
    ) {
        Column(
            modifier = Modifier.padding(AppTheme.spacing.lg),
            content = content,
        )
    }
}

@Composable
fun FilledCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AppTheme.colors
    Card(
        modifier = modifier,
        shape = AppTheme.shapes.card,
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceContainer,
            contentColor = colors.onSurface,
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = AppTheme.elevation.none,
        ),
    ) {
        Column(
            modifier = Modifier.padding(AppTheme.spacing.lg),
            content = content,
        )
    }
}

@Composable
fun InteractiveCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AppTheme.colors
    Card(
        modifier = modifier.clickable(enabled = enabled, onClick = onClick),
        shape = AppTheme.shapes.card,
        colors = CardDefaults.cardColors(
            containerColor = colors.surface,
            contentColor = colors.onSurface,
        ),
        border = BorderStroke(1.dp, colors.outlineVariant),
        elevation = CardDefaults.cardElevation(
            defaultElevation = AppTheme.elevation.card,
        ),
    ) {
        Column(
            modifier = Modifier.padding(AppTheme.spacing.lg),
            content = content,
        )
    }
}

@Composable
fun SectionContainer(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AppTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppTheme.shapes.largeContainer,
        color = colors.surfaceContainer,
        contentColor = colors.onSurface,
        tonalElevation = AppTheme.elevation.none,
    ) {
        Column(
            modifier = Modifier.padding(AppTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = AppTheme.typography.title,
                    color = colors.onSurface,
                )
                if (trailing != null) trailing()
            }
            content()
        }
    }
}

@Composable
fun InformationCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = AppTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppTheme.shapes.card,
        color = colors.infoContainer,
        contentColor = colors.onInfoContainer,
    ) {
        Row(
            modifier = Modifier.padding(AppTheme.spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
            verticalAlignment = Alignment.Top,
        ) {
            if (leadingIcon != null) leadingIcon()
            Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)) {
                Text(
                    text = title,
                    style = AppTheme.typography.title,
                    color = colors.onInfoContainer,
                )
                Text(
                    text = description,
                    style = AppTheme.typography.body,
                    color = colors.onInfoContainer,
                )
            }
        }
    }
}

@Composable
fun StatisticCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val colors = AppTheme.colors
    OutlinedCard(modifier = modifier) {
        Text(
            text = label,
            style = AppTheme.typography.label,
            color = colors.onSurfaceVariant,
        )
        Text(
            text = value,
            style = AppTheme.typography.headline,
            color = colors.primary,
            modifier = Modifier.padding(vertical = AppTheme.spacing.xs),
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = AppTheme.typography.caption,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun ActionCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = AppTheme.colors
    InteractiveCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
        ) {
            if (leadingIcon != null) leadingIcon()
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xxs),
            ) {
                Text(
                    text = title,
                    style = AppTheme.typography.title,
                    color = colors.onSurface,
                )
                Text(
                    text = subtitle,
                    style = AppTheme.typography.body,
                    color = colors.onSurfaceVariant,
                )
            }
            AppGlyph(kind = AppGlyphKind.CHEVRON_RIGHT)
        }
    }
}

@Composable
fun ListItemCard(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val cardModifier = if (onClick != null) {
        modifier.fillMaxWidth().clickable(onClick = onClick)
    } else {
        modifier.fillMaxWidth()
    }
    OutlinedCard(modifier = cardModifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
        ) {
            if (leading != null) leading()
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xxs),
            ) {
                Text(
                    text = title,
                    style = AppTheme.typography.title,
                    color = colors.onSurface,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = AppTheme.typography.body,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            if (trailing != null) trailing()
        }
    }
}
