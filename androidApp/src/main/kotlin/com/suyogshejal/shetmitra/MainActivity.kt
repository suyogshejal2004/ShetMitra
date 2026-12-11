package com.suyogshejal.shetmitra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.suyogshejal.shetmitra.core.auth.AndroidFirebaseAuthGateway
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

        val webClientId = runCatching {
            val resId = resources.getIdentifier("default_web_client_id", "string", packageName)
            if (resId != 0) getString(resId) else ""
        }.getOrDefault("")

        setContent {
            val container = remember {
                val dispatchers = createDispatcherProvider()
                AppContainer(
                    dispatchers = dispatchers,
                    languageManager = createAndroidLanguageManager(applicationContext),
                    themeManager = createAndroidThemeManager(applicationContext),
                    networkMonitor = AndroidNetworkMonitor(applicationContext),
                    database = createAndroidDatabase(applicationContext, dispatchers),
                    authGateway = AndroidFirebaseAuthGateway(
                        activity = this@MainActivity,
                        defaultWebClientId = webClientId,
                    ),
                )
            }
            CompositionLocalProvider(
                LocalActivityResultRegistryOwner provides this@MainActivity,
                LocalOnBackPressedDispatcherOwner provides this@MainActivity,
            ) {
                App(container = container)
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
