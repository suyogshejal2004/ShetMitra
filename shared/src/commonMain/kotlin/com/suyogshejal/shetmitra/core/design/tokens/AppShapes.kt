package com.suyogshejal.shetmitra.core.design.tokens

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.dp

/**
 * Centralized shape tokens for controls, containers, and overlays.
 */
@Immutable
data class AppShapes(
    val smallControl: CornerBasedShape = RoundedCornerShape(8.dp),
    val button: CornerBasedShape = RoundedCornerShape(12.dp),
    val input: CornerBasedShape = RoundedCornerShape(12.dp),
    val card: CornerBasedShape = RoundedCornerShape(16.dp),
    val dialog: CornerBasedShape = RoundedCornerShape(20.dp),
    val sheet: CornerBasedShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    val largeContainer: CornerBasedShape = RoundedCornerShape(24.dp),
) {
    fun toMaterial3Shapes(): Shapes = Shapes(
        extraSmall = smallControl,
        small = button,
        medium = card,
        large = dialog,
        extraLarge = largeContainer,
    )
}
