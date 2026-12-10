package com.suyogshejal.shetmitra.core.design.schemes

import androidx.compose.ui.graphics.Color
import com.suyogshejal.shetmitra.core.design.palettes.FarmGreenPalette
import com.suyogshejal.shetmitra.core.design.theme.ThemeId
import com.suyogshejal.shetmitra.core.design.theme.ThemeScheme
import com.suyogshejal.shetmitra.core.design.tokens.AppColors

val FarmGreenDarkScheme = ThemeScheme(
    themeId = ThemeId.FARM_GREEN,
    isDark = true,
    colors = AppColors(
        primary = FarmGreenPalette.SoftLeafMint,
        onPrimary = FarmGreenPalette.DarkMintInk,
        primaryContainer = FarmGreenPalette.DarkForestPrimaryContainer,
        onPrimaryContainer = FarmGreenPalette.PaleMintText,
        secondary = FarmGreenPalette.SoftSageMint,
        onSecondary = FarmGreenPalette.DarkSageInk,
        secondaryContainer = FarmGreenPalette.DarkSageContainer,
        onSecondaryContainer = FarmGreenPalette.PaleSageText,
        background = FarmGreenPalette.DeepForestBackground,
        onBackground = FarmGreenPalette.MintOffWhite,
        surface = FarmGreenPalette.DarkPineSurface,
        onSurface = FarmGreenPalette.MintOffWhite,
        surfaceVariant = FarmGreenPalette.ForestVariant,
        onSurfaceVariant = FarmGreenPalette.SoftSageText,
        surfaceContainer = FarmGreenPalette.ForestContainer,
        outline = FarmGreenPalette.DarkForestOutline,
        outlineVariant = FarmGreenPalette.DarkForestDivider,
        inverseSurface = FarmGreenPalette.MeadowContainer,
        inverseOnSurface = FarmGreenPalette.ForestInk,
        error = Color(0xFFF2B8B5),
        onError = Color(0xFF53110E),
        errorContainer = Color(0xFF7D221D),
        onErrorContainer = Color(0xFFFCE8E6),
        success = Color(0xFF76D698),
        onSuccess = Color(0xFF062913),
        successContainer = Color(0xFF164F2B),
        onSuccessContainer = Color(0xFFCFF5DC),
        warning = Color(0xFFE7B86D),
        onWarning = Color(0xFF332000),
        warningContainer = Color(0xFF573905),
        onWarningContainer = Color(0xFFFCE6C2),
        info = Color(0xFF88C3E2),
        onInfo = Color(0xFF062436),
        infoContainer = Color(0xFF16445D),
        onInfoContainer = Color(0xFFD4EEF9),
        disabled = Color(0xFF213328),
        onDisabled = Color(0xFF89A192),
        overlay = Color(0xA6060D09),
    ),
)
