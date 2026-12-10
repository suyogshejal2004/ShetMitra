package com.suyogshejal.shetmitra.core.design.schemes

import androidx.compose.ui.graphics.Color
import com.suyogshejal.shetmitra.core.design.palettes.HarvestPalette
import com.suyogshejal.shetmitra.core.design.theme.ThemeId
import com.suyogshejal.shetmitra.core.design.theme.ThemeScheme
import com.suyogshejal.shetmitra.core.design.tokens.AppColors

val HarvestLightScheme = ThemeScheme(
    themeId = ThemeId.HARVEST,
    isDark = false,
    colors = AppColors(
        primary = HarvestPalette.WheatGold,
        onPrimary = Color.White,
        primaryContainer = HarvestPalette.SoftWheatContainer,
        onPrimaryContainer = HarvestPalette.DeepAmberInk,
        secondary = HarvestPalette.OliveGreen,
        onSecondary = Color.White,
        secondaryContainer = HarvestPalette.SoftOliveContainer,
        onSecondaryContainer = HarvestPalette.DeepOliveInk,
        background = HarvestPalette.CreamBackground,
        onBackground = HarvestPalette.EspressoInk,
        surface = HarvestPalette.IvorySurface,
        onSurface = HarvestPalette.EspressoInk,
        surfaceVariant = HarvestPalette.OatmealVariant,
        onSurfaceVariant = HarvestPalette.UmberText,
        surfaceContainer = HarvestPalette.WarmSandContainer,
        outline = HarvestPalette.WarmOutline,
        outlineVariant = HarvestPalette.WarmDivider,
        inverseSurface = HarvestPalette.CharcoalContainer,
        inverseOnSurface = HarvestPalette.WarmOffWhite,
        error = Color(0xFFB3261E),
        onError = Color.White,
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
        success = Color(0xFF2D6A35),
        onSuccess = Color.White,
        successContainer = Color(0xFFD5EED7),
        onSuccessContainer = Color(0xFF0E2E12),
        warning = Color(0xFF8F5400),
        onWarning = Color.White,
        warningContainer = Color(0xFFFBE4C0),
        onWarningContainer = Color(0xFF331D00),
        info = Color(0xFF1D5E82),
        onInfo = Color.White,
        infoContainer = Color(0xFFD4EAF7),
        onInfoContainer = Color(0xFF082536),
        disabled = Color(0xFFE5DDD0),
        onDisabled = Color(0xFF776D5D),
        overlay = Color(0x801A140B),
    ),
)
