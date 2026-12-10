package com.suyogshejal.shetmitra.core.design.layout

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Material 3 adaptive width breakpoints.
 */
enum class WindowWidthSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED;

    companion object {
        fun fromWidth(width: Dp): WindowWidthSizeClass = when {
            width < 600.dp -> COMPACT
            width < 840.dp -> MEDIUM
            else -> EXPANDED
        }
    }
}

/**
 * Material 3 adaptive height breakpoints.
 */
enum class WindowHeightSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED;

    companion object {
        fun fromHeight(height: Dp): WindowHeightSizeClass = when {
            height < 480.dp -> COMPACT
            height < 900.dp -> MEDIUM
            else -> EXPANDED
        }
    }
}

@Immutable
data class WindowSizeClass(
    val widthSizeClass: WindowWidthSizeClass,
    val heightSizeClass: WindowHeightSizeClass,
    val width: Dp,
    val height: Dp,
) {
    val isCompact: Boolean get() = widthSizeClass == WindowWidthSizeClass.COMPACT
    val isMedium: Boolean get() = widthSizeClass == WindowWidthSizeClass.MEDIUM
    val isExpanded: Boolean get() = widthSizeClass == WindowWidthSizeClass.EXPANDED

    companion object {
        fun calculate(width: Dp, height: Dp): WindowSizeClass = WindowSizeClass(
            widthSizeClass = WindowWidthSizeClass.fromWidth(width),
            heightSizeClass = WindowHeightSizeClass.fromHeight(height),
            width = width,
            height = height,
        )
    }
}

val LocalWindowSizeClass = staticCompositionLocalOf {
    WindowSizeClass.calculate(width = 412.dp, height = 915.dp)
}

/**
 * Measures available viewport constraints in a multiplatform-safe way and
 * provides [LocalWindowSizeClass] to the subtree.
 */
@Composable
fun ProvideWindowSizeClass(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val windowSizeClass = remember(maxWidth, maxHeight) {
            WindowSizeClass.calculate(width = maxWidth, height = maxHeight)
        }
        CompositionLocalProvider(LocalWindowSizeClass provides windowSizeClass) {
            content()
        }
    }
}
