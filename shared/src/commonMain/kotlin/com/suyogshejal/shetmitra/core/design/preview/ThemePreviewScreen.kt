package com.suyogshejal.shetmitra.core.design.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.suyogshejal.shetmitra.core.design.components.cards.AppCard
import com.suyogshejal.shetmitra.core.design.components.selection.FilterChip
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.core.design.theme.AppearanceMode
import com.suyogshejal.shetmitra.core.design.theme.ThemeId
import com.suyogshejal.shetmitra.core.design.theme.ThemeManager
import com.suyogshejal.shetmitra.core.design.theme.ThemeRegistry
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.theme_active_summary
import shetmitra.shared.generated.resources.theme_appearance_label
import shetmitra.shared.generated.resources.theme_color_label
import shetmitra.shared.generated.resources.theme_mode_dark
import shetmitra.shared.generated.resources.theme_mode_light
import shetmitra.shared.generated.resources.theme_mode_system
import shetmitra.shared.generated.resources.theme_name_farm_green
import shetmitra.shared.generated.resources.theme_name_harvest
import shetmitra.shared.generated.resources.theme_section_title

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeSelectorCard(
    themeManager: ThemeManager,
    modifier: Modifier = Modifier,
) {
    val config by themeManager.config.collectAsState()
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    val activeScheme = AppTheme.scheme

    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            Text(
                text = stringResource(Res.string.theme_section_title),
                style = typography.title,
                color = colors.onSurface,
            )
            Text(
                text = stringResource(Res.string.theme_color_label),
                style = typography.label,
                color = colors.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                ThemeRegistry.allThemes.forEach { registered ->
                    FilterChip(
                        selected = config.themeId == registered.id,
                        label = themeNameLabel(registered.id),
                        onClick = { themeManager.selectTheme(registered.id) },
                    )
                }
            }

            Text(
                text = stringResource(Res.string.theme_appearance_label),
                style = typography.label,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = spacing.xs),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                AppearanceMode.entries.forEach { mode ->
                    FilterChip(
                        selected = config.appearanceMode == mode,
                        label = appearanceModeLabel(mode),
                        onClick = { themeManager.selectAppearanceMode(mode) },
                    )
                }
            }

            val variantText = if (activeScheme.isDark) {
                stringResource(Res.string.theme_mode_dark)
            } else {
                stringResource(Res.string.theme_mode_light)
            }
            Text(
                text = stringResource(
                    Res.string.theme_active_summary,
                    themeNameLabel(activeScheme.themeId),
                    variantText,
                ),
                style = typography.label,
                color = colors.primary,
            )
        }
    }
}

@Composable
private fun themeNameLabel(themeId: ThemeId): String = when (themeId) {
    ThemeId.HARVEST -> stringResource(Res.string.theme_name_harvest)
    ThemeId.FARM_GREEN -> stringResource(Res.string.theme_name_farm_green)
}

@Composable
private fun appearanceModeLabel(mode: AppearanceMode): String = when (mode) {
    AppearanceMode.SYSTEM -> stringResource(Res.string.theme_mode_system)
    AppearanceMode.LIGHT -> stringResource(Res.string.theme_mode_light)
    AppearanceMode.DARK -> stringResource(Res.string.theme_mode_dark)
}
