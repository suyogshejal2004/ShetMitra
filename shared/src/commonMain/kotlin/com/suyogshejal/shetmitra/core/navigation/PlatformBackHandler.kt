package com.suyogshejal.shetmitra.core.navigation

import androidx.compose.runtime.Composable

/**
 * Intercepts platform back navigation (such as Android's system back button or gesture)
 * when [enabled] is true.
 */
@Composable
expect fun PlatformBackHandler(
    enabled: Boolean = true,
    onBack: () -> Unit,
)
