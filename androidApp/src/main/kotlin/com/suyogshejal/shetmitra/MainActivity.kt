package com.suyogshejal.shetmitra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.suyogshejal.shetmitra.core.common.createDispatcherProvider
import com.suyogshejal.shetmitra.core.database.createAndroidDatabase
import com.suyogshejal.shetmitra.core.design.theme.createAndroidThemeManager
import com.suyogshejal.shetmitra.core.di.AppContainer
import com.suyogshejal.shetmitra.core.network.AndroidNetworkMonitor
import com.suyogshejal.shetmitra.localization.createAndroidLanguageManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val container = remember {
                val dispatchers = createDispatcherProvider()
                AppContainer(
                    dispatchers = dispatchers,
                    languageManager = createAndroidLanguageManager(applicationContext),
                    themeManager = createAndroidThemeManager(applicationContext),
                    networkMonitor = AndroidNetworkMonitor(applicationContext),
                    database = createAndroidDatabase(applicationContext, dispatchers),
                )
            }
            App(container = container)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
