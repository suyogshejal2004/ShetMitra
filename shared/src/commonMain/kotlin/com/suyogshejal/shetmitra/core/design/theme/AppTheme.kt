package com.suyogshejal.shetmitra.core.design.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.suyogshejal.shetmitra.core.design.schemes.HarvestLightScheme
import com.suyogshejal.shetmitra.core.design.tokens.AppColors
import com.suyogshejal.shetmitra.core.design.tokens.AppElevation
import com.suyogshejal.shetmitra.core.design.tokens.AppShapes
import com.suyogshejal.shetmitra.core.design.tokens.AppSpacing
import com.suyogshejal.shetmitra.core.design.tokens.AppTypography

private val LocalAppColors = staticCompositionLocalOf { HarvestLightScheme.colors }
private val LocalAppTypography = staticCompositionLocalOf { AppTypography() }
private val LocalAppSpacing = staticCompositionLocalOf { AppSpacing() }
private val LocalAppShapes = staticCompositionLocalOf { AppShapes() }
private val LocalAppElevation = staticCompositionLocalOf { AppElevation() }
private val LocalThemeScheme = staticCompositionLocalOf { HarvestLightScheme }

/**
 * Central access point for ShetkariMitra's semantic design tokens.
 */
object AppTheme {
    val colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColors.current

    val typography: AppTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalAppTypography.current

    val spacing: AppSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalAppSpacing.current

    val shapes: AppShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalAppShapes.current

    val elevation: AppElevation
        @Composable
        @ReadOnlyComposable
        get() = LocalAppElevation.current

    val scheme: ThemeScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalThemeScheme.current
}

/**
 * Root theme composable that reactively resolves the active [ThemeScheme]
 * from [ThemeManager] and system appearance, and provides all semantic tokens.
 */
@Composable
fun ShetkariMitraTheme(
    themeManager: ThemeManager,
    content: @Composable () -> Unit,
) {
    val config by themeManager.config.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val resolvedScheme = remember(config, systemDark) {
        ThemeRegistry.resolveScheme(config = config, isSystemDark = systemDark)
    }
    val typography = remember { AppTypography() }
    val spacing = remember { AppSpacing() }
    val shapes = remember { AppShapes() }
    val elevation = remember(resolvedScheme.isDark) {
        AppElevation.forMode(resolvedScheme.isDark)
    }

    CompositionLocalProvider(
        LocalAppColors provides resolvedScheme.colors,
        LocalAppTypography provides typography,
        LocalAppSpacing provides spacing,
        LocalAppShapes provides shapes,
        LocalAppElevation provides elevation,
        LocalThemeScheme provides resolvedScheme,
    ) {
        MaterialTheme(
            colorScheme = resolvedScheme.toMaterial3ColorScheme(),
            typography = typography.toMaterial3Typography(),
            shapes = shapes.toMaterial3Shapes(),
            content = content,
        )
    }
}
