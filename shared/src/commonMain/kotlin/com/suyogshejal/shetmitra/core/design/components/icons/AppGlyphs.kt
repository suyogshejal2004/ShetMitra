package com.suyogshejal.shetmitra.core.design.components.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AppGlyphKind {
    SEARCH,
    CLOSE,
    EYE,
    EYE_OFF,
    CHECK,
    CHEVRON_DOWN,
    CHEVRON_RIGHT,
    ADD,
    MINUS,
    REFRESH,
    WARNING,
    INFO,
    ERROR,
    CALENDAR,
    CLOCK,
    ARROW_BACK,
    MENU,
    HOME,
    RECORDS,
    SETTINGS,
    CAMERA,
    GALLERY,
    MORE_VERT,
    LABOUR,
    FUEL,
    SUPPLIES,
    TRANSPORT,
    SEEDS,
    FERTILIZER_FLASK,
    SPRAY_LEAF,
    WATER_DROP,
    TREND_UP,
    FILTER,
}

@Composable
fun AppGlyph(
    kind: AppGlyphKind,
    contentDescription: String? = null,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    val tint = LocalContentColor.current
    val semanticModifier = if (contentDescription != null) {
        modifier.semantics { this.contentDescription = contentDescription }
    } else {
        modifier
    }

    Canvas(modifier = semanticModifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = (size.toPx() * 0.09f).coerceAtLeast(1.5f)
        when (kind) {
            AppGlyphKind.SEARCH -> {
                val r = w * 0.28f
                drawCircle(tint, radius = r, center = Offset(w * 0.42f, h * 0.42f), style = Stroke(stroke))
                drawLine(tint, Offset(w * 0.62f, h * 0.62f), Offset(w * 0.86f, h * 0.86f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.CLOSE -> {
                drawLine(tint, Offset(w * 0.22f, h * 0.22f), Offset(w * 0.78f, h * 0.78f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.78f, h * 0.22f), Offset(w * 0.22f, h * 0.78f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.EYE -> {
                drawOval(tint, topLeft = Offset(w * 0.1f, h * 0.26f), size = Size(w * 0.8f, h * 0.48f), style = Stroke(stroke))
                drawCircle(tint, radius = w * 0.13f, center = Offset(w * 0.5f, h * 0.5f))
            }
            AppGlyphKind.EYE_OFF -> {
                drawOval(tint, topLeft = Offset(w * 0.1f, h * 0.26f), size = Size(w * 0.8f, h * 0.48f), style = Stroke(stroke))
                drawLine(tint, Offset(w * 0.16f, h * 0.84f), Offset(w * 0.84f, h * 0.16f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.CHECK -> {
                drawLine(tint, Offset(w * 0.18f, h * 0.52f), Offset(w * 0.42f, h * 0.76f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.42f, h * 0.76f), Offset(w * 0.84f, h * 0.26f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.CHEVRON_DOWN -> {
                drawLine(tint, Offset(w * 0.22f, h * 0.36f), Offset(w * 0.5f, h * 0.66f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.5f, h * 0.66f), Offset(w * 0.78f, h * 0.36f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.CHEVRON_RIGHT -> {
                drawLine(tint, Offset(w * 0.36f, h * 0.22f), Offset(w * 0.66f, h * 0.5f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.66f, h * 0.5f), Offset(w * 0.36f, h * 0.78f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.ADD -> {
                drawLine(tint, Offset(w * 0.5f, h * 0.18f), Offset(w * 0.5f, h * 0.82f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.18f, h * 0.5f), Offset(w * 0.82f, h * 0.5f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.MINUS -> {
                drawLine(tint, Offset(w * 0.2f, h * 0.5f), Offset(w * 0.8f, h * 0.5f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.REFRESH -> {
                drawArc(tint, startAngle = 30f, sweepAngle = 290f, useCenter = false, style = Stroke(stroke, cap = StrokeCap.Round))
            }
            AppGlyphKind.WARNING -> {
                drawLine(tint, Offset(w * 0.5f, h * 0.16f), Offset(w * 0.14f, h * 0.84f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.14f, h * 0.84f), Offset(w * 0.86f, h * 0.84f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.86f, h * 0.84f), Offset(w * 0.5f, h * 0.16f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.5f, h * 0.42f), Offset(w * 0.5f, h * 0.62f), stroke, StrokeCap.Round)
                drawCircle(tint, radius = stroke * 0.6f, center = Offset(w * 0.5f, h * 0.73f))
            }
            AppGlyphKind.INFO -> {
                drawCircle(tint, radius = w * 0.4f, style = Stroke(stroke))
                drawCircle(tint, radius = stroke * 0.6f, center = Offset(w * 0.5f, h * 0.32f))
                drawLine(tint, Offset(w * 0.5f, h * 0.46f), Offset(w * 0.5f, h * 0.72f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.ERROR -> {
                drawCircle(tint, radius = w * 0.4f, style = Stroke(stroke))
                drawLine(tint, Offset(w * 0.34f, h * 0.34f), Offset(w * 0.66f, h * 0.66f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.66f, h * 0.34f), Offset(w * 0.34f, h * 0.66f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.CALENDAR -> {
                drawRoundRect(tint, topLeft = Offset(w * 0.14f, h * 0.22f), size = Size(w * 0.72f, h * 0.64f), cornerRadius = CornerRadius(w * 0.1f), style = Stroke(stroke))
                drawLine(tint, Offset(w * 0.14f, h * 0.42f), Offset(w * 0.86f, h * 0.42f), stroke)
                drawLine(tint, Offset(w * 0.34f, h * 0.12f), Offset(w * 0.34f, h * 0.28f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.66f, h * 0.12f), Offset(w * 0.66f, h * 0.28f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.CLOCK -> {
                drawCircle(tint, radius = w * 0.4f, style = Stroke(stroke))
                drawLine(tint, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f, h * 0.26f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.7f, h * 0.5f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.ARROW_BACK -> {
                drawLine(tint, Offset(w * 0.8f, h * 0.5f), Offset(w * 0.22f, h * 0.5f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.48f, h * 0.24f), Offset(w * 0.22f, h * 0.5f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.48f, h * 0.76f), Offset(w * 0.22f, h * 0.5f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.MENU -> {
                drawLine(tint, Offset(w * 0.16f, h * 0.28f), Offset(w * 0.84f, h * 0.28f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.16f, h * 0.5f), Offset(w * 0.84f, h * 0.5f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.16f, h * 0.72f), Offset(w * 0.84f, h * 0.72f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.HOME -> {
                drawLine(tint, Offset(w * 0.5f, h * 0.14f), Offset(w * 0.14f, h * 0.5f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.5f, h * 0.14f), Offset(w * 0.86f, h * 0.5f), stroke, StrokeCap.Round)
                drawRect(tint, topLeft = Offset(w * 0.26f, h * 0.46f), size = Size(w * 0.48f, h * 0.38f), style = Stroke(stroke))
            }
            AppGlyphKind.RECORDS -> {
                drawRoundRect(tint, topLeft = Offset(w * 0.18f, h * 0.14f), size = Size(w * 0.64f, h * 0.72f), cornerRadius = CornerRadius(w * 0.08f), style = Stroke(stroke))
                drawLine(tint, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.68f, h * 0.38f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.32f, h * 0.58f), Offset(w * 0.58f, h * 0.58f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.SETTINGS -> {
                drawCircle(tint, radius = w * 0.36f, style = Stroke(stroke))
                drawCircle(tint, radius = w * 0.13f)
            }
            AppGlyphKind.CAMERA -> {
                drawRoundRect(
                    tint,
                    topLeft = Offset(w * 0.12f, h * 0.28f),
                    size = Size(w * 0.76f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.1f),
                    style = Stroke(stroke),
                )
                drawRoundRect(
                    tint,
                    topLeft = Offset(w * 0.34f, h * 0.18f),
                    size = Size(w * 0.32f, h * 0.1f),
                    cornerRadius = CornerRadius(w * 0.04f),
                    style = Stroke(stroke),
                )
                drawCircle(tint, radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.54f), style = Stroke(stroke))
            }
            AppGlyphKind.GALLERY -> {
                drawRoundRect(
                    tint,
                    topLeft = Offset(w * 0.14f, h * 0.18f),
                    size = Size(w * 0.72f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.1f),
                    style = Stroke(stroke),
                )
                drawCircle(tint, radius = w * 0.08f, center = Offset(w * 0.34f, h * 0.38f))
                drawLine(tint, Offset(w * 0.22f, h * 0.72f), Offset(w * 0.44f, h * 0.52f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.44f, h * 0.52f), Offset(w * 0.6f, h * 0.64f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.6f, h * 0.64f), Offset(w * 0.78f, h * 0.46f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.MORE_VERT -> {
                val r = (w * 0.075f).coerceAtLeast(2f)
                drawCircle(tint, radius = r, center = Offset(w * 0.5f, h * 0.24f))
                drawCircle(tint, radius = r, center = Offset(w * 0.5f, h * 0.5f))
                drawCircle(tint, radius = r, center = Offset(w * 0.5f, h * 0.76f))
            }
            AppGlyphKind.LABOUR -> {
                drawCircle(tint, radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.3f), style = Stroke(stroke))
                drawArc(
                    tint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.2f, h * 0.56f),
                    size = Size(w * 0.6f, h * 0.44f),
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
            AppGlyphKind.FUEL -> {
                drawRoundRect(tint, topLeft = Offset(w * 0.2f, h * 0.22f), size = Size(w * 0.46f, h * 0.62f), cornerRadius = CornerRadius(w * 0.08f), style = Stroke(stroke))
                drawLine(tint, Offset(w * 0.3f, h * 0.42f), Offset(w * 0.56f, h * 0.42f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.66f, h * 0.36f), Offset(w * 0.8f, h * 0.48f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.8f, h * 0.48f), Offset(w * 0.8f, h * 0.76f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.SUPPLIES -> {
                drawRoundRect(tint, topLeft = Offset(w * 0.16f, h * 0.3f), size = Size(w * 0.68f, h * 0.54f), cornerRadius = CornerRadius(w * 0.08f), style = Stroke(stroke))
                drawLine(tint, Offset(w * 0.16f, h * 0.48f), Offset(w * 0.84f, h * 0.48f), stroke)
                drawLine(tint, Offset(w * 0.36f, h * 0.18f), Offset(w * 0.64f, h * 0.18f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.TRANSPORT -> {
                drawRoundRect(tint, topLeft = Offset(w * 0.14f, h * 0.28f), size = Size(w * 0.52f, h * 0.38f), cornerRadius = CornerRadius(w * 0.06f), style = Stroke(stroke))
                drawRoundRect(tint, topLeft = Offset(w * 0.66f, h * 0.38f), size = Size(w * 0.2f, h * 0.28f), cornerRadius = CornerRadius(w * 0.04f), style = Stroke(stroke))
                drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.32f, h * 0.74f), style = Stroke(stroke))
                drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.72f, h * 0.74f), style = Stroke(stroke))
            }
            AppGlyphKind.SEEDS -> {
                drawOval(tint, topLeft = Offset(w * 0.28f, h * 0.18f), size = Size(w * 0.44f, h * 0.64f), style = Stroke(stroke))
                drawLine(tint, Offset(w * 0.5f, h * 0.28f), Offset(w * 0.5f, h * 0.72f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.FERTILIZER_FLASK -> {
                drawLine(tint, Offset(w * 0.36f, h * 0.16f), Offset(w * 0.64f, h * 0.16f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.42f, h * 0.16f), Offset(w * 0.42f, h * 0.38f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.58f, h * 0.16f), Offset(w * 0.58f, h * 0.38f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.42f, h * 0.38f), Offset(w * 0.2f, h * 0.8f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.58f, h * 0.38f), Offset(w * 0.8f, h * 0.8f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.2f, h * 0.8f), Offset(w * 0.8f, h * 0.8f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.3f, h * 0.64f), Offset(w * 0.7f, h * 0.64f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.SPRAY_LEAF -> {
                drawOval(tint, topLeft = Offset(w * 0.22f, h * 0.2f), size = Size(w * 0.56f, h * 0.56f), style = Stroke(stroke))
                drawLine(tint, Offset(w * 0.22f, h * 0.78f), Offset(w * 0.7f, h * 0.3f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.WATER_DROP -> {
                drawOval(tint, topLeft = Offset(w * 0.26f, h * 0.34f), size = Size(w * 0.48f, h * 0.5f), style = Stroke(stroke))
                drawLine(tint, Offset(w * 0.5f, h * 0.16f), Offset(w * 0.3f, h * 0.48f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.5f, h * 0.16f), Offset(w * 0.7f, h * 0.48f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.TREND_UP -> {
                drawLine(tint, Offset(w * 0.16f, h * 0.7f), Offset(w * 0.42f, h * 0.44f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.42f, h * 0.44f), Offset(w * 0.58f, h * 0.58f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.58f, h * 0.58f), Offset(w * 0.84f, h * 0.28f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.66f, h * 0.28f), Offset(w * 0.84f, h * 0.28f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.84f, h * 0.28f), Offset(w * 0.84f, h * 0.46f), stroke, StrokeCap.Round)
            }
            AppGlyphKind.FILTER -> {
                drawLine(tint, Offset(w * 0.18f, h * 0.24f), Offset(w * 0.82f, h * 0.24f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.18f, h * 0.24f), Offset(w * 0.42f, h * 0.54f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.82f, h * 0.24f), Offset(w * 0.58f, h * 0.54f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.42f, h * 0.54f), Offset(w * 0.42f, h * 0.8f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.58f, h * 0.54f), Offset(w * 0.58f, h * 0.74f), stroke, StrokeCap.Round)
            }
        }
    }
}
