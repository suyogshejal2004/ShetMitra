package com.suyogshejal.shetmitra

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.suyogshejal.shetmitra.core.design.preview.ComponentShowcaseScreen
import com.suyogshejal.shetmitra.core.design.theme.ShetkariMitraTheme
import com.suyogshejal.shetmitra.core.design.theme.ThemeManager
import com.suyogshejal.shetmitra.core.design.theme.createPlatformThemeManager
import com.suyogshejal.shetmitra.localization.AppLocaleProvider
import com.suyogshejal.shetmitra.localization.LanguageManager
import com.suyogshejal.shetmitra.localization.createPlatformLanguageManager

@Composable
@Preview
fun App(
    languageManager: LanguageManager = remember { createPlatformLanguageManager() },
    themeManager: ThemeManager = remember { createPlatformThemeManager() },
) {
    AppLocaleProvider(languageManager = languageManager) {
        ShetkariMitraTheme(themeManager = themeManager) {
            ComponentShowcaseScreen(
                themeManager = themeManager,
                languageManager = languageManager,
            )
        }
    }
}
