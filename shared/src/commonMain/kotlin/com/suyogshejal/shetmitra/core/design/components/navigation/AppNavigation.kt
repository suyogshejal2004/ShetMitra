package com.suyogshejal.shetmitra.core.design.components.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.cd_navigate_back
import shetmitra.shared.generated.resources.cd_open_menu

data class NavigationItem(
    val id: String,
    val label: String,
    val icon: @Composable () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    onOpenMenu: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = AppTheme.colors
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = title,
                style = AppTheme.typography.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            when {
                onNavigateBack != null -> IconButton(onClick = onNavigateBack) {
                    AppGlyph(
                        kind = AppGlyphKind.ARROW_BACK,
                        contentDescription = stringResource(Res.string.cd_navigate_back),
                    )
                }
                onOpenMenu != null -> IconButton(onClick = onOpenMenu) {
                    AppGlyph(
                        kind = AppGlyphKind.MENU,
                        contentDescription = stringResource(Res.string.cd_open_menu),
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colors.surface,
            titleContentColor = colors.onSurface,
            navigationIconContentColor = colors.onSurface,
            actionIconContentColor = colors.onSurfaceVariant,
        ),
    )
}

@Composable
fun AppBottomNavigation(
    items: List<NavigationItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    NavigationBar(
        modifier = modifier,
        containerColor = colors.surfaceContainer,
        contentColor = colors.onSurface,
        tonalElevation = AppTheme.elevation.navigation,
    ) {
        items.forEach { item ->
            NavigationBarItem(
                selected = item.id == selectedId,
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
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colors.onPrimaryContainer,
                    selectedTextColor = colors.primary,
                    indicatorColor = colors.primaryContainer,
                    unselectedIconColor = colors.onSurfaceVariant,
                    unselectedTextColor = colors.onSurfaceVariant,
                ),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabBar(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    PrimaryTabRow(
        selectedTabIndex = selectedIndex.coerceIn(0, (tabs.size - 1).coerceAtLeast(0)),
        modifier = modifier.fillMaxWidth(),
        containerColor = colors.surface,
        contentColor = colors.primary,
    ) {
        tabs.forEachIndexed { index, title ->
            Tab(
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                text = {
                    Text(
                        text = title,
                        style = AppTheme.typography.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                selectedContentColor = colors.primary,
                unselectedContentColor = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun Breadcrumb(
    items: List<String>,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs),
    ) {
        items.forEachIndexed { index, label ->
            val isLast = index == items.lastIndex
            Text(
                text = label,
                style = AppTheme.typography.label,
                color = if (isLast) colors.onSurface else colors.primary,
                modifier = if (!isLast) Modifier.clickable { onItemClick(index) } else Modifier,
            )
            if (!isLast) {
                AppGlyph(kind = AppGlyphKind.CHEVRON_RIGHT)
            }
        }
    }
}

@Composable
fun AppNavigationDrawerContent(
    headerTitle: String,
    items: List<NavigationItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    ModalDrawerSheet(
        modifier = modifier,
        drawerContainerColor = colors.surface,
        drawerContentColor = colors.onSurface,
    ) {
        Column(modifier = Modifier.padding(spacing.lg)) {
            Text(
                text = headerTitle,
                style = AppTheme.typography.headline,
                color = colors.primary,
                modifier = Modifier.padding(bottom = spacing.md),
            )
            items.forEach { item ->
                NavigationDrawerItem(
                    label = { Text(item.label, style = AppTheme.typography.label) },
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
}
