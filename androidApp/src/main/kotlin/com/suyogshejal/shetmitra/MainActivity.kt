package com.suyogshejal.shetmitra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.suyogshejal.shetmitra.core.design.theme.createAndroidThemeManager
import com.suyogshejal.shetmitra.localization.createAndroidLanguageManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val languageManager = remember { createAndroidLanguageManager(applicationContext) }
            val themeManager = remember { createAndroidThemeManager(applicationContext) }
            App(
                languageManager = languageManager,
                themeManager = themeManager,
            )
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
