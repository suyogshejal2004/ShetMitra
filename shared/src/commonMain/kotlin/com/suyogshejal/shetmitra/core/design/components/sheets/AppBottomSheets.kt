package com.suyogshejal.shetmitra.core.design.components.sheets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet as M3ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.theme.AppTheme

data class ActionSheetItem(
    val label: String,
    val isDestructive: Boolean = false,
    val leadingIcon: (@Composable () -> Unit)? = null,
    val onClick: () -> Unit,
)

@Composable
fun AppBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    AppModalBottomSheet(
        onDismiss = onDismiss,
        modifier = modifier,
        title = title,
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppModalBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    M3ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        shape = AppTheme.shapes.sheet,
        containerColor = colors.surface,
        contentColor = colors.onSurface,
        scrimColor = colors.overlay,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = spacing.lg,
                    end = spacing.lg,
                    bottom = spacing.xl,
                ),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    style = AppTheme.typography.title,
                    color = colors.onSurface,
                )
            }
            content()
        }
    }
}

@Composable
fun ActionSheet(
    title: String,
    items: List<ActionSheetItem>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    AppModalBottomSheet(
        onDismiss = onDismiss,
        modifier = modifier,
        title = title,
    ) {
        items.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable {
                        onDismiss()
                        item.onClick()
                    }
                    .padding(vertical = AppTheme.spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
            ) {
                if (item.leadingIcon != null) item.leadingIcon.invoke()
                Text(
                    text = item.label,
                    style = AppTheme.typography.body,
                    color = if (item.isDestructive) colors.error else colors.onSurface,
                )
            }
        }
    }
}
