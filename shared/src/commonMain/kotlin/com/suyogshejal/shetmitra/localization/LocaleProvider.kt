package com.suyogshejal.shetmitra.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.DEFAULT }

/**
 * Provides the active [AppLanguage] via [LocalAppLanguage] and delegates to the
 * platform-specific [PlatformLocaleWrapper] so Compose Multiplatform resources
 * reflect the selected language.
 */
@Composable
fun AppLocaleProvider(
    languageManager: LanguageManager,
    content: @Composable () -> Unit,
) {
    val selectedLanguage by languageManager.selectedLanguage.collectAsState()
    val effectiveLanguage = remember(selectedLanguage) {
        languageManager.resolveEffectiveLanguage(selectedLanguage)
    }

    CompositionLocalProvider(LocalAppLanguage provides effectiveLanguage) {
        PlatformLocaleWrapper(
            selectedLanguage = selectedLanguage,
            effectiveLanguage = effectiveLanguage,
        ) {
            key(selectedLanguage, effectiveLanguage) {
                content()
            }
        }
    }
}

@Composable
internal expect fun PlatformLocaleWrapper(
    selectedLanguage: AppLanguage,
    effectiveLanguage: AppLanguage,
    content: @Composable () -> Unit,
)
