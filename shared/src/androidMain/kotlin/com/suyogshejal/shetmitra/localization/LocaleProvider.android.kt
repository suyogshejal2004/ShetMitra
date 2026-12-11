package com.suyogshejal.shetmitra.localization

import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
internal actual fun PlatformLocaleWrapper(
    selectedLanguage: AppLanguage,
    effectiveLanguage: AppLanguage,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val baseConfiguration = LocalConfiguration.current

    if (selectedLanguage == AppLanguage.SYSTEM) {
        content()
    } else {
        val targetLocale = remember(effectiveLanguage) {
            Locale.Builder()
                .setLanguage(effectiveLanguage.languageCode ?: "en")
                .apply { effectiveLanguage.regionCode?.let { setRegion(it) } }
                .build()
        }
        Locale.setDefault(targetLocale)
        val localizedConfig = remember(baseConfiguration, targetLocale) {
            Configuration(baseConfiguration).apply {
                setLocale(targetLocale)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    setLocales(LocaleList(targetLocale))
                }
            }
        }
        val localizedContext = remember(context, localizedConfig) {
            context.createConfigurationContext(localizedConfig)
        }
        CompositionLocalProvider(
            LocalConfiguration provides localizedConfig,
            LocalContext provides localizedContext,
        ) {
            content()
        }
    }
}
