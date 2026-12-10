package com.suyogshejal.shetmitra.core.design.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.cards.InformationCard
import com.suyogshejal.shetmitra.core.design.components.cards.ListItemCard
import com.suyogshejal.shetmitra.core.design.components.cards.SectionContainer
import com.suyogshejal.shetmitra.core.design.components.cards.StatisticCard
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextField
import com.suyogshejal.shetmitra.core.design.layout.AdaptiveFormLayout
import com.suyogshejal.shetmitra.core.design.layout.AdaptiveGrid
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.layout.LocalWindowSizeClass
import com.suyogshejal.shetmitra.core.design.layout.MasterDetailLayout
import com.suyogshejal.shetmitra.core.design.layout.ResponsiveBottomSheet
import com.suyogshejal.shetmitra.core.design.layout.ResponsiveDialog
import com.suyogshejal.shetmitra.core.design.layout.WindowWidthSizeClass
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.core.design.theme.ThemeManager
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_ok
import shetmitra.shared.generated.resources.responsive_current_class
import shetmitra.shared.generated.resources.responsive_detail_body
import shetmitra.shared.generated.resources.responsive_detail_title
import shetmitra.shared.generated.resources.responsive_dialog_body
import shetmitra.shared.generated.resources.responsive_dialog_title
import shetmitra.shared.generated.resources.responsive_form_title
import shetmitra.shared.generated.resources.responsive_grid_title
import shetmitra.shared.generated.resources.responsive_master_item
import shetmitra.shared.generated.resources.responsive_nav_bar
import shetmitra.shared.generated.resources.responsive_nav_mode_label
import shetmitra.shared.generated.resources.responsive_nav_rail
import shetmitra.shared.generated.resources.responsive_nav_sidebar
import shetmitra.shared.generated.resources.responsive_size_compact
import shetmitra.shared.generated.resources.responsive_size_expanded
import shetmitra.shared.generated.resources.responsive_size_medium
import shetmitra.shared.generated.resources.responsive_title
import shetmitra.shared.generated.resources.responsive_twopane_title
import shetmitra.shared.generated.resources.showcase_dropdown_agri
import shetmitra.shared.generated.resources.showcase_dropdown_dairy
import shetmitra.shared.generated.resources.showcase_dropdown_goat
import shetmitra.shared.generated.resources.showcase_notes_label
import shetmitra.shared.generated.resources.showcase_phone_label
import shetmitra.shared.generated.resources.theme_dialog_dismiss
import shetmitra.shared.generated.resources.theme_input_label
import shetmitra.shared.generated.resources.theme_open_sheet
import shetmitra.shared.generated.resources.theme_sheet_body
import shetmitra.shared.generated.resources.theme_sheet_title

@Composable
fun ResponsiveLayoutShowcaseScreen(
    themeManager: ThemeManager,
    modifier: Modifier = Modifier,
) {
    val windowSizeClass = LocalWindowSizeClass.current
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography

    var selectedMasterIndex by remember { mutableStateOf<Int?>(0) }
    var formName by remember { mutableStateOf("") }
    var formPhone by remember { mutableStateOf("") }
    var formNotes by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }

    val sizeClassLabel = when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.COMPACT -> stringResource(Res.string.responsive_size_compact)
        WindowWidthSizeClass.MEDIUM -> stringResource(Res.string.responsive_size_medium)
        WindowWidthSizeClass.EXPANDED -> stringResource(Res.string.responsive_size_expanded)
    }
    val navModeLabel = when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.COMPACT -> stringResource(Res.string.responsive_nav_bar)
        WindowWidthSizeClass.MEDIUM -> stringResource(Res.string.responsive_nav_rail)
        WindowWidthSizeClass.EXPANDED -> stringResource(Res.string.responsive_nav_sidebar)
    }

    CenteredMaxWidthContainer(
        maxWidth = 1120.dp,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.lg),
        ) {
            Text(
                text = stringResource(Res.string.responsive_title),
                style = typography.headline,
                color = colors.onBackground,
            )

            InformationCard(
                title = stringResource(Res.string.responsive_current_class, sizeClassLabel),
                description = stringResource(Res.string.responsive_nav_mode_label, navModeLabel),
                leadingIcon = { AppGlyph(AppGlyphKind.INFO) },
            )

            ThemeSelectorCard(themeManager = themeManager)

            SectionContainer(title = stringResource(Res.string.responsive_grid_title)) {
                val items = listOf(
                    stringResource(Res.string.showcase_dropdown_agri),
                    stringResource(Res.string.showcase_dropdown_dairy),
                    stringResource(Res.string.showcase_dropdown_goat),
                )
                AdaptiveGrid(
                    items = items,
                    compactColumns = 1,
                    mediumColumns = 2,
                    expandedColumns = 3,
                ) { title ->
                    StatisticCard(label = title, value = "24")
                }
            }

            SectionContainer(title = stringResource(Res.string.responsive_twopane_title)) {
                MasterDetailLayout(
                    selectedItem = selectedMasterIndex,
                    onClearSelection = { selectedMasterIndex = null },
                    masterPane = {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            listOf(1, 2, 3).forEach { number ->
                                ListItemCard(
                                    title = stringResource(Res.string.responsive_master_item, number),
                                    onClick = { selectedMasterIndex = number },
                                    trailing = { AppGlyph(AppGlyphKind.CHEVRON_RIGHT) },
                                )
                            }
                        }
                    },
                    detailPane = { item ->
                        val label = stringResource(Res.string.responsive_master_item, item ?: 1)
                        InformationCard(
                            title = stringResource(Res.string.responsive_detail_title, label),
                            description = stringResource(Res.string.responsive_detail_body),
                        )
                    },
                )
            }

            SectionContainer(title = stringResource(Res.string.responsive_form_title)) {
                AdaptiveFormLayout(
                    fields = listOf(
                        {
                            AppTextField(
                                value = formName,
                                onValueChange = { formName = it },
                                label = stringResource(Res.string.theme_input_label),
                            )
                        },
                        {
                            AppTextField(
                                value = formPhone,
                                onValueChange = { formPhone = it },
                                label = stringResource(Res.string.showcase_phone_label),
                            )
                        },
                        {
                            AppTextField(
                                value = formNotes,
                                onValueChange = { formNotes = it },
                                label = stringResource(Res.string.showcase_notes_label),
                            )
                        },
                    ),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    PrimaryButton(
                        text = stringResource(Res.string.responsive_dialog_title),
                        onClick = { showDialog = true },
                    )
                    OutlinedButton(
                        text = stringResource(Res.string.theme_open_sheet),
                        onClick = { showSheet = true },
                    )
                }
            }
        }
    }

    if (showDialog) {
        ResponsiveDialog(
            title = stringResource(Res.string.responsive_dialog_title),
            onDismiss = { showDialog = false },
            confirmButton = {
                PrimaryButton(
                    text = stringResource(Res.string.action_ok),
                    onClick = { showDialog = false },
                )
            },
        ) {
            Text(
                text = stringResource(Res.string.responsive_dialog_body),
                style = typography.body,
                color = colors.onSurfaceVariant,
            )
        }
    }

    if (showSheet) {
        ResponsiveBottomSheet(
            title = stringResource(Res.string.theme_sheet_title),
            onDismiss = { showSheet = false },
        ) {
            Text(
                text = stringResource(Res.string.theme_sheet_body),
                style = typography.body,
                color = colors.onSurfaceVariant,
            )
            PrimaryButton(
                text = stringResource(Res.string.theme_dialog_dismiss),
                onClick = { showSheet = false },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
