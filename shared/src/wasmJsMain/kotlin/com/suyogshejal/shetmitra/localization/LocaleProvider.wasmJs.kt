package com.suyogshejal.shetmitra.localization

import androidx.compose.runtime.Composable

@Composable
internal actual fun PlatformLocaleWrapper(
    selectedLanguage: AppLanguage,
    effectiveLanguage: AppLanguage,
    content: @Composable () -> Unit,
) {
    content()
}
