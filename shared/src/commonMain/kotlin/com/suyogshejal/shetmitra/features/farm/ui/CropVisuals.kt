package com.suyogshejal.shetmitra.features.farm.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.features.farm.domain.CropVisualKind
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_expense
import shetmitra.shared.generated.resources.action_fertilizer
import shetmitra.shared.generated.resources.action_harvest
import shetmitra.shared.generated.resources.action_irrigation
import shetmitra.shared.generated.resources.action_photo
import shetmitra.shared.generated.resources.action_spray

/**
 * Renders the bundled 3D WebP crop image when [imageRes] is present, or falls back
 * to theme-aware Compose Canvas agricultural artwork for custom crops.
 */
@Composable
fun CropArtwork(
    kind: CropVisualKind,
    modifier: Modifier = Modifier,
    shape: Shape = AppTheme.shapes.card,
    imageRes: DrawableResource? = null,
    contentDescription: String? = null,
) {
    val colors = AppTheme.colors
    val primary = colors.primary
    val secondary = colors.secondary
    val accent = when (kind) {
        CropVisualKind.POMEGRANATE, CropVisualKind.VEGETABLE -> colors.error
        CropVisualKind.SUGARCANE, CropVisualKind.FRUIT_ORCHARD -> colors.success
        CropVisualKind.GRAIN, CropVisualKind.BULB_ROOT -> colors.warning
        CropVisualKind.PULSE, CropVisualKind.COTTON_OILSEED, CropVisualKind.CUSTOM -> colors.primary
    }
    val bgTop = colors.primaryContainer
    val bgBottom = colors.secondaryContainer

    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom))),
    ) {
        if (imageRes != null) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            return@Box
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft horizon band
            drawRect(
                color = secondary.copy(alpha = 0.22f),
                topLeft = Offset(0f, h * 0.72f),
                size = Size(w, h * 0.28f),
            )

            when (kind) {
                CropVisualKind.SUGARCANE -> {
                    val stalkOffsets = listOf(0.28f, 0.45f, 0.62f, 0.76f)
                    stalkOffsets.forEachIndexed { idx, xFrac ->
                        val x = w * xFrac
                        val topY = h * (0.16f + (idx % 2) * 0.08f)
                        drawLine(
                            color = primary,
                            start = Offset(x, h * 0.85f),
                            end = Offset(x, topY),
                            strokeWidth = w * 0.055f,
                            cap = StrokeCap.Round,
                        )
                        // Nodes along cane stalk
                        listOf(0.40f, 0.56f, 0.72f).forEach { nodeY ->
                            drawLine(
                                color = colors.surface.copy(alpha = 0.7f),
                                start = Offset(x - w * 0.03f, h * nodeY),
                                end = Offset(x + w * 0.03f, h * nodeY),
                                strokeWidth = w * 0.018f,
                            )
                        }
                        // Leaf blades
                        drawLine(
                            color = accent,
                            start = Offset(x, topY + h * 0.06f),
                            end = Offset(x - w * 0.14f, topY - h * 0.04f),
                            strokeWidth = w * 0.03f,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = accent,
                            start = Offset(x, topY + h * 0.06f),
                            end = Offset(x + w * 0.14f, topY - h * 0.02f),
                            strokeWidth = w * 0.03f,
                            cap = StrokeCap.Round,
                        )
                    }
                }
                CropVisualKind.POMEGRANATE -> {
                    // Branch
                    drawLine(
                        color = secondary,
                        start = Offset(w * 0.12f, h * 0.28f),
                        end = Offset(w * 0.88f, h * 0.36f),
                        strokeWidth = w * 0.04f,
                        cap = StrokeCap.Round,
                    )
                    // Main fruit
                    val center1 = Offset(w * 0.46f, h * 0.56f)
                    val r1 = minOf(w, h) * 0.21f
                    drawCircle(color = accent.copy(alpha = 0.88f), radius = r1, center = center1)
                    drawCircle(color = colors.surface.copy(alpha = 0.25f), radius = r1 * 0.35f, center = Offset(center1.x - r1 * 0.3f, center1.y - r1 * 0.3f))
                    // Secondary fruit
                    val center2 = Offset(w * 0.70f, h * 0.50f)
                    val r2 = minOf(w, h) * 0.14f
                    drawCircle(color = accent.copy(alpha = 0.78f), radius = r2, center = center2)
                    // Leaves
                    drawOval(
                        color = primary,
                        topLeft = Offset(w * 0.22f, h * 0.18f),
                        size = Size(w * 0.20f, h * 0.10f),
                    )
                }
                CropVisualKind.GRAIN -> {
                    listOf(0.32f, 0.50f, 0.68f).forEachIndexed { idx, xFrac ->
                        val x = w * xFrac
                        val topY = h * (0.20f + (idx % 2) * 0.07f)
                        drawLine(
                            color = secondary,
                            start = Offset(x, h * 0.84f),
                            end = Offset(x, topY),
                            strokeWidth = w * 0.032f,
                            cap = StrokeCap.Round,
                        )
                        repeat(4) { step ->
                            val y = topY + step * h * 0.08f
                            drawOval(
                                color = accent,
                                topLeft = Offset(x - w * 0.06f, y),
                                size = Size(w * 0.12f, h * 0.06f),
                            )
                        }
                    }
                }
                CropVisualKind.PULSE, CropVisualKind.CUSTOM -> {
                    val stemX = w * 0.5f
                    drawLine(
                        color = primary,
                        start = Offset(stemX, h * 0.82f),
                        end = Offset(stemX, h * 0.36f),
                        strokeWidth = w * 0.045f,
                        cap = StrokeCap.Round,
                    )
                    drawOval(
                        color = primary,
                        topLeft = Offset(stemX - w * 0.22f, h * 0.34f),
                        size = Size(w * 0.22f, h * 0.14f),
                    )
                    drawOval(
                        color = accent.copy(alpha = 0.85f),
                        topLeft = Offset(stemX, h * 0.28f),
                        size = Size(w * 0.24f, h * 0.15f),
                    )
                }
                CropVisualKind.BULB_ROOT -> {
                    val center = Offset(w * 0.5f, h * 0.60f)
                    val r = minOf(w, h) * 0.20f
                    drawCircle(color = accent.copy(alpha = 0.85f), radius = r, center = center)
                    listOf(-0.08f, 0f, 0.08f).forEach { dx ->
                        drawLine(
                            color = primary,
                            start = Offset(center.x, center.y - r * 0.8f),
                            end = Offset(center.x + w * dx, h * 0.18f),
                            strokeWidth = w * 0.035f,
                            cap = StrokeCap.Round,
                        )
                    }
                }
                CropVisualKind.FRUIT_ORCHARD -> {
                    drawLine(
                        color = secondary,
                        start = Offset(w * 0.5f, h * 0.82f),
                        end = Offset(w * 0.5f, h * 0.48f),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(color = primary, radius = minOf(w, h) * 0.24f, center = Offset(w * 0.5f, h * 0.38f))
                    drawCircle(color = accent.copy(alpha = 0.85f), radius = minOf(w, h) * 0.07f, center = Offset(w * 0.42f, h * 0.35f))
                    drawCircle(color = accent.copy(alpha = 0.85f), radius = minOf(w, h) * 0.07f, center = Offset(w * 0.58f, h * 0.42f))
                }
                CropVisualKind.VEGETABLE -> {
                    val r = minOf(w, h) * 0.18f
                    drawCircle(color = accent.copy(alpha = 0.9f), radius = r, center = Offset(w * 0.46f, h * 0.56f))
                    drawCircle(color = accent.copy(alpha = 0.75f), radius = r * 0.72f, center = Offset(w * 0.66f, h * 0.50f))
                    drawRoundRect(
                        color = primary,
                        topLeft = Offset(w * 0.42f, h * 0.30f),
                        size = Size(w * 0.08f, h * 0.12f),
                        cornerRadius = CornerRadius(4f, 4f),
                    )
                }
                CropVisualKind.COTTON_OILSEED -> {
                    drawLine(
                        color = secondary,
                        start = Offset(w * 0.5f, h * 0.82f),
                        end = Offset(w * 0.5f, h * 0.42f),
                        strokeWidth = w * 0.04f,
                        cap = StrokeCap.Round,
                    )
                    val r = minOf(w, h) * 0.13f
                    drawCircle(color = colors.surface.copy(alpha = 0.92f), radius = r, center = Offset(w * 0.42f, h * 0.40f))
                    drawCircle(color = colors.surface.copy(alpha = 0.92f), radius = r, center = Offset(w * 0.58f, h * 0.40f))
                    drawCircle(color = colors.surface.copy(alpha = 0.95f), radius = r * 1.05f, center = Offset(w * 0.50f, h * 0.30f))
                    drawArc(
                        color = primary,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(w * 0.32f, h * 0.32f),
                        size = Size(w * 0.36f, h * 0.24f),
                        style = Stroke(width = w * 0.03f, cap = StrokeCap.Round),
                    )
                }
            }
        }
    }
}

enum class Action3dKind {
    FERTILIZER,
    SPRAY,
    IRRIGATION,
    EXPENSE,
    PHOTO,
    HARVEST,
}

@Composable
fun Action3dIcon(
    kind: Action3dKind,
    size: Dp = 28.dp,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
) {
    val res = when (kind) {
        Action3dKind.FERTILIZER -> Res.drawable.action_fertilizer
        Action3dKind.SPRAY -> Res.drawable.action_spray
        Action3dKind.IRRIGATION -> Res.drawable.action_irrigation
        Action3dKind.EXPENSE -> Res.drawable.action_expense
        Action3dKind.PHOTO -> Res.drawable.action_photo
        Action3dKind.HARVEST -> Res.drawable.action_harvest
    }
    Image(
        painter = painterResource(res),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size),
    )
}
