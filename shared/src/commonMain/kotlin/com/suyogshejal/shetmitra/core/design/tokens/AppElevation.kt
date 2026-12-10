package com.suyogshejal.shetmitra.core.design.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Centralized elevation tokens. Dark variants rely on tonal surface separation
 * rather than heavy drop shadows.
 */
@Immutable
data class AppElevation(
    val none: Dp = 0.dp,
    val card: Dp = 1.dp,
    val raised: Dp = 3.dp,
    val navigation: Dp = 4.dp,
    val dialog: Dp = 8.dp,
) {
    companion object {
        fun forMode(isDark: Boolean): AppElevation = if (isDark) {
            AppElevation(
                none = 0.dp,
                card = 0.dp,
                raised = 1.dp,
                navigation = 0.dp,
                dialog = 2.dp,
            )
        } else {
            AppElevation()
        }
    }
}
