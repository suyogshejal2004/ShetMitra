package com.suyogshejal.shetmitra

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.AppLocaleProvider
import com.suyogshejal.shetmitra.localization.LanguageManager
import com.suyogshejal.shetmitra.localization.LocalAppLanguage
import com.suyogshejal.shetmitra.localization.LocaleFormatter
import com.suyogshejal.shetmitra.localization.createPlatformLanguageManager
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.animals_count
import shetmitra.shared.generated.resources.app_name
import shetmitra.shared.generated.resources.cd_brand_illustration
import shetmitra.shared.generated.resources.compose_multiplatform
import shetmitra.shared.generated.resources.demo_greeting_banner
import shetmitra.shared.generated.resources.demo_toggle_button_hide
import shetmitra.shared.generated.resources.demo_toggle_button_show
import shetmitra.shared.generated.resources.language_active_summary
import shetmitra.shared.generated.resources.language_option_english
import shetmitra.shared.generated.resources.language_option_hindi
import shetmitra.shared.generated.resources.language_option_marathi
import shetmitra.shared.generated.resources.language_option_system
import shetmitra.shared.generated.resources.language_settings_subtitle
import shetmitra.shared.generated.resources.language_settings_title
import shetmitra.shared.generated.resources.sample_currency_label
import shetmitra.shared.generated.resources.sample_date_label
import shetmitra.shared.generated.resources.sample_land_area_label
import shetmitra.shared.generated.resources.sample_percentage_label
import shetmitra.shared.generated.resources.sample_workspace_dairy
import shetmitra.shared.generated.resources.unit_acre
import shetmitra.shared.generated.resources.welcome_farm_workspace

@OptIn(ExperimentalLayoutApi::class)
@Composable
@Preview
fun App(
    languageManager: LanguageManager = remember { createPlatformLanguageManager() },
) {
    AppLocaleProvider(languageManager = languageManager) {
        MaterialTheme {
            val selectedLanguage by languageManager.selectedLanguage.collectAsState()
            val activeLanguage = LocalAppLanguage.current
            var showContent by remember { mutableStateOf(false) }

            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .safeContentPadding()
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(Res.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                )

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.language_settings_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(Res.string.language_settings_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AppLanguage.entries.forEach { option ->
                                FilterChip(
                                    selected = selectedLanguage == option,
                                    onClick = { languageManager.selectLanguage(option) },
                                    label = { Text(languageOptionLabel(option)) },
                                )
                            }
                        }
                        Text(
                            text = stringResource(
                                Res.string.language_active_summary,
                                languageOptionLabel(activeLanguage),
                            ),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val workspaceName = stringResource(Res.string.sample_workspace_dairy)
                        Text(
                            text = stringResource(Res.string.welcome_farm_workspace, workspaceName),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = pluralStringResource(Res.plurals.animals_count, 1, 1) +
                                " · " +
                                pluralStringResource(Res.plurals.animals_count, 12, 12),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = stringResource(
                                Res.string.sample_currency_label,
                                LocaleFormatter.formatCurrency(2450.5, "INR", activeLanguage),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        val areaText = "${LocaleFormatter.formatDecimal(3.5, 1, activeLanguage)} ${stringResource(Res.string.unit_acre)}"
                        Text(
                            text = stringResource(Res.string.sample_land_area_label, areaText),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = stringResource(
                                Res.string.sample_percentage_label,
                                LocaleFormatter.formatPercent(0.84, 0, activeLanguage),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = stringResource(
                                Res.string.sample_date_label,
                                LocaleFormatter.formatDate(2026, 12, 10, activeLanguage),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                Button(onClick = { showContent = !showContent }) {
                    Text(
                        stringResource(
                            if (showContent) {
                                Res.string.demo_toggle_button_hide
                            } else {
                                Res.string.demo_toggle_button_show
                            }
                        )
                    )
                }

                AnimatedVisibility(showContent) {
                    val greeting = remember { Greeting().greet() }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.compose_multiplatform),
                            contentDescription = stringResource(Res.string.cd_brand_illustration),
                        )
                        Text(stringResource(Res.string.demo_greeting_banner, greeting))
                    }
                }
            }
        }
    }
}

@Composable
private fun languageOptionLabel(language: AppLanguage): String = when (language) {
    AppLanguage.SYSTEM -> stringResource(Res.string.language_option_system)
    AppLanguage.ENGLISH -> stringResource(Res.string.language_option_english)
    AppLanguage.HINDI -> stringResource(Res.string.language_option_hindi)
    AppLanguage.MARATHI -> stringResource(Res.string.language_option_marathi)
}
