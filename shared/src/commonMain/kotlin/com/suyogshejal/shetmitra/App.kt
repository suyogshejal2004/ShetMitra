package com.suyogshejal.shetmitra

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.components.navigation.NavigationItem
import com.suyogshejal.shetmitra.core.design.layout.AdaptiveNavigationScaffold
import com.suyogshejal.shetmitra.core.design.layout.ProvideWindowSizeClass
import com.suyogshejal.shetmitra.core.design.preview.ComponentShowcaseScreen
import com.suyogshejal.shetmitra.core.design.preview.ResponsiveLayoutShowcaseScreen
import com.suyogshejal.shetmitra.core.design.theme.ShetkariMitraTheme
import com.suyogshejal.shetmitra.core.di.AppContainer
import com.suyogshejal.shetmitra.localization.AppLocaleProvider
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.app_name
import shetmitra.shared.generated.resources.dev_nav_components
import shetmitra.shared.generated.resources.dev_nav_responsive

private const val ROUTE_COMPONENTS = "components"
private const val ROUTE_RESPONSIVE = "responsive"

@Composable
@Preview
fun App(
    container: AppContainer = remember { AppContainer.createDefault() },
) {
    AppLocaleProvider(languageManager = container.languageManager) {
        ShetkariMitraTheme(themeManager = container.themeManager) {
            ProvideWindowSizeClass {
                var activeRoute by remember { mutableStateOf(ROUTE_COMPONENTS) }
                val destinations = listOf(
                    NavigationItem(
                        id = ROUTE_COMPONENTS,
                        label = stringResource(Res.string.dev_nav_components),
                        icon = { AppGlyph(AppGlyphKind.RECORDS) },
                    ),
                    NavigationItem(
                        id = ROUTE_RESPONSIVE,
                        label = stringResource(Res.string.dev_nav_responsive),
                        icon = { AppGlyph(AppGlyphKind.SETTINGS) },
                    ),
                )

                AdaptiveNavigationScaffold(
                    destinations = destinations,
                    selectedId = activeRoute,
                    onSelect = { activeRoute = it },
                    sidebarHeaderTitle = stringResource(Res.string.app_name),
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        when (activeRoute) {
                            ROUTE_COMPONENTS -> ComponentShowcaseScreen(
                                themeManager = container.themeManager,
                                languageManager = container.languageManager,
                            )
                            ROUTE_RESPONSIVE -> ResponsiveLayoutShowcaseScreen(
                                themeManager = container.themeManager,
                            )
                        }
                    }
                }
            }
        }
    }
}
