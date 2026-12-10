package com.suyogshejal.shetmitra.core.design.schemes

import androidx.compose.ui.graphics.Color
import com.suyogshejal.shetmitra.core.design.palettes.FarmGreenPalette
import com.suyogshejal.shetmitra.core.design.theme.ThemeId
import com.suyogshejal.shetmitra.core.design.theme.ThemeScheme
import com.suyogshejal.shetmitra.core.design.tokens.AppColors

val FarmGreenLightScheme = ThemeScheme(
    themeId = ThemeId.FARM_GREEN,
    isDark = false,
    colors = AppColors(
        primary = FarmGreenPalette.ForestGreen,
        onPrimary = Color.White,
        primaryContainer = FarmGreenPalette.FreshLeafContainer,
        onPrimaryContainer = FarmGreenPalette.DeepForestInk,
        secondary = FarmGreenPalette.PineSage,
        onSecondary = Color.White,
        secondaryContainer = FarmGreenPalette.SoftPineContainer,
        onSecondaryContainer = FarmGreenPalette.DeepPineInk,
        background = FarmGreenPalette.MeadowBackground,
        onBackground = FarmGreenPalette.ForestInk,
        surface = FarmGreenPalette.CrispSurface,
        onSurface = FarmGreenPalette.ForestInk,
        surfaceVariant = FarmGreenPalette.SageSurfaceVariant,
        onSurfaceVariant = FarmGreenPalette.SageSlateText,
        surfaceContainer = FarmGreenPalette.MeadowContainer,
        outline = FarmGreenPalette.SageOutline,
        outlineVariant = FarmGreenPalette.SageDivider,
        inverseSurface = FarmGreenPalette.ForestContainer,
        inverseOnSurface = FarmGreenPalette.MintOffWhite,
        error = Color(0xFFB3261E),
        onError = Color.White,
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
        success = Color(0xFF1B6E39),
        onSuccess = Color.White,
        successContainer = Color(0xFFCBEFD5),
        onSuccessContainer = Color(0xFF062B14),
        warning = Color(0xFF8C5300),
        onWarning = Color.White,
        warningContainer = Color(0xFFFBE4C0),
        onWarningContainer = Color(0xFF331C00),
        info = Color(0xFF175C80),
        onInfo = Color.White,
        infoContainer = Color(0xFFD2E9F6),
        onInfoContainer = Color(0xFF062436),
        disabled = Color(0xFFD8E2DA),
        onDisabled = Color(0xFF5D7063),
        overlay = Color(0x800B170F),
    ),
)
