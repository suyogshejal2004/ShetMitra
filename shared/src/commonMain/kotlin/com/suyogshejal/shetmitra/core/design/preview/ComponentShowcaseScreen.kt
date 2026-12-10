package com.suyogshejal.shetmitra.core.design.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.suyogshejal.shetmitra.core.design.components.buttons.AppFloatingActionButton
import com.suyogshejal.shetmitra.core.design.components.buttons.AppIconButton
import com.suyogshejal.shetmitra.core.design.components.buttons.DestructiveButton
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.SecondaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TonalButton
import com.suyogshejal.shetmitra.core.design.components.cards.ActionCard
import com.suyogshejal.shetmitra.core.design.components.cards.ElevatedCard
import com.suyogshejal.shetmitra.core.design.components.cards.FilledCard
import com.suyogshejal.shetmitra.core.design.components.cards.InformationCard
import com.suyogshejal.shetmitra.core.design.components.cards.ListItemCard
import com.suyogshejal.shetmitra.core.design.components.cards.SectionContainer
import com.suyogshejal.shetmitra.core.design.components.cards.StatisticCard
import com.suyogshejal.shetmitra.core.design.components.common.AppBadge
import com.suyogshejal.shetmitra.core.design.components.common.AppChip
import com.suyogshejal.shetmitra.core.design.components.common.AppDivider
import com.suyogshejal.shetmitra.core.design.components.common.AvatarGroup
import com.suyogshejal.shetmitra.core.design.components.common.ExpandableSection
import com.suyogshejal.shetmitra.core.design.components.common.ProgressIndicator
import com.suyogshejal.shetmitra.core.design.components.common.ResponsiveGrid
import com.suyogshejal.shetmitra.core.design.components.common.StatusBadge
import com.suyogshejal.shetmitra.core.design.components.common.StatusTone
import com.suyogshejal.shetmitra.core.design.components.common.StepIndicator
import com.suyogshejal.shetmitra.core.design.components.dialogs.ConfirmationDialog
import com.suyogshejal.shetmitra.core.design.components.dialogs.DestructiveConfirmationDialog
import com.suyogshejal.shetmitra.core.design.components.feedback.AppSnackbarHost
import com.suyogshejal.shetmitra.core.design.components.feedback.EmptyListState
import com.suyogshejal.shetmitra.core.design.components.feedback.EmptySearchState
import com.suyogshejal.shetmitra.core.design.components.feedback.ErrorMessage
import com.suyogshejal.shetmitra.core.design.components.feedback.ErrorState
import com.suyogshejal.shetmitra.core.design.components.feedback.InfoMessage
import com.suyogshejal.shetmitra.core.design.components.feedback.InlineError
import com.suyogshejal.shetmitra.core.design.components.feedback.NetworkErrorState
import com.suyogshejal.shetmitra.core.design.components.feedback.SuccessMessage
import com.suyogshejal.shetmitra.core.design.components.feedback.WarningMessage
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyph
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.core.design.components.inputs.AppDatePickerField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppDropdown
import com.suyogshejal.shetmitra.core.design.components.inputs.AppNumberField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppPasswordField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppPhoneField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppSearchField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextArea
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTextField
import com.suyogshejal.shetmitra.core.design.components.inputs.AppTimePickerField
import com.suyogshejal.shetmitra.core.design.components.loading.DeterminateProgressBar
import com.suyogshejal.shetmitra.core.design.components.loading.IndeterminateProgressBar
import com.suyogshejal.shetmitra.core.design.components.loading.LargeLoadingIndicator
import com.suyogshejal.shetmitra.core.design.components.loading.SkeletonDashboard
import com.suyogshejal.shetmitra.core.design.components.loading.SkeletonForm
import com.suyogshejal.shetmitra.core.design.components.loading.SkeletonProfile
import com.suyogshejal.shetmitra.core.design.components.loading.SmallLoadingIndicator
import com.suyogshejal.shetmitra.core.design.components.loading.StandardLoadingIndicator
import com.suyogshejal.shetmitra.core.design.components.navigation.AppBottomNavigation
import com.suyogshejal.shetmitra.core.design.components.navigation.AppTopBar
import com.suyogshejal.shetmitra.core.design.components.navigation.Breadcrumb
import com.suyogshejal.shetmitra.core.design.components.navigation.NavigationItem
import com.suyogshejal.shetmitra.core.design.components.navigation.TabBar
import com.suyogshejal.shetmitra.core.design.components.selection.AppCheckbox
import com.suyogshejal.shetmitra.core.design.components.selection.AppRadioButton
import com.suyogshejal.shetmitra.core.design.components.selection.AppSwitch
import com.suyogshejal.shetmitra.core.design.components.selection.FilterChip
import com.suyogshejal.shetmitra.core.design.components.selection.QuantitySelector
import com.suyogshejal.shetmitra.core.design.components.sheets.ActionSheet
import com.suyogshejal.shetmitra.core.design.components.sheets.ActionSheetItem
import com.suyogshejal.shetmitra.core.design.components.sheets.AppBottomSheet
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import com.suyogshejal.shetmitra.core.design.theme.ThemeManager
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.LanguageManager
import com.suyogshejal.shetmitra.localization.LocalAppLanguage
import com.suyogshejal.shetmitra.localization.LocaleFormatter
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_delete
import shetmitra.shared.generated.resources.language_active_summary
import shetmitra.shared.generated.resources.language_option_english
import shetmitra.shared.generated.resources.language_option_hindi
import shetmitra.shared.generated.resources.language_option_marathi
import shetmitra.shared.generated.resources.language_option_system
import shetmitra.shared.generated.resources.language_settings_title
import shetmitra.shared.generated.resources.sample_workspace_dairy
import shetmitra.shared.generated.resources.showcase_action_card_subtitle
import shetmitra.shared.generated.resources.showcase_action_card_title
import shetmitra.shared.generated.resources.showcase_btn_destructive
import shetmitra.shared.generated.resources.showcase_btn_loading
import shetmitra.shared.generated.resources.showcase_btn_outlined
import shetmitra.shared.generated.resources.showcase_btn_text
import shetmitra.shared.generated.resources.showcase_btn_tonal
import shetmitra.shared.generated.resources.showcase_checkbox_label
import shetmitra.shared.generated.resources.showcase_date_label
import shetmitra.shared.generated.resources.showcase_delete_message
import shetmitra.shared.generated.resources.showcase_delete_title
import shetmitra.shared.generated.resources.showcase_dropdown_agri
import shetmitra.shared.generated.resources.showcase_dropdown_dairy
import shetmitra.shared.generated.resources.showcase_dropdown_goat
import shetmitra.shared.generated.resources.showcase_dropdown_label
import shetmitra.shared.generated.resources.showcase_info_body
import shetmitra.shared.generated.resources.showcase_info_title
import shetmitra.shared.generated.resources.showcase_notes_label
import shetmitra.shared.generated.resources.showcase_open_action_sheet
import shetmitra.shared.generated.resources.showcase_open_destructive_dialog
import shetmitra.shared.generated.resources.showcase_password_label
import shetmitra.shared.generated.resources.showcase_phone_label
import shetmitra.shared.generated.resources.showcase_radio_a
import shetmitra.shared.generated.resources.showcase_radio_b
import shetmitra.shared.generated.resources.showcase_reduce_motion
import shetmitra.shared.generated.resources.showcase_search_placeholder
import shetmitra.shared.generated.resources.showcase_section_buttons
import shetmitra.shared.generated.resources.showcase_section_cards
import shetmitra.shared.generated.resources.showcase_section_common
import shetmitra.shared.generated.resources.showcase_section_feedback
import shetmitra.shared.generated.resources.showcase_section_inputs
import shetmitra.shared.generated.resources.showcase_section_loading
import shetmitra.shared.generated.resources.showcase_section_overlays
import shetmitra.shared.generated.resources.showcase_section_selection
import shetmitra.shared.generated.resources.showcase_section_skeletons
import shetmitra.shared.generated.resources.showcase_show_snackbar
import shetmitra.shared.generated.resources.showcase_snackbar_saved
import shetmitra.shared.generated.resources.showcase_stat_subtitle
import shetmitra.shared.generated.resources.showcase_stat_title
import shetmitra.shared.generated.resources.showcase_step_1
import shetmitra.shared.generated.resources.showcase_step_2
import shetmitra.shared.generated.resources.showcase_step_3
import shetmitra.shared.generated.resources.showcase_switch_label
import shetmitra.shared.generated.resources.showcase_tab_controls
import shetmitra.shared.generated.resources.showcase_tab_feedback
import shetmitra.shared.generated.resources.showcase_tab_loading
import shetmitra.shared.generated.resources.showcase_tab_navigation
import shetmitra.shared.generated.resources.showcase_time_label
import shetmitra.shared.generated.resources.showcase_title
import shetmitra.shared.generated.resources.state_loading
import shetmitra.shared.generated.resources.theme_btn_disabled
import shetmitra.shared.generated.resources.theme_btn_primary
import shetmitra.shared.generated.resources.theme_btn_secondary
import shetmitra.shared.generated.resources.theme_dialog_confirm
import shetmitra.shared.generated.resources.theme_dialog_dismiss
import shetmitra.shared.generated.resources.theme_dialog_message
import shetmitra.shared.generated.resources.theme_dialog_title
import shetmitra.shared.generated.resources.theme_icon_btn_cd
import shetmitra.shared.generated.resources.theme_input_error_label
import shetmitra.shared.generated.resources.theme_input_error_msg
import shetmitra.shared.generated.resources.theme_input_helper
import shetmitra.shared.generated.resources.theme_input_label
import shetmitra.shared.generated.resources.theme_input_placeholder
import shetmitra.shared.generated.resources.theme_nav_home
import shetmitra.shared.generated.resources.theme_nav_records
import shetmitra.shared.generated.resources.theme_nav_settings
import shetmitra.shared.generated.resources.theme_open_dialog
import shetmitra.shared.generated.resources.theme_open_sheet
import shetmitra.shared.generated.resources.theme_sheet_body
import shetmitra.shared.generated.resources.theme_sheet_title
import shetmitra.shared.generated.resources.theme_status_error
import shetmitra.shared.generated.resources.theme_status_info
import shetmitra.shared.generated.resources.theme_status_success
import shetmitra.shared.generated.resources.theme_status_warning

