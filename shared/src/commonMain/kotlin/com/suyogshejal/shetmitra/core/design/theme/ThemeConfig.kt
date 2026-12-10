package com.suyogshejal.shetmitra.core.design.theme

import androidx.compose.runtime.Immutable

/**
 * Combines the user's independent color theme selection and appearance mode.
 */
@Immutable
data class ThemeConfig(
    val themeId: ThemeId = ThemeId.DEFAULT,
    val appearanceMode: AppearanceMode = AppearanceMode.DEFAULT,
)
