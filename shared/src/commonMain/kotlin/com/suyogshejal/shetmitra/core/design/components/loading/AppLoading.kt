package com.suyogshejal.shetmitra.core.design.components.loading

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.cd_loading

@Composable
fun SmallLoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = AppTheme.colors.primary,
) {
    CircularIndicator(size = 16.dp, strokeWidth = 2.dp, color = color, modifier = modifier)
}

@Composable
fun StandardLoadingIndicator(
    label: String? = null,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
    ) {
        CircularIndicator(size = 24.dp, strokeWidth = 2.5.dp, color = colors.primary)
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = AppTheme.typography.body,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun LargeLoadingIndicator(
    label: String? = null,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
    ) {
        CircularIndicator(size = 44.dp, strokeWidth = 4.dp, color = colors.primary)
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = AppTheme.typography.body,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun ButtonLoadingIndicator(
    color: Color,
    modifier: Modifier = Modifier,
) {
    CircularIndicator(size = 18.dp, strokeWidth = 2.dp, color = color, modifier = modifier)
}

@Composable
private fun CircularIndicator(
    size: Dp,
    strokeWidth: Dp,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val cd = stringResource(Res.string.cd_loading)
    CircularProgressIndicator(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = cd },
        strokeWidth = strokeWidth,
        color = color,
        trackColor = AppTheme.colors.surfaceVariant,
        strokeCap = StrokeCap.Round,
    )
}

@Composable
fun DeterminateProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = modifier.fillMaxWidth(),
        color = colors.primary,
        trackColor = colors.surfaceVariant,
        strokeCap = StrokeCap.Round,
    )
}

@Composable
fun IndeterminateProgressBar(
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    LinearProgressIndicator(
        modifier = modifier.fillMaxWidth(),
        color = colors.primary,
        trackColor = colors.surfaceVariant,
        strokeCap = StrokeCap.Round,
    )
}

/**
 * Theme-aware shimmer brush with a static fallback when [animated] is false
 * (e.g. reduced-motion mode).
 */
@Composable
fun rememberShimmerBrush(animated: Boolean = true): Brush {
    val colors = AppTheme.colors
    val base = colors.surfaceVariant
    if (!animated) {
        return SolidColor(base)
    }
    val highlight = colors.surfaceContainer
    val transition = rememberInfiniteTransition(label = "shimmer")
    val offset by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerOffset",
    )
    return Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(offset, 0f),
        end = Offset(offset + 300f, 180f),
    )
}
