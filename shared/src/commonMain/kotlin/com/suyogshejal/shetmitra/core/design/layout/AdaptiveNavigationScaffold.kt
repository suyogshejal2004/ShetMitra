package com.suyogshejal.shetmitra.core.design.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.navigation.AppBottomNavigation
import com.suyogshejal.shetmitra.core.design.components.navigation.NavigationItem
import com.suyogshejal.shetmitra.core.design.theme.AppTheme

/**
 * Material 3 adaptive navigation container:
 * - [WindowWidthSizeClass.COMPACT]: Bottom [NavigationBar]
 * - [WindowWidthSizeClass.MEDIUM]: Left [NavigationRail]
 * - [WindowWidthSizeClass.EXPANDED]: Left [PermanentNavigationDrawer] sidebar
 */
@Composable
fun AdaptiveNavigationScaffold(
    destinations: List<NavigationItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    sidebarHeaderTitle: String? = null,
    topBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val windowSizeClass = LocalWindowSizeClass.current
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing

    when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.COMPACT -> {
            Scaffold(
                modifier = modifier
                    .fillMaxSize()
                    .safeContentPadding(),
                containerColor = colors.background,
                topBar = topBar,
                snackbarHost = snackbarHost,
                floatingActionButton = floatingActionButton,
                bottomBar = {
                    AppBottomNavigation(
                        items = destinations,
                        selectedId = selectedId,
                        onSelect = onSelect,
                    )
                },
                content = content,
            )
        }

        WindowWidthSizeClass.MEDIUM -> {
            Row(
                modifier = modifier
                    .fillMaxSize()
                    .safeContentPadding(),
            ) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = colors.surfaceContainer,
                    contentColor = colors.onSurface,
                ) {
                    destinations.forEach { item ->
                        val selected = item.id == selectedId
                        NavigationRailItem(
                            selected = selected,
                            onClick = { onSelect(item.id) },
                            icon = item.icon,
                            label = {
                                Text(
                                    text = item.label,
                                    style = AppTheme.typography.caption,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = colors.onPrimaryContainer,
                                selectedTextColor = colors.primary,
                                indicatorColor = colors.primaryContainer,
                                unselectedIconColor = colors.onSurfaceVariant,
                                unselectedTextColor = colors.onSurfaceVariant,
                            ),
                        )
                    }
                }
                Scaffold(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    containerColor = colors.background,
                    topBar = topBar,
                    snackbarHost = snackbarHost,
                    floatingActionButton = floatingActionButton,
                    content = content,
                )
            }
        }

        WindowWidthSizeClass.EXPANDED -> {
            PermanentNavigationDrawer(
                modifier = modifier
                    .fillMaxSize()
                    .safeContentPadding(),
                drawerContent = {
                    PermanentDrawerSheet(
                        modifier = Modifier.width(240.dp),
                        drawerContainerColor = colors.surfaceContainer,
                        drawerContentColor = colors.onSurface,
                    ) {
                        Column(modifier = Modifier.padding(spacing.md)) {
                            if (!sidebarHeaderTitle.isNullOrBlank()) {
                                Text(
                                    text = sidebarHeaderTitle,
                                    style = AppTheme.typography.title,
                                    color = colors.primary,
                                    modifier = Modifier.padding(
                                        horizontal = spacing.sm,
                                        vertical = spacing.md,
                                    ),
                                )
                            }
                            destinations.forEach { item ->
                                NavigationDrawerItem(
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = AppTheme.typography.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    selected = item.id == selectedId,
                                    onClick = { onSelect(item.id) },
                                    icon = item.icon,
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = colors.primaryContainer,
                                        selectedTextColor = colors.onPrimaryContainer,
                                        selectedIconColor = colors.onPrimaryContainer,
                                        unselectedTextColor = colors.onSurfaceVariant,
                                        unselectedIconColor = colors.onSurfaceVariant,
                                    ),
                                )
                            }
                        }
                    }
                },
            ) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = colors.background,
                    topBar = topBar,
                    snackbarHost = snackbarHost,
                    floatingActionButton = floatingActionButton,
                    content = { innerPadding ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            content(innerPadding)
                        }
                    },
                )
            }
        }
    }
}
