package com.suyogshejal.shetmitra.core.design.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.components.common.ResponsiveGrid
import com.suyogshejal.shetmitra.core.design.components.dialogs.CustomDialog
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.components.sheets.AppModalBottomSheet
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.cd_navigate_back

@Composable
fun SingleColumnLayout(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(AppTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.lg),
        content = content,
    )
}

@Composable
fun CenteredMaxWidthContainer(
    modifier: Modifier = Modifier,
    maxWidth: Dp = 840.dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = maxWidth),
        ) {
            content()
        }
    }
}

@Composable
fun <T> AdaptiveGrid(
    items: List<T>,
    modifier: Modifier = Modifier,
    compactColumns: Int = 1,
    mediumColumns: Int = 2,
    expandedColumns: Int = 3,
    itemContent: @Composable (T) -> Unit,
) {
    val windowSizeClass = LocalWindowSizeClass.current
    val columns = when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.COMPACT -> compactColumns
        WindowWidthSizeClass.MEDIUM -> mediumColumns
        WindowWidthSizeClass.EXPANDED -> expandedColumns
    }
    ResponsiveGrid(
        items = items,
        columns = columns,
        modifier = modifier,
        itemContent = itemContent,
    )
}

@Composable
fun TwoPaneLayout(
    firstPane: @Composable () -> Unit,
    secondPane: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    firstPaneWeight: Float = 0.42f,
    secondPaneWeight: Float = 0.58f,
) {
    val windowSizeClass = LocalWindowSizeClass.current
    val spacing = AppTheme.spacing

    if (windowSizeClass.isCompact) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.lg),
        ) {
            firstPane()
            secondPane()
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.lg),
            verticalAlignment = Alignment.Top,
        ) {
            Box(modifier = Modifier.weight(firstPaneWeight)) {
                firstPane()
            }
            Box(modifier = Modifier.weight(secondPaneWeight)) {
                secondPane()
            }
        }
    }
}

@Composable
fun <T> MasterDetailLayout(
    selectedItem: T?,
    onClearSelection: () -> Unit,
    masterPane: @Composable () -> Unit,
    detailPane: @Composable (T?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val windowSizeClass = LocalWindowSizeClass.current
    if (windowSizeClass.isCompact) {
        if (selectedItem == null) {
            Box(modifier = modifier.fillMaxWidth()) {
                masterPane()
            }
        } else {
            Column(
                modifier = modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm),
            ) {
                TextButton(
                    text = stringResource(Res.string.cd_navigate_back),
                    onClick = onClearSelection,
                    leadingIcon = { AppGlyph(AppGlyphKind.ARROW_BACK) },
                )
                detailPane(selectedItem)
            }
        }
    } else {
        TwoPaneLayout(
            firstPane = masterPane,
            secondPane = { detailPane(selectedItem) },
            modifier = modifier,
        )
    }
}

@Composable
fun AdaptiveFormLayout(
    fields: List<@Composable () -> Unit>,
    modifier: Modifier = Modifier,
    maxWidth: Dp = 720.dp,
) {
    CenteredMaxWidthContainer(maxWidth = maxWidth, modifier = modifier) {
        AdaptiveGrid(
            items = fields,
            compactColumns = 1,
            mediumColumns = 2,
            expandedColumns = 2,
        ) { field ->
            field()
        }
    }
}

@Composable
fun ResponsiveDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmButton: (@Composable () -> Unit)? = null,
    dismissButton: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val windowSizeClass = LocalWindowSizeClass.current
    val maxWidth = if (windowSizeClass.isCompact) 360.dp else 560.dp
    CustomDialog(
        title = title,
        onDismiss = onDismiss,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
    ) {
        Box(modifier = Modifier.widthIn(max = maxWidth)) {
            content()
        }
    }
}

@Composable
fun ResponsiveBottomSheet(
    onDismiss: () -> Unit,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val windowSizeClass = LocalWindowSizeClass.current
    val maxWidth = if (windowSizeClass.isCompact) Dp.Unspecified else 640.dp
    AppModalBottomSheet(
        onDismiss = onDismiss,
        title = title,
        modifier = if (maxWidth != Dp.Unspecified) Modifier.widthIn(max = maxWidth) else Modifier,
        content = content,
    )
}
