package com.suyogshejal.shetmitra.core.design.components.loading

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.theme.AppTheme

@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    shape: Shape = AppTheme.shapes.smallControl,
    animated: Boolean = true,
) {
    val brush = rememberShimmerBrush(animated = animated)
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush),
    )
}

@Composable
fun SkeletonText(
    modifier: Modifier = Modifier,
    lines: Int = 1,
    lastLineFraction: Float = 0.65f,
    lineHeight: Dp = 14.dp,
    animated: Boolean = true,
) {
    val spacing = AppTheme.spacing
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        repeat(lines.coerceAtLeast(1)) { index ->
            val fraction = if (index == lines - 1 && lines > 1) lastLineFraction else 1f
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(lineHeight),
                animated = animated,
            )
        }
    }
}

@Composable
fun SkeletonCircle(
    size: Dp,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
) {
    SkeletonBox(
        modifier = modifier.size(size),
        shape = CircleShape,
        animated = animated,
    )
}

@Composable
fun SkeletonAvatar(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
) {
    SkeletonCircle(size = size, modifier = modifier, animated = animated)
}

@Composable
fun SkeletonImage(
    height: Dp = 140.dp,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
) {
    SkeletonBox(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = AppTheme.shapes.card,
        animated = animated,
    )
}

@Composable
fun SkeletonCard(
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    content: @Composable () -> Unit = {
        SkeletonText(lines = 3, animated = animated)
    },
) {
    val colors = AppTheme.colors
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = AppTheme.shapes.card,
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = AppTheme.elevation.card),
    ) {
        Column(modifier = Modifier.padding(AppTheme.spacing.lg)) {
            content()
        }
    }
}

@Composable
fun SkeletonListItem(
    modifier: Modifier = Modifier,
    animated: Boolean = true,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
    ) {
        SkeletonAvatar(size = 40.dp, animated = animated)
        SkeletonText(
            modifier = Modifier.weight(1f),
            lines = 2,
            lastLineFraction = 0.55f,
            animated = animated,
        )
    }
}

@Composable
fun SkeletonProfile(
    modifier: Modifier = Modifier,
    animated: Boolean = true,
) {
    SkeletonCard(modifier = modifier, animated = animated) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.lg),
        ) {
            SkeletonAvatar(size = 56.dp, animated = animated)
            SkeletonText(
                modifier = Modifier.weight(1f),
                lines = 2,
                lastLineFraction = 0.5f,
                animated = animated,
            )
        }
    }
}

@Composable
fun SkeletonStatisticCard(
    modifier: Modifier = Modifier,
    animated: Boolean = true,
) {
    SkeletonCard(modifier = modifier, animated = animated) {
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(12.dp),
            animated = animated,
        )
        Spacer(Modifier.height(AppTheme.spacing.md))
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth(0.35f)
                .height(26.dp),
            animated = animated,
        )
        Spacer(Modifier.height(AppTheme.spacing.sm))
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(12.dp),
            animated = animated,
        )
    }
}

@Composable
fun SkeletonDashboard(
    modifier: Modifier = Modifier,
    animated: Boolean = true,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
        ) {
            SkeletonStatisticCard(modifier = Modifier.weight(1f), animated = animated)
            SkeletonStatisticCard(modifier = Modifier.weight(1f), animated = animated)
        }
        SkeletonCard(animated = animated) {
            SkeletonListItem(animated = animated)
            Spacer(Modifier.height(AppTheme.spacing.md))
            SkeletonListItem(animated = animated)
        }
    }
}

@Composable
fun SkeletonForm(
    fields: Int = 3,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.lg),
    ) {
        repeat(fields.coerceAtLeast(1)) {
            Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)) {
                SkeletonBox(
                    modifier = Modifier
                        .width(100.dp)
                        .height(12.dp),
                    animated = animated,
                )
                SkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = AppTheme.shapes.input,
                    animated = animated,
                )
            }
        }
    }
}

@Composable
fun SkeletonGrid(
    columns: Int = 2,
    rows: Int = 2,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
) {
    val spacing = AppTheme.spacing
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        repeat(rows.coerceAtLeast(1)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                repeat(columns.coerceAtLeast(1)) {
                    SkeletonStatisticCard(modifier = Modifier.weight(1f), animated = animated)
                }
            }
        }
    }
}
