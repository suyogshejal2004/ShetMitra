package com.suyogshejal.shetmitra.core.design.schemes

import androidx.compose.ui.graphics.Color
import com.suyogshejal.shetmitra.core.design.palettes.HarvestPalette
import com.suyogshejal.shetmitra.core.design.theme.ThemeId
import com.suyogshejal.shetmitra.core.design.theme.ThemeScheme
import com.suyogshejal.shetmitra.core.design.tokens.AppColors

val HarvestDarkScheme = ThemeScheme(
    themeId = ThemeId.HARVEST,
    isDark = true,
    colors = AppColors(
        primary = HarvestPalette.MutedWheatGold,
        onPrimary = HarvestPalette.DarkGoldInk,
        primaryContainer = HarvestPalette.DarkGoldContainer,
        onPrimaryContainer = HarvestPalette.PaleGoldText,
        secondary = HarvestPalette.SageOlive,
        onSecondary = HarvestPalette.DarkOliveInk,
        secondaryContainer = HarvestPalette.DarkOliveContainer,
        onSecondaryContainer = HarvestPalette.PaleOliveText,
        background = HarvestPalette.CharcoalBackground,
        onBackground = HarvestPalette.WarmOffWhite,
        surface = HarvestPalette.EspressoSurface,
        onSurface = HarvestPalette.WarmOffWhite,
        surfaceVariant = HarvestPalette.CharcoalVariant,
        onSurfaceVariant = HarvestPalette.WarmStoneText,
        surfaceContainer = HarvestPalette.CharcoalContainer,
        outline = HarvestPalette.DarkWarmOutline,
        outlineVariant = HarvestPalette.DarkWarmDivider,
        inverseSurface = HarvestPalette.WarmSandContainer,
        inverseOnSurface = HarvestPalette.EspressoInk,
        error = Color(0xFFF2B8B5),
        onError = Color(0xFF53110E),
        errorContainer = Color(0xFF7D221D),
        onErrorContainer = Color(0xFFFCE8E6),
        success = Color(0xFF8FD497),
        onSuccess = Color(0xFF0B2E11),
        successContainer = Color(0xFF1F4E26),
        onSuccessContainer = Color(0xFFD5F2D8),
        warning = Color(0xFFE9BA72),
        onWarning = Color(0xFF332000),
        warningContainer = Color(0xFF593A06),
        onWarningContainer = Color(0xFFFCE6C2),
        info = Color(0xFF8CC5E3),
        onInfo = Color(0xFF062536),
        infoContainer = Color(0xFF17455E),
        onInfoContainer = Color(0xFFD6EEF9),
        disabled = Color(0xFF312A20),
        onDisabled = Color(0xFF9C9180),
        overlay = Color(0xA60B0906),
    ),
)
