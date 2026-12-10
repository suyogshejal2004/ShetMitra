package com.suyogshejal.shetmitra.core.design.theme

import android.content.Context
import android.content.SharedPreferences

private const val PREFS_NAME = "shetmitra_theme_prefs"
private const val KEY_THEME_ID = "selected_theme_id"
private const val KEY_APPEARANCE_MODE = "selected_appearance_mode"

class AndroidThemeStorage(context: Context) : ThemeStorage {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun readThemeId(): String? = prefs.getString(KEY_THEME_ID, null)

    override fun writeThemeId(id: String) {
        prefs.edit().putString(KEY_THEME_ID, id).apply()
    }

    override fun readAppearanceMode(): String? = prefs.getString(KEY_APPEARANCE_MODE, null)

    override fun writeAppearanceMode(mode: String) {
        prefs.edit().putString(KEY_APPEARANCE_MODE, mode).apply()
    }
}

fun createAndroidThemeManager(context: Context): ThemeManager =
    ThemeManager(storage = AndroidThemeStorage(context))

actual fun createPlatformThemeManager(): ThemeManager =
    ThemeManager(storage = InMemoryThemeStorage())