/**
 * Internal development screen for validating all reusable UI components across
 * Harvest/Farm Green Light & Dark themes and English/Hindi/Marathi translations.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComponentShowcaseScreen(
    themeManager: ThemeManager,
    languageManager: LanguageManager,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedNav by remember { mutableStateOf("home") }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showDestructiveDialog by remember { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }
    var showActionSheet by remember { mutableStateOf(false) }

    val tabs = listOf(
        stringResource(Res.string.showcase_tab_controls),
        stringResource(Res.string.showcase_tab_loading),
        stringResource(Res.string.showcase_tab_feedback),
        stringResource(Res.string.showcase_tab_navigation),
    )

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .safeContentPadding(),
        containerColor = colors.background,
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        topBar = {
            AppTopBar(title = stringResource(Res.string.showcase_title))
        },
        bottomBar = {
            AppBottomNavigation(
                selectedId = selectedNav,
                onSelect = { selectedNav = it },
                items = listOf(
                    NavigationItem("home", stringResource(Res.string.theme_nav_home)) {
                        AppGlyph(AppGlyphKind.HOME)
                    },
                    NavigationItem("records", stringResource(Res.string.theme_nav_records)) {
                        AppGlyph(AppGlyphKind.RECORDS)
                    },
                    NavigationItem("settings", stringResource(Res.string.theme_nav_settings)) {
                        AppGlyph(AppGlyphKind.SETTINGS)
                    },
                ),
            )
        },
        floatingActionButton = {
            AppFloatingActionButton(
                onClick = { showBottomSheet = true },
                contentDescription = stringResource(Res.string.theme_open_sheet),
            ) {
                AppGlyph(AppGlyphKind.ADD)
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.lg),
        ) {
            ThemeSelectorCard(themeManager = themeManager)
            LanguageSelectorCard(languageManager = languageManager)
            TabBar(tabs = tabs, selectedIndex = selectedTab, onSelect = { selectedTab = it })

            when (selectedTab) {
                0 -> ControlsShowcaseSection()
                1 -> LoadingShowcaseSection()
                2 -> FeedbackShowcaseSection(
                    onOpenConfirmDialog = { showConfirmDialog = true },
                    onOpenDestructiveDialog = { showDestructiveDialog = true },
                    onOpenBottomSheet = { showBottomSheet = true },
                    onOpenActionSheet = { showActionSheet = true },
                    onShowSnackbar = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    },
                )
                3 -> NavigationAndCommonShowcaseSection()
            }
        }
    }

    if (showConfirmDialog) {
        ConfirmationDialog(
            title = stringResource(Res.string.theme_dialog_title),
            description = stringResource(Res.string.theme_dialog_message),
            confirmText = stringResource(Res.string.theme_dialog_confirm),
            dismissText = stringResource(Res.string.theme_dialog_dismiss),
            onConfirm = { showConfirmDialog = false },
            onDismiss = { showConfirmDialog = false },
        )
    }

    if (showDestructiveDialog) {
        DestructiveConfirmationDialog(
            title = stringResource(Res.string.showcase_delete_title),
            description = stringResource(Res.string.showcase_delete_message),
            onConfirm = { showDestructiveDialog = false },
            onDismiss = { showDestructiveDialog = false },
        )
    }

    if (showBottomSheet) {
        AppBottomSheet(
            title = stringResource(Res.string.theme_sheet_title),
            onDismiss = { showBottomSheet = false },
        ) {
            Text(
                text = stringResource(Res.string.theme_sheet_body),
                style = AppTheme.typography.body,
                color = colors.onSurfaceVariant,
            )
            PrimaryButton(
                text = stringResource(Res.string.theme_dialog_dismiss),
                onClick = { showBottomSheet = false },
                fullWidth = true,
            )
        }
    }

    if (showActionSheet) {
        ActionSheet(
            title = stringResource(Res.string.showcase_open_action_sheet),
            onDismiss = { showActionSheet = false },
            items = listOf(
                ActionSheetItem(
                    label = stringResource(Res.string.showcase_action_card_title),
                    leadingIcon = { AppGlyph(AppGlyphKind.ADD) },
                    onClick = {},
                ),
                ActionSheetItem(
                    label = stringResource(Res.string.action_delete),
                    isDestructive = true,
                    leadingIcon = { AppGlyph(AppGlyphKind.ERROR) },
                    onClick = { showDestructiveDialog = true },
                ),
            ),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LanguageSelectorCard(languageManager: LanguageManager) {
    val selected by languageManager.selectedLanguage.collectAsState()
    val active = LocalAppLanguage.current
    SectionContainer(title = stringResource(Res.string.language_settings_title)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm),
        ) {
            AppLanguage.entries.forEach { lang ->
                FilterChip(
                    selected = selected == lang,
                    label = languageLabel(lang),
                    onClick = { languageManager.selectLanguage(lang) },
                )
            }
        }
        Text(
            text = stringResource(Res.string.language_active_summary, languageLabel(active)),
            style = AppTheme.typography.label,
            color = AppTheme.colors.primary,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ControlsShowcaseSection() {
    val spacing = AppTheme.spacing
    var isButtonLoading by remember { mutableStateOf(false) }
    var farmName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var yield by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }
    var selectedWorkspace by remember { mutableStateOf<String?>(null) }
    var formattedDate by remember { mutableStateOf("") }
    var formattedTime by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(true) }
    var switched by remember { mutableStateOf(false) }
    var radioIndex by remember { mutableIntStateOf(0) }
    var quantity by remember { mutableIntStateOf(2) }
    val activeLanguage = LocalAppLanguage.current

    SectionContainer(title = stringResource(Res.string.showcase_section_buttons)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            PrimaryButton(text = stringResource(Res.string.theme_btn_primary), onClick = {})
            SecondaryButton(text = stringResource(Res.string.theme_btn_secondary), onClick = {})
            OutlinedButton(text = stringResource(Res.string.showcase_btn_outlined), onClick = {})
            TextButton(text = stringResource(Res.string.showcase_btn_text), onClick = {})
            TonalButton(text = stringResource(Res.string.showcase_btn_tonal), onClick = {})
            DestructiveButton(text = stringResource(Res.string.showcase_btn_destructive), onClick = {})
            PrimaryButton(
                text = stringResource(Res.string.showcase_btn_loading),
                loading = isButtonLoading,
                onClick = { isButtonLoading = !isButtonLoading },
            )
            PrimaryButton(
                text = stringResource(Res.string.theme_btn_disabled),
                enabled = false,
                onClick = {},
            )
            AppIconButton(
                onClick = {},
                contentDescription = stringResource(Res.string.theme_icon_btn_cd),
            ) {
                AppGlyph(AppGlyphKind.REFRESH)
            }
        }
    }

    SectionContainer(title = stringResource(Res.string.showcase_section_inputs)) {
        AppSearchField(
            value = search,
            onValueChange = { search = it },
            placeholder = stringResource(Res.string.showcase_search_placeholder),
        )
        AppTextField(
            value = farmName,
            onValueChange = { farmName = it },
            label = stringResource(Res.string.theme_input_label),
            placeholder = stringResource(Res.string.theme_input_placeholder),
            supportingText = stringResource(Res.string.theme_input_helper),
            required = true,
        )
        AppPasswordField(
            value = password,
            onValueChange = { password = it },
            label = stringResource(Res.string.showcase_password_label),
            required = true,
        )
        AppNumberField(
            value = yield,
            onValueChange = { yield = it },
            label = stringResource(Res.string.theme_input_error_label),
            errorText = if (yield == "0") stringResource(Res.string.theme_input_error_msg) else null,
        )
        AppPhoneField(
            value = phone,
            onValueChange = { phone = it },
            label = stringResource(Res.string.showcase_phone_label),
        )
        val workspaceOptions = listOf(
            stringResource(Res.string.showcase_dropdown_agri),
            stringResource(Res.string.showcase_dropdown_dairy),
            stringResource(Res.string.showcase_dropdown_goat),
        )
        AppDropdown(
            label = stringResource(Res.string.showcase_dropdown_label),
            options = workspaceOptions,
            selectedOption = selectedWorkspace,
            optionLabel = { it },
            onSelect = { selectedWorkspace = it },
        )
        AppDatePickerField(
            label = stringResource(Res.string.showcase_date_label),
            formattedDate = formattedDate,
            initialSelectedMillis = null,
            onDateSelected = {
                formattedDate = LocaleFormatter.formatDate(2026, 12, 10, activeLanguage)
            },
        )
        AppTimePickerField(
            label = stringResource(Res.string.showcase_time_label),
            formattedTime = formattedTime,
            initialHour = 6,
            initialMinute = 30,
            onTimeSelected = { h, m ->
                formattedTime = "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
            },
        )
        AppTextArea(
            value = notes,
            onValueChange = { notes = it },
            label = stringResource(Res.string.showcase_notes_label),
        )
    }

    SectionContainer(title = stringResource(Res.string.showcase_section_selection)) {
        AppCheckbox(
            checked = checked,
            onCheckedChange = { checked = it },
            label = stringResource(Res.string.showcase_checkbox_label),
        )
        AppSwitch(
            checked = switched,
            onCheckedChange = { switched = it },
            label = stringResource(Res.string.showcase_switch_label),
            modifier = Modifier.fillMaxWidth(),
        )
        AppRadioButton(
            selected = radioIndex == 0,
            onClick = { radioIndex = 0 },
            label = stringResource(Res.string.showcase_radio_a),
        )
        AppRadioButton(
            selected = radioIndex == 1,
            onClick = { radioIndex = 1 },
            label = stringResource(Res.string.showcase_radio_b),
        )
        QuantitySelector(quantity = quantity, onQuantityChange = { quantity = it })
    }

    SectionContainer(title = stringResource(Res.string.showcase_section_cards)) {
        StatisticCard(
            label = stringResource(Res.string.showcase_stat_title),
            value = LocaleFormatter.formatDecimal(128.5, 1, activeLanguage),
            subtitle = stringResource(Res.string.showcase_stat_subtitle),
            modifier = Modifier.fillMaxWidth(),
        )
        InformationCard(
            title = stringResource(Res.string.showcase_info_title),
            description = stringResource(Res.string.showcase_info_body),
            leadingIcon = { AppGlyph(AppGlyphKind.INFO) },
        )
        ActionCard(
            title = stringResource(Res.string.showcase_action_card_title),
            subtitle = stringResource(Res.string.showcase_action_card_subtitle),
            leadingIcon = { AppGlyph(AppGlyphKind.ADD) },
            onClick = {},
        )
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            ListItemCard(
                title = stringResource(Res.string.sample_workspace_dairy),
                subtitle = stringResource(Res.string.showcase_stat_subtitle),
                trailing = { AppBadge(text = stringResource(Res.string.theme_status_success)) },
            )
        }
        FilledCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(Res.string.showcase_info_body),
                style = AppTheme.typography.body,
                color = AppTheme.colors.onSurface,
            )
        }
    }
}

@Composable
private fun LoadingShowcaseSection() {
    var reducedMotion by remember { mutableStateOf(false) }

    SectionContainer(title = stringResource(Res.string.showcase_section_loading)) {
        SmallLoadingIndicator()
        StandardLoadingIndicator(label = stringResource(Res.string.state_loading))
        LargeLoadingIndicator(label = stringResource(Res.string.state_loading))
        DeterminateProgressBar(progress = 0.65f)
        IndeterminateProgressBar()
    }

    SectionContainer(title = stringResource(Res.string.showcase_section_skeletons)) {
        AppSwitch(
            checked = reducedMotion,
            onCheckedChange = { reducedMotion = it },
            label = stringResource(Res.string.showcase_reduce_motion),
            modifier = Modifier.fillMaxWidth(),
        )
        val animated = !reducedMotion
        SkeletonProfile(animated = animated)
        SkeletonDashboard(animated = animated)
        SkeletonForm(fields = 2, animated = animated)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeedbackShowcaseSection(
    onOpenConfirmDialog: () -> Unit,
    onOpenDestructiveDialog: () -> Unit,
    onOpenBottomSheet: () -> Unit,
    onOpenActionSheet: () -> Unit,
    onShowSnackbar: (String) -> Unit,
) {
    val spacing = AppTheme.spacing
    val savedMsg = stringResource(Res.string.showcase_snackbar_saved)

    SectionContainer(title = stringResource(Res.string.showcase_section_overlays)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            PrimaryButton(text = stringResource(Res.string.theme_open_dialog), onClick = onOpenConfirmDialog)
            DestructiveButton(text = stringResource(Res.string.showcase_open_destructive_dialog), onClick = onOpenDestructiveDialog)
            SecondaryButton(text = stringResource(Res.string.theme_open_sheet), onClick = onOpenBottomSheet)
            OutlinedButton(text = stringResource(Res.string.showcase_open_action_sheet), onClick = onOpenActionSheet)
            TonalButton(text = stringResource(Res.string.showcase_show_snackbar), onClick = { onShowSnackbar(savedMsg) })
        }
    }

    SectionContainer(title = stringResource(Res.string.showcase_section_feedback)) {
        SuccessMessage(message = stringResource(Res.string.theme_status_success))
        WarningMessage(message = stringResource(Res.string.theme_status_warning))
        InfoMessage(message = stringResource(Res.string.theme_status_info))
        ErrorMessage(message = stringResource(Res.string.theme_status_error))
        InlineError(message = stringResource(Res.string.theme_input_error_msg))
        AppDivider()
        EmptyListState()
        EmptySearchState()
        ErrorState(onRetry = {})
        NetworkErrorState(onRetry = {})
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NavigationAndCommonShowcaseSection() {
    val spacing = AppTheme.spacing
    SectionContainer(title = stringResource(Res.string.showcase_section_common)) {
        Breadcrumb(
            items = listOf(
                stringResource(Res.string.theme_nav_home),
                stringResource(Res.string.sample_workspace_dairy),
                stringResource(Res.string.theme_nav_records),
            ),
            onItemClick = {},
        )
        StepIndicator(
            steps = listOf(
                stringResource(Res.string.showcase_step_1),
                stringResource(Res.string.showcase_step_2),
                stringResource(Res.string.showcase_step_3),
            ),
            currentStep = 1,
        )
        ProgressIndicator(progress = 0.66f)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            StatusBadge(stringResource(Res.string.theme_status_success), StatusTone.SUCCESS)
            StatusBadge(stringResource(Res.string.theme_status_warning), StatusTone.WARNING)
            StatusBadge(stringResource(Res.string.theme_status_info), StatusTone.INFO)
            StatusBadge(stringResource(Res.string.theme_status_error), StatusTone.ERROR)
            AppChip(label = stringResource(Res.string.sample_workspace_dairy))
        }
        AvatarGroup(initialsList = listOf("SS", "AM", "RK", "PK"))
        ExpandableSection(title = stringResource(Res.string.showcase_info_title)) {
            Text(
                text = stringResource(Res.string.showcase_info_body),
                style = AppTheme.typography.body,
                color = AppTheme.colors.onSurfaceVariant,
            )
        }
        ResponsiveGrid(
            items = listOf(
                stringResource(Res.string.showcase_dropdown_agri),
                stringResource(Res.string.showcase_dropdown_dairy),
                stringResource(Res.string.showcase_dropdown_goat),
            ),
            columns = 2,
        ) { label ->
            StatisticCard(label = label, value = "12")
        }
    }
}

@Composable
private fun languageLabel(language: AppLanguage): String = when (language) {
    AppLanguage.SYSTEM -> stringResource(Res.string.language_option_system)
    AppLanguage.ENGLISH -> stringResource(Res.string.language_option_english)
    AppLanguage.HINDI -> stringResource(Res.string.language_option_hindi)
    AppLanguage.MARATHI -> stringResource(Res.string.language_option_marathi)
}
